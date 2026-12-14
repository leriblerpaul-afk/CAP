package cap.finance

import android.app.Application
import android.app.job.JobScheduler
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.time.LocalDate
import java.time.YearMonth
import java.util.UUID
import java.util.concurrent.Executors

/** Écrans secondaires présentés en feuille du bas ou en boîte de dialogue. */
sealed interface Sheet {
    data class Operation(val row: Book.Row) : Sheet
    data class Edit(val old: Book.Row?, val kind: Int, val preset: String = "") : Sheet
    data class Split(val row: Book.Row) : Sheet
    data class TemplateLine(val old: Book.Row?, val kind: Int, val preset: String = "") : Sheet
    data object Setup : Sheet
    data object Settings : Sheet
    data object BankState : Sheet
    data object Tools : Sheet
    data class Explain(val month: YearMonth) : Sheet
    data class AfterCard(val balance: Book.Row) : Sheet
    data object Pending : Sheet
    data object Connect : Sheet
    data class Banks(val names: List<String>, val fresh: Bank) : Sheet
    data class Accounts(val grant: JSONObject, val names: List<String>, val current: Int = -1) : Sheet
    data class Password(val backup: Boolean, val uri: Uri) : Sheet
    data class Import(val errors: Int, val skipped: Int, val rows: List<Book.Row>) : Sheet
    data object ImportChoice : Sheet
}

class PickerRequest(
    val title: String,
    val income: Boolean,
    val refund: Boolean,
    val envelope: Boolean,
    val row: Book.Row?,
    val done: (String, Boolean) -> Unit,
)

class Confirm(val text: String, val action: () -> Unit)

class Store(app: Application) : AndroidViewModel(app) {
    private val context: Context get() = getApplication()
    private val dir get() = context.noBackupFilesDir
    private val worker = Executors.newSingleThreadExecutor().asCoroutineDispatcher()
    private val prefs = context.getSharedPreferences("private", 0)
    private val look = context.getSharedPreferences("Main", 0)

    var book by mutableStateOf(Book())
    var bank by mutableStateOf<Bank?>(null)
    var bankVersion by mutableIntStateOf(0)
    var vault: Vault? = null
    var opened by mutableStateOf(false)
    var broken by mutableStateOf(false)
    var busy by mutableStateOf(false)
    var syncing by mutableStateOf(false)
    var hidden by mutableStateOf(prefs.getBoolean("mask", false))
    /** 0 système, 1 clair, 2 sombre. */
    var theme by mutableIntStateOf(look.getInt("theme", if (look.contains("nuit")) (if (look.getBoolean("nuit", false)) 2 else 1) else 0))

    var tab by mutableIntStateOf(0)
    var month by mutableStateOf(YearMonth.now())
    var filter by mutableStateOf("")
    var query by mutableStateOf("")
    var expenseView by mutableStateOf(true)

    var sheet by mutableStateOf<Sheet?>(null)
    var picker by mutableStateOf<PickerRequest?>(null)
    var confirm by mutableStateOf<Confirm?>(null)
    var importMode = 0
    val snack = SnackbarHostState()
    var pendingIntent: Intent? = null
    /** Carnet fictif en mémoire (builds debug lancés avec l’extra « demo »). */
    var demo = false
    var demoOpen = ""

    init {
        Categories.load(context)
    }

    fun msg(text: String) {
        viewModelScope.launch { snack.currentSnackbarData?.dismiss(); snack.showSnackbar(text, duration = SnackbarDuration.Long) }
    }

    fun ask(text: String, action: () -> Unit) { confirm = Confirm(text, action) }

    /** Exécute une tâche bloquante hors de l’interface, puis applique son résultat. */
    fun async(task: () -> (() -> Unit)) {
        if (busy) return
        busy = true
        viewModelScope.launch {
            val end = withContext(worker) {
                try { task() } catch (e: Exception) {
                    val text = when (e) {
                        is Bank.Failure -> Bank.explain(e)
                        is IOException -> "Action impossible. Vérifie la connexion, la configuration ou le fichier."
                        else -> "Échec • Vérifie les données saisies."
                    }
                    { msg(text) }
                }
            }
            busy = false
            end()
        }
    }

    fun open() {
        if (opened || busy) return
        async {
            try {
                val v = Vault(dir)
                var b = v.load()
                if (Classifier.fill(b) > 0) try { v.save(b) } catch (conflict: Exception) { b = v.load() }
                val k = Bank(dir, v)
                ({
                    vault = v; book = if (demo) Demo.book() else b; bank = k; opened = true
                    if (demo) showDemo()
                    Envelopes.refresh(context)
                    val intent = pendingIntent
                    pendingIntent = null
                    if (intent?.data != null) callback(intent)
                    else if (k.ready()) {
                        scheduleDaily()
                        if (System.currentTimeMillis() - k.config.optLong("last") > 21_600_000L) refresh()
                    }
                })
            } catch (e: Exception) {
                ({ broken = true })
            }
        }
    }

    private fun showDemo() {
        when (demoOpen) {
            "settings" -> sheet = Sheet.Settings
            "picker" -> book.rows.firstOrNull { it.cat == Classifier.UNKNOWN }?.let { r ->
                picker = PickerRequest("🏷️ Catégorie", false, false, false, r) { c, m -> assign(r, c, m) }
            }
            "operation" -> book.rows.filter { it.kind == 2 }.maxByOrNull { it.date }?.let { sheet = Sheet.Operation(it) }
        }
    }

    private fun scheduleDaily() {
        if (!Daily.schedule(context)) msg("Synchronisation quotidienne indisponible. Actualisation manuelle possible.")
    }

    fun toggleHidden() {
        hidden = !hidden
        prefs.edit().putBoolean("mask", hidden).apply()
        Envelopes.refresh(context)
    }

    fun chooseTheme(mode: Int) {
        theme = mode
        look.edit().putInt("theme", mode).apply()
    }

    fun go(index: Int) {
        tab = index; filter = ""; query = ""
        if (index != 1) month = YearMonth.now()
    }

    fun openCategory(cat: String) {
        tab = 1; filter = cat; query = ""
    }

    fun cardId(): String = bank?.config?.optString("cardIdentity", "") ?: ""

    fun copy(): Book = Book().also { it.rows.addAll(book.rows) }

    fun commit(next: Book) {
        val v = vault ?: return
        async {
            val updated = Book.decode(next.encode())
            Classifier.fill(updated)
            v.save(updated)
            ({ book = updated; Envelopes.refresh(context) })
        }
    }

    fun saveTemplate(next: Book) {
        val v = vault ?: return
        async { v.save(next); ({ book = next; Envelopes.refresh(context) }) }
    }

    // ——— Banque ———

    fun refresh() {
        val current = bank ?: return
        if (!current.ready()) { sheet = Sheet.Connect; return }
        syncing = true
        async {
            try {
                val v = Vault(dir)
                val link = Bank(dir, v)
                val latest = v.load()
                if (!link.ready()) throw Bank.Failure("Reconnecte la banque.")
                try { link.sync(latest) } catch (ex: Exception) {
                    return@async { syncing = false; bank = link; vault = v; book = latest; bankVersion++; msg(Bank.explain(ex)) }
                }
                ({
                    syncing = false; book = latest; bank = link; vault = v; bankVersion++
                    Envelopes.refresh(context)
                    val n = link.config.optInt("count")
                    msg(if (n == 0) "Aucune opération reçue sur 90 jours" else "$n opérations reçues")
                })
            } catch (e: Exception) {
                ({ syncing = false; msg(if (current.config.optBoolean("expired")) "Renouvelle l’autorisation bancaire" else "Actualisation indisponible. Données locales conservées.") })
            }
        }
    }

    fun connect() {
        if (hidden) { msg("Réaffiche les montants pour connecter la banque."); return }
        val token = bank?.config?.optString("token", "") ?: ""
        if (token.isNotEmpty()) authorize(token) else sheet = Sheet.Connect
    }

    fun authorize(key: String) {
        val v = vault ?: return
        async {
            val fresh = Bank(dir, v)
            fresh.config.put("token", key)
            val list = fresh.call("banks", JSONObject()).getJSONArray("banks")
            val names = (0 until list.length()).map { list.getString(it) }
            ({
                if (names.isEmpty()) msg("Aucune banque française disponible.")
                else sheet = Sheet.Banks(names, fresh)
            })
        }
    }

    fun chooseBank(fresh: Bank, name: String) {
        sheet = null
        async {
            val state = UUID.randomUUID().toString()
            val url = fresh.call("auth", JSONObject().put("state", state).put("bank", name)).getString("url")
            if (!url.startsWith("https://")) throw IOException()
            fresh.config.put("state", state).put("issued", System.currentTimeMillis())
            fresh.save()
            ({
                bank = fresh; bankVersion++
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            })
        }
    }

    fun handleIntent(intent: Intent) {
        if (intent.action == "cap.envelopes") { go(0); return }
        if (intent.data == null) return
        if (!opened || busy) { pendingIntent = intent; return }
        callback(intent)
    }

    private fun callback(intent: Intent) {
        val data = intent.data
        intent.data = null
        val k = bank ?: return
        if (data == null || data.scheme != "capfinanceprivee" || data.host != "retour" || !data.isHierarchical) return
        val state = data.getQueryParameter("state")
        val code = data.getQueryParameter("code")
        if (code.isNullOrEmpty() || code.length > 4096 || state.isNullOrEmpty() || !k.config.has("state") ||
            state != k.config.optString("state") || System.currentTimeMillis() - k.config.optLong("issued") > 900_000
        ) { msg("Autorisation invalide ou expirée. Recommence depuis CAP Duo."); return }
        async {
            k.config.remove("state"); k.save()
            val grant = k.call("exchange", JSONObject().put("code", code))
            val list = grant.getJSONArray("accounts")
            if (list.length() == 0) throw Bank.Failure("Aucun compte autorisé. Vérifie le rattachement dans Enable Banking.")
            val names = (0 until list.length()).map { list.getJSONObject(it).getString("name") }
            ({ sheet = Sheet.Accounts(grant, names) })
        }
    }

    /** Étape finale du choix des comptes : i compte courant, j carte (-1 si aucune). */
    fun link(grant: JSONObject, i: Int, j: Int): String? {
        val k = bank ?: return "Connexion indisponible."
        val v = vault ?: return "Coffre indisponible."
        val list: JSONArray = grant.getJSONArray("accounts")
        val a = list.optJSONObject(i)
        val card = if (j < 0) null else list.optJSONObject(j)
        val account = a.optString("identity")
        val cardId = card?.optString("identity") ?: ""
        if (k.config.has("cardIdentity") && (account != k.config.optString("identity") || cardId != k.config.optString("cardIdentity")))
            return "Conserve le compte courant et la carte déjà associés, dans cet ordre."
        if (a.optString("currency", "EUR") != "EUR" ||
            card != null && (card.optString("currency", "EUR") != "EUR" || cardId.isEmpty() || a.optString("uid") == card.optString("uid")) ||
            !Plan.accepts(book, account, cardId)
        ) return "Choisis deux comptes distincts en euros et conserve les comptes déjà synchronisés."
        sheet = null
        async {
            val fresh = Bank(dir, v)
            k.verify()
            fresh.config = JSONObject().put("paired", k.config.optBoolean("paired")).put("token", k.config.getString("token"))
                .put("session", grant.getString("session")).put("uid", a.getString("uid")).put("identity", account).put("index", i)
            if (card != null) fresh.config.put("cardUid", card.getString("uid")).put("cardIdentity", cardId).put("cardIndex", j)
            fresh.save()
            ({ bank = fresh; bankVersion++; scheduleDaily(); refresh() })
        }
        return null
    }

    fun disconnect() {
        val k = bank ?: return
        ask("Révoquer la session bancaire et retirer la connexion ?") {
            async {
                if (k.config.has("session") && !k.config.optBoolean("expired"))
                    k.call("disconnect", JSONObject().put("session", k.config.getString("session")))
                k.clear()
                context.getSystemService(JobScheduler::class.java)?.cancel(72)
                ({ bankVersion++; sheet = null })
            }
        }
    }

    fun wipe() {
        val k = bank ?: return
        if (k.config.has("session")) { msg("Déconnecte la banque avant d’effacer le carnet."); return }
        ask("Effacer définitivement toutes les données locales ?") { k.clear(); bankVersion++; sheet = null; commit(Book()) }
    }

    // ——— Fichiers ———

    private fun read(uri: Uri): ByteArray =
        context.contentResolver.openInputStream(uri)!!.use { Statement.limit(it, 8_100_000) }

    fun importFile(uri: Uri) {
        if (uri.scheme != "content") return
        val mode = importMode
        async {
            val st = Statement()
            val rows = st.read(read(uri), book, mode)
            if (rows.size > 500) return@async { msg("Découpe le relevé en lots de 500 lignes maximum.") }
            ({ sheet = Sheet.Import(st.errors, st.skipped, rows) })
        }
    }

    fun importRows(rows: List<Book.Row>) {
        if (rows.isEmpty()) return
        val b = copy()
        b.rows.addAll(rows)
        val total = rows.sumOf { it.amount }
        ask("Importer ${rows.size} lignes pour ${Book.money(total)} (somme signée) ?") {
            sheet = null
            month = YearMonth.from(rows.last().date)
            commit(b)
        }
    }

    fun backup(uri: Uri, pass: String) {
        val current = book
        msg("Vérification en cours…")
        async {
            val file = Crypto.backup(current, pass)
            context.contentResolver.openOutputStream(uri, "wt")!!.use { it.write(file) }
            if (!current.encode().contentEquals(Crypto.restore(read(uri), pass).encode())) throw IOException()
            ({ sheet = null; msg("Sauvegarde relue et vérifiée ✓") })
        }
    }

    fun restore(uri: Uri, pass: String) {
        msg("Vérification en cours…")
        async {
            val b = Crypto.restore(read(uri), pass)
            ({ sheet = null; ask("Remplacer le carnet actuel par ${b.rows.size} lignes ? Annule pour sauvegarder d’abord.") { commit(b) } })
        }
    }

    // ——— Opérations ———

    fun replace(old: Book.Row, next: Book.Row) {
        val b = copy()
        next.key = old.key; next.batch = old.batch
        val i = b.rows.indexOf(old)
        if (i < 0) return
        b.rows[i] = next
        commit(b)
    }

    fun retype(old: Book.Row, kind: Int, reason: String) {
        ask(reason) {
            sheet = null
            replace(old, Book.Row(kind, old.date, old.name, old.amount, old.cat))
        }
    }

    fun assign(old: Book.Row, category: String, remember: Boolean) {
        if (category.length > 128) { msg("Nom de catégorie trop long."); return }
        val b = copy()
        val r = Book.Row(old.kind, old.date, old.name, old.amount, category)
        r.batch = old.batch; r.key = old.key
        val i = b.rows.indexOf(old)
        if (i < 0) return
        b.rows[i] = r
        if (remember) Classifier.learn(b, r)
        commit(b)
    }

    fun similar(row: Book.Row): Int {
        val m = Classifier.merchant(row.name)
        return book.rows.count { r ->
            r !== row && (r.budget() || r.kind == 13) && r.cat == Classifier.UNKNOWN &&
                java.lang.Long.signum(row.amount) == java.lang.Long.signum(r.amount) && Classifier.merchant(r.name) == m
        }
    }

    fun delete(old: Book.Row) {
        if (old.kind == 8 && linked(old)) { msg("Retire d’abord les versements associés."); return }
        ask("Supprimer cette ligne ?") { sheet = null; val b = copy(); b.rows.remove(old); commit(b) }
    }

    fun undoBatch(old: Book.Row) {
        ask("Supprimer toutes les lignes de cet import, corrections comprises ?") {
            sheet = null; val b = copy(); b.rows.removeIf { it.batch == old.batch }; commit(b)
        }
    }

    fun linked(r: Book.Row) = book.rows.any { (it.kind == 11 || it.kind == 14 || it.kind == 15) && it.cat == r.name }

    /** Enregistre le formulaire d’une ligne. Renvoie un message d’erreur ou null. */
    fun saveRow(
        old: Book.Row?, k: Int, type: Int, label: String, amountText: String, dateText: String,
        catText: String, initial: String, freq: Int, learn: Boolean,
    ): String? {
        try {
            if ((k < 5 || k == 13) && type >= 5) return "Type invalide."
            val category = if (k == 7) label.trim() else catText.trim()
            if ((k == 7 || k == 9) && category.isEmpty() || k == 9 && Book.norm(label).isEmpty()) return "Indique un libellé et une catégorie."
            val amount = if (k == 9) 0L else Book.cents(amountText.trim())
            val day = if (k == 9) LocalDate.now() else Statement.day(dateText.trim())
            val r = Book.Row(type, day, label, amount, if (category.isEmpty() && k < 5) book.category(label, amount) else category)
            if (k == 8 && book.rows.any { it !== old && it.kind == 8 && Book.norm(it.name) == Book.norm(label) }) return "Un objectif porte déjà ce nom."
            if (k == 8 && old != null && label != old.name && linked(old)) return "Renommer un objectif qui a des versements est impossible."
            if (k == 12 && old == null && book.rows.any { it.kind == 12 }) return "Modifie l’objectif d’épargne existant."
            if ((type == 11 || type == 0 || type == 2 || type == 3) && r.date.isAfter(LocalDate.now())) return "La date ne peut pas être dans le futur."
            val b = copy()
            if (old != null) { r.batch = old.batch; r.key = old.key; b.rows[b.rows.indexOf(old)] = r }
            if (k == 6) r.key = arrayOf("", "quarter", "annual")[freq]
            if (k == 8 && old == null && initial.isNotBlank()) b.rows.add(Book.Row(14, LocalDate.now(), "Déjà épargné", Book.cents(initial.trim()), label))
            if (old == null) b.rows.add(r)
            if (learn && !r.cat.contains("|")) Classifier.learn(b, r)
            sheet = null
            if (type < 5 && b.rows.any { it !== r && it.kind < 5 && it.fingerprint() == r.fingerprint() })
                ask("Une opération semblable existe déjà. L’ajouter quand même ?") { commit(b) }
            else commit(b)
            return null
        } catch (e: Exception) {
            return "Vérifie les champs, la date (AAAA-MM-JJ) et les montants."
        }
    }

    fun split(old: Book.Row, one: String, amount: String, two: String): String? = try {
        val text = Book.split(old, one, Book.cents(amount.trim()), two)
        sheet = null
        replace(old, Book.Row(old.kind, old.date, old.name, old.amount, text))
        null
    } catch (e: Exception) { "Choisis deux catégories différentes et un montant inférieur au total." }

    fun copyToTemplate(old: Book.Row) {
        val recurring = if (old.amount > 0) 5 else 6
        val b = copy()
        b.rows.add(Book.Row(recurring, Template.UNDATED, old.name, Math.abs(old.amount), ""))
        sheet = null
        saveTemplate(b)
        msg(if (recurring == 5) "Ajouté aux revenus du mois type" else "Ajouté aux charges du mois type")
    }

    fun canCopyToTemplate(old: Book.Row): Boolean {
        if (old.kind != 0 || old.amount == 0L || old.cat.startsWith("Remboursement")) return false
        val recurring = if (old.amount > 0) 5 else 6
        return book.rows.none { x -> x.kind == recurring && (Plan.matches(x, old) || recurring == 5 && Plan.salaryLabel(x.name) && Plan.salaryLabel(old.name)) }
    }

    fun templateSave(old: Book.Row?, k: Int, name: String, amount: String, freq: Int): String? = try {
        val x = Template.line(k, if (k == 12) "Épargne" else name.trim(), Book.cents(amount.trim()))
        if (k == 6) x.key = arrayOf("", "quarter", "annual")[freq]
        val b = copy()
        Template.change(b, old, x)
        sheet = null
        saveTemplate(b)
        null
    } catch (e: Exception) { "Choisis un nom unique et un montant positif." }

    fun templateDelete(old: Book.Row) {
        ask("Retirer cette ligne du mois type ?") {
            val b = copy(); Template.change(b, old, null); sheet = null; saveTemplate(b)
        }
    }

    fun setup(values: List<Pair<Int, Pair<String, String>>>): String? = try {
        val b = copy()
        for ((kind, line) in values) if (line.second.isNotBlank()) {
            val n = Book.cents(line.second.trim())
            if (n > 0) Template.change(b, null, Template.line(kind, line.first, n))
        }
        sheet = null
        saveTemplate(b)
        null
    } catch (e: Exception) { "Vérifie les montants." }
}
