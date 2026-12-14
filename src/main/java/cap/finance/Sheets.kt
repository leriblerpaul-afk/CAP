package cap.finance

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun Overlays(store: Store, files: Files) {
    when (val s = store.sheet) {
        null -> {}
        is Sheet.Operation -> OperationSheet(store, s.row)
        is Sheet.Edit -> EditSheet(store, s.old, s.kind, s.preset)
        is Sheet.Split -> SplitSheet(store, s.row)
        is Sheet.TemplateLine -> TemplateSheet(store, s.old, s.kind, s.preset)
        Sheet.Setup -> SetupSheet(store)
        Sheet.Settings -> SettingsSheet(store, files)
        Sheet.BankState -> BankStateSheet(store)
        Sheet.Tools -> ToolsSheet(store)
        is Sheet.Explain -> ExplainSheet(store, s.month)
        is Sheet.AfterCard -> AfterCardSheet(store, s.balance)
        Sheet.Pending -> PendingSheet(store)
        Sheet.Connect -> ConnectDialog(store)
        is Sheet.Banks -> BanksSheet(store, s)
        is Sheet.Accounts -> AccountsSheet(store, s)
        is Sheet.Password -> PasswordDialog(store, s)
        is Sheet.Import -> ImportSheet(store, s)
        Sheet.ImportChoice -> ImportChoiceSheet(store, files)
    }
    store.picker?.let { CategoryPicker(store, it) }
    store.confirm?.let { c ->
        AlertDialog(
            onDismissRequest = { store.confirm = null },
            text = { Text(c.text, style = MaterialTheme.typography.bodyLarge) },
            confirmButton = { TextButton(onClick = { store.confirm = null; c.action() }) { Text("Confirmer") } },
            dismissButton = { TextButton(onClick = { store.confirm = null }) { Text("Annuler") } },
        )
    }
}

/** Feuille du bas commune, défilante, au-dessus du clavier. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomSheet(onDismiss: () -> Unit, title: String? = null, content: @Composable ColumnScope.() -> Unit) {
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = state, containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).imePadding().navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
        ) {
            if (title != null) {
                Text(title, style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(12.dp))
            }
            content()
        }
    }
}

@Composable
fun Field(label: String, value: String, onChange: (String) -> Unit, number: Boolean = false, password: Boolean = false, modifier: Modifier = Modifier.fillMaxWidth()) {
    OutlinedTextField(
        value = value, onValueChange = onChange, label = { Text(label) }, singleLine = true, modifier = modifier.padding(vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        keyboardOptions = KeyboardOptions(keyboardType = if (password) KeyboardType.Password else if (number) KeyboardType.Decimal else KeyboardType.Text),
        visualTransformation = if (password) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
    )
}

@Composable
private fun Action(text: String, color: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface, sub: String? = null, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick).padding(vertical = 14.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(text, color = color, style = MaterialTheme.typography.bodyLarge)
            if (sub != null) Muted(sub)
        }
        Text("›", color = LocalExtra.current.muted, fontSize = 20.sp)
    }
}

private fun pickCategory(store: Store, row: Book.Row) {
    store.picker = PickerRequest(
        "🏷️ Catégorie", income = row.amount > 0, refund = row.amount > 0 && row.cat.startsWith("Remboursement"),
        envelope = false, row = row,
    ) { cat, remember -> store.sheet = null; store.assign(row, cat, remember) }
}

@Composable
private fun OperationSheet(store: Store, r: Book.Row) {
    val extra = LocalExtra.current
    val hidden = store.hidden
    val card = store.cardId()
    BottomSheet({ store.sheet = null }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CategoryBadge(r.cat, 54.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(r.name, style = MaterialTheme.typography.titleMedium, maxLines = 3, overflow = TextOverflow.Ellipsis)
                Muted(cap(r.date.format(dayTitle)) + " · " + Book.types[r.kind])
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(euros(r.amount, hidden, sign = true), style = MaterialTheme.typography.headlineMedium, color = if (r.amount > 0) extra.positive else MaterialTheme.colorScheme.onSurface)
        if (r.batch.startsWith("date:") && r.batch.substring(5) != r.date.toString()) Muted("Comptabilisé le " + r.batch.substring(5))
        if (r.cat.contains("|") && !hidden) Book.allocation(r).forEach { (c, a) -> AmountLine(c, euros(a), lead = { CategoryBadge(c, 30.dp) }) }
        if (r.kind == 13) Text("Hors total jusqu’à confirmation de sa nature.", color = extra.warning, style = MaterialTheme.typography.bodyMedium)
        val reason = Book.creditReason(r)
        if (reason.isNotEmpty()) Muted("Crédit hors recettes : $reason")
        Spacer(Modifier.height(12.dp))
        if (hidden) { Muted("Réaffiche les montants pour modifier cette opération."); return@BottomSheet }
        if ((r.budget() || r.kind == 13) && !r.cat.contains("|")) {
            val unknown = r.cat == Classifier.UNKNOWN || r.cat.isEmpty()
            PrimaryButton(if (unknown) "🏷️  Choisir la catégorie" else "🏷️  ${r.cat} · changer", Modifier.fillMaxWidth()) { pickCategory(store, r) }
            Spacer(Modifier.height(8.dp))
        }
        if (r.kind == 13 && r.amount > 0 && !Book.cardRow(r, card) && !r.cat.startsWith("Remboursement") && !r.date.isAfter(LocalDate.now()))
            SoftButton("✓  Confirmer ce revenu", Modifier.fillMaxWidth()) {
                store.retype(r, 0, "Virement reçu sur le compte courant, non compté ailleurs ? Vérifie le montant et la date avant de confirmer.")
            }
        HorizontalDivider(Modifier.padding(vertical = 8.dp))
        if (r.kind < 5 || r.kind == 13) {
            Action("✏️  Modifier les détails") { store.sheet = Sheet.Edit(r, r.kind) }
            if (r.budget() && r.amount < 0) Action("✂️  Répartir sur deux catégories") { store.sheet = Sheet.Split(r) }
            Action("↔️  Virement entre mes comptes", sub = "Exclu des recettes et dépenses") { store.retype(r, 4, "Exclure ce transfert des recettes et dépenses ?") }
            if (r.amount < 0) Action("💳  Débit global déjà détaillé", sub = "Évite de compter deux fois la carte") {
                store.retype(r, 3, "Les achats sont-ils déjà détaillés ? Le débit global sera exclu du total.")
            }
            Action("🔎  Écarter pour vérification") { store.retype(r, 13, "Mettre cette ligne de côté sans la supprimer ?") }
            if (r.kind == 13 || r.kind == 3 || r.kind == 4) Action("✅  Compter comme opération réelle") {
                store.retype(r, if (Book.cardRow(r, card)) 2 else 0, "Confirmer que cette opération est réelle et n’est pas déjà comptée ?")
            }
            if (store.canCopyToTemplate(r)) Action(if (r.amount > 0) "🔁  Ajouter au mois type · revenu" else "🔁  Ajouter au mois type · charge") { store.copyToTemplate(r) }
        } else Action("✏️  Modifier") { store.sheet = Sheet.Edit(r, r.kind) }
        if (r.batch.isNotEmpty() && !r.batch.startsWith("date:")) Action("↩️  Annuler tout cet import", extra.negative) { store.undoBatch(r) }
        if (!r.key.startsWith("eb:")) Action("🗑️  Supprimer", extra.negative) { store.delete(r) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoryPicker(store: Store, req: PickerRequest) {
    var refund by remember { mutableStateOf(req.refund) }
    var search by remember { mutableStateOf("") }
    var learn by remember { mutableStateOf(false) }
    var newGroup by remember { mutableStateOf<String?>(null) }
    val income = req.income && !refund
    val model = remember(store.book) { Template(store.book) }
    val options = remember(store.book, income) { Categories.options(store.book, income) }
    val prefix = if (refund) "Remboursement " else ""
    val key = Book.norm(search)
    val extra = LocalExtra.current
    BottomSheet({ store.picker = null }, req.title) {
        val row = req.row
        if (row != null) Muted(row.name + "  ·  " + euros(row.amount, store.hidden), Modifier.padding(bottom = 6.dp))
        if (req.income || req.refund) {
            SingleChoiceSegmentedButtonRowCompat(refund) { refund = it }
            if (refund) Muted("Choisis la dépense que ce remboursement réduit.", Modifier.padding(vertical = 4.dp))
        }
        if (row != null && Classifier.learnable(Classifier.merchant(row.name))) {
            val n = store.similar(row)
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clip(RoundedCornerShape(12.dp)).clickable { learn = !learn }) {
                Checkbox(learn, { learn = it })
                Text("Mémoriser ce libellé" + if (n > 0) " et classer $n autre(s)" else "", style = MaterialTheme.typography.bodyMedium)
            }
        }
        Field("🔍  Rechercher ou créer", search, { search = it })
        Spacer(Modifier.height(8.dp))
        fun pick(name: String) {
            store.picker = null
            req.done(prefix + name, learn)
        }
        options.forEach { (g, names) ->
            val visible = names.filter { Book.norm(it).contains(key) && !(req.envelope && model.caps.containsKey(it)) }
            if (visible.isEmpty()) return@forEach
            Text(g.emoji + "  " + g.name, style = MaterialTheme.typography.titleSmall, color = g.color, modifier = Modifier.padding(top = 10.dp, bottom = 6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                visible.forEach { name ->
                    val current = row != null && row.cat == prefix + name
                    FilterChip(
                        selected = current, onClick = { pick(name) },
                        label = { Text(Categories.emoji(name) + "  " + name, modifier = Modifier.padding(vertical = 8.dp)) },
                        shape = RoundedCornerShape(14.dp),
                    )
                }
            }
        }
        val exists = options.any { (_, l) -> l.any { Book.norm(it) == key } }
        if (key.isNotEmpty() && !exists) {
            Spacer(Modifier.height(14.dp))
            Text("Créer « ${search.trim()} » dans :", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                (if (income) Categories.incomes else Categories.expenses).forEach { g ->
                    FilterChip(selected = newGroup == g.name, onClick = { newGroup = g.name }, label = { Text(g.emoji + " " + g.name) })
                }
            }
            Spacer(Modifier.height(10.dp))
            PrimaryButton("＋  Créer la catégorie", Modifier.fillMaxWidth(), enabled = newGroup != null) {
                try {
                    val name = Classifier.custom(search)
                    if (req.envelope && model.caps.keys.any { Book.norm(it) == Book.norm(name) }) { store.msg("Cette enveloppe existe déjà."); return@PrimaryButton }
                    Categories.assignGroup(store.getApplication<android.app.Application>(), name, newGroup!!)
                    pick(name)
                } catch (e: IllegalArgumentException) { store.msg("Choisis un nom simple de 100 caractères maximum.") }
            }
        }
        if (row != null && row.amount < 0 && row.budget()) {
            Spacer(Modifier.height(12.dp))
            TextButton(onClick = { store.picker = null; store.sheet = Sheet.Split(row) }) { Text("✂️  Répartir sur deux catégories") }
        }
        if (key.isEmpty()) Muted("Astuce : tape un nom pour chercher ou créer une catégorie.", Modifier.padding(top = 8.dp))
        Spacer(Modifier.height(4.dp))
        Text(" ", color = extra.muted)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SingleChoiceSegmentedButtonRowCompat(refund: Boolean, onChange: (Boolean) -> Unit) {
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        SegmentedButton(!refund, { onChange(false) }, SegmentedButtonDefaults.itemShape(0, 2), colors = segmentColors()) { Text("💰 Recette") }
        SegmentedButton(refund, { onChange(true) }, SegmentedButtonDefaults.itemShape(1, 2), colors = segmentColors()) { Text("↩ Remboursement") }
    }
}

private val kindHelp = mapOf(
    13 to "Vérifie dans Ma Banque. « Débit global carte » seulement si les achats sont détaillés.",
    8 to "Nom unique, montant cible et date d’échéance.",
    9 to "Mot du libellé et catégorie. La dernière règle ajoutée est prioritaire.",
    15 to "Paiement prévu pour ce projet, à titre indicatif.",
    11 to "Montant mis de côté pour ce projet.",
    10 to "Solde constaté et date du constat.",
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditSheet(store: Store, old: Book.Row?, k: Int, preset: String) {
    var type by remember { mutableIntStateOf(k) }
    var name by remember { mutableStateOf(old?.name ?: when (k) { 8 -> "Polynésie 2027"; 10 -> "Compte courant"; 11 -> "Versement"; 14 -> "Déjà épargné"; else -> "" }) }
    var amount by remember { mutableStateOf(old?.let { Book.money(it.amount).replace(" €", "") } ?: "") }
    val def = if (k == 8) LocalDate.of(2027, 9, 1) else if (store.month == YearMonth.now() || store.tab != 1) LocalDate.now() else store.month.atDay(1)
    var date by remember { mutableStateOf((old?.date ?: def).toString()) }
    var cat by remember { mutableStateOf(old?.cat ?: preset) }
    var initial by remember { mutableStateOf("") }
    var learn by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val title = if (old == null) when (k) { 0 -> "Nouvelle opération"; 8 -> "Nouvel objectif"; 11 -> "Nouveau versement"; 15 -> "Nouvelle échéance"; else -> Book.types[k] } else Book.types[k]
    BottomSheet({ store.sheet = null }, title) {
        kindHelp[k]?.let { Muted(it, Modifier.padding(bottom = 8.dp)) }
        if (k < 5 || k == 13) {
            Muted("Dépense en négatif (ex. -12,50), recette en positif.", Modifier.padding(bottom = 6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                (0 until 5).forEach { i -> FilterChip(selected = type == i, onClick = { type = i }, label = { Text(Book.types[i]) }) }
            }
            Spacer(Modifier.height(6.dp))
        }
        Field(if (k == 9) "Mot du libellé" else "Libellé", name, { name = it })
        if (k != 9) Field("Montant en €", amount, { amount = it }, number = true)
        if (k != 9) Field("Date (AAAA-MM-JJ)", date, { date = it })
        if (k < 5 || k == 13 || k == 9) {
            Surface(
                shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp).clip(RoundedCornerShape(16.dp)).clickable {
                    val receipt = k != 9 && amount.isNotBlank() && !amount.trim().startsWith("-")
                    store.picker = PickerRequest("Catégorie", receipt, receipt && cat.startsWith("Remboursement"), false, null) { value, _ -> cat = value }
                },
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    CategoryBadge(cat, 34.dp); Spacer(Modifier.width(12.dp))
                    Text(if (cat.isEmpty()) "Catégorie automatique" else cat, modifier = Modifier.weight(1f))
                    Text("Changer ›", color = MaterialTheme.colorScheme.primary)
                }
            }
        }
        if (k == 8 && old == null) Field("Déjà épargné en € (facultatif)", initial, { initial = it }, number = true)
        if (k < 5 || k == 13) Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { learn = !learn }) {
            Checkbox(learn, { learn = it }); Text("Mémoriser pour les opérations similaires")
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(vertical = 6.dp)) }
        Spacer(Modifier.height(10.dp))
        PrimaryButton("Enregistrer", Modifier.fillMaxWidth(), enabled = !store.busy) {
            error = store.saveRow(old, k, type, name, amount, date, cat, initial, 0, learn)
        }
        if (old != null) TextButton(onClick = { store.delete(old) }, modifier = Modifier.fillMaxWidth()) { Text("🗑️  Supprimer", color = LocalExtra.current.negative) }
    }
}

@Composable
private fun SplitSheet(store: Store, r: Book.Row) {
    var one by remember { mutableStateOf(r.cat.split("|")[0].let { if (it == Classifier.UNKNOWN) "" else it }) }
    var two by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    BottomSheet({ store.sheet = null }, "✂️  Répartir ${euros(-r.amount)}") {
        Muted(r.name)
        Spacer(Modifier.height(10.dp))
        CategorySlot("Première catégorie", one) { store.picker = PickerRequest("Première catégorie", false, false, false, null) { v, _ -> one = v } }
        Field("Montant de la première (€)", amount, { amount = it }, number = true)
        CategorySlot("Catégorie du reste", two) { store.picker = PickerRequest("Catégorie du reste", false, false, false, null) { v, _ -> two = v } }
        val rest = runCatching { -r.amount - Book.cents(amount.trim()) }.getOrNull()
        if (rest != null && rest > 0) Muted("Reste : ${euros(rest)}")
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Spacer(Modifier.height(10.dp))
        PrimaryButton("Valider", Modifier.fillMaxWidth()) { error = store.split(r, one, amount, two) }
    }
}

@Composable
private fun CategorySlot(label: String, value: String, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp).clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick),
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            CategoryBadge(value, 34.dp); Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) { Muted(label); Text(value.ifEmpty { "Choisir…" }) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TemplateSheet(store: Store, old: Book.Row?, k: Int, preset: String) {
    var name by remember { mutableStateOf(if (k == 7) (old?.cat ?: preset) else old?.name ?: preset) }
    var amount by remember { mutableStateOf(old?.let { Book.money(it.amount).replace(" €", "") } ?: "") }
    var freq by remember { mutableIntStateOf(when (old?.key) { "annual" -> 2; "quarter" -> 1; else -> 0 }) }
    var error by remember { mutableStateOf<String?>(null) }
    val title = when (k) { 5 -> "💰 Revenu"; 6 -> "🏠 Charge fixe"; 7 -> "🎯 Enveloppe"; else -> "🐷 Épargne mensuelle" }
    BottomSheet({ store.sheet = null }, title) {
        when (k) {
            12 -> {}
            7 -> CategorySlot("Catégorie", name) { store.picker = PickerRequest("🎯 Enveloppe", false, false, old == null, null) { v, _ -> name = v } }
            else -> Field(if (k == 5) "Ex. Salaire" else "Ex. Loyer", name, { name = it })
        }
        Field(if (k == 7) "Budget mensuel en €" else "Montant en €", amount, { amount = it }, number = true)
        if (k == 6) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Chaque mois", "Chaque trimestre", "Chaque année").forEachIndexed { i, s ->
                    FilterChip(selected = freq == i, onClick = { freq = i }, label = { Text(s) })
                }
            }
            Muted("Les charges sont ramenées à un mois.")
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Spacer(Modifier.height(10.dp))
        PrimaryButton("Enregistrer", Modifier.fillMaxWidth()) { error = store.templateSave(old, k, name, amount, freq) }
        if (old != null) TextButton(onClick = { store.templateDelete(old) }, modifier = Modifier.fillMaxWidth()) { Text("🗑️  Retirer du budget", color = LocalExtra.current.negative) }
    }
}

@Composable
private fun SetupSheet(store: Store) {
    val names = listOf(5 to "Salaire", 6 to "Loyer", 7 to "Courses", 7 to "Restaurants", 7 to "Loisirs", 12 to "Épargne")
    val values = remember { mutableStateListOf(*Array(names.size) { "" }) }
    var error by remember { mutableStateOf<String?>(null) }
    BottomSheet({ store.sheet = null }, "✨  Mon mois type") {
        Muted("Montants mensuels en euros. Laisse vide ce qui ne te concerne pas.")
        Spacer(Modifier.height(6.dp))
        names.forEachIndexed { i, (_, n) -> Field(Categories.emoji(n) + "  " + n, values[i], { values[i] = it }, number = true) }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Spacer(Modifier.height(10.dp))
        PrimaryButton("Simuler", Modifier.fillMaxWidth()) { error = store.setup(names.mapIndexed { i, (k, n) -> k to (n to values[i]) }) }
    }
}

@Composable
private fun SettingsSheet(store: Store, files: Files) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val k = store.bank
    val extra = LocalExtra.current
    BottomSheet({ store.sheet = null }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Logo(48); Spacer(Modifier.width(14.dp))
            Column { Text("CAP Duo", style = MaterialTheme.typography.titleLarge); Muted("Version ${context.packageManager.getPackageInfo(context.packageName, 0).versionName} · données chiffrées sur le téléphone") }
        }
        Spacer(Modifier.height(10.dp))
        Text("Banque", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        if (k?.ready() == true) {
            Action("🏦  État de la connexion", sub = k.status()) { store.sheet = Sheet.BankState }
            Action("🔄  Actualiser maintenant") { store.sheet = null; store.refresh() }
        } else Action("🏦  Connecter ma banque", sub = if (k?.config?.optBoolean("expired") == true) "Autorisation à renouveler" else "Crédit Agricole, lecture seule") { store.sheet = null; store.connect() }
        Action("⬇️  Mettre à jour CAP", sub = "Dernière version publiée sur GitHub") {
            context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse("https://github.com/leriblerpaul-afk/CAP/releases/latest")))
        }
        HorizontalDivider(Modifier.padding(vertical = 6.dp))
        Text("Apparence", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        SingleChoiceTheme(store)
        HorizontalDivider(Modifier.padding(vertical = 6.dp))
        Text("Données", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        Action("🧭  Règles et soldes manuels") { store.sheet = Sheet.Tools }
        Action("🔐  Sauvegarder le carnet", sub = "Fichier chiffré par mot de passe") {
            if (store.book.rows.isEmpty()) store.msg("Carnet vide") else if (store.hidden) store.msg("Réaffiche les montants.") else files.backup()
        }
        Action("📥  Restaurer une sauvegarde") { files.restore() }
        HorizontalDivider(Modifier.padding(vertical = 6.dp))
        if (k?.config?.has("session") == true) Action("🔌  Déconnecter la banque", extra.negative) { store.disconnect() }
        Action("🗑️  Effacer le carnet", extra.negative) { store.wipe() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SingleChoiceTheme(store: Store) {
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        listOf("📱 Auto", "☀️ Clair", "🌙 Sombre").forEachIndexed { i, s ->
            SegmentedButton(store.theme == i, { store.chooseTheme(i) }, SegmentedButtonDefaults.itemShape(i, 3), colors = segmentColors()) { Text(s) }
        }
    }
}

@Composable
private fun BankStateSheet(store: Store) {
    val k = store.bank ?: return
    BottomSheet({ store.sheet = null }, "🏦  Connexion bancaire") {
        Text(k.status(), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(6.dp))
        if (!store.hidden) Muted(k.config.optString("report"))
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PrimaryButton("🔄 Actualiser", Modifier.weight(1f)) { store.sheet = null; store.refresh() }
            SoftButton("🔁 Comptes", Modifier.weight(1f)) { store.sheet = null; store.connect() }
        }
    }
}

@Composable
private fun ToolsSheet(store: Store) {
    BottomSheet({ store.sheet = null }, "🧭  Règles et soldes") {
        if (store.hidden) { Muted("Réaffiche les montants pour modifier."); return@BottomSheet }
        Muted("Une règle classe automatiquement les libellés qui contiennent un mot.")
        for (k in listOf(9, 10)) {
            Spacer(Modifier.height(8.dp))
            Text(if (k == 9) "Règles" else "Soldes constatés", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            store.book.rows.filter { it.kind == k && it.key != "bank-balance" }.forEach { r ->
                AmountLine(r.name, if (k == 9) r.cat else euros(r.amount), sub = if (k == 9 && r.key.startsWith("learn:")) "Apprise" else null, onClick = { store.sheet = Sheet.Edit(r, k) })
            }
            TextButton(onClick = { store.sheet = Sheet.Edit(null, k) }) { Text("＋  " + Book.types[k]) }
        }
    }
}

@Composable
private fun ExplainSheet(store: Store, month: YearMonth) {
    val b = remember(store.book, month) { Book.Breakdown(store.book, month, store.cardId()) }
    val flagged = remember(store.book, month) { Book.suspects(store.book, month) }
    val extra = LocalExtra.current
    val go: (String) -> Unit = { f -> store.sheet = null; store.month = month; store.openCategory(f) }
    BottomSheet({ store.sheet = null }, "Dépenses de " + month.label().lowercase(FR)) {
        Muted("Du 1 au ${month.lengthOfMonth()} · date d’achat si fournie")
        Spacer(Modifier.height(6.dp))
        for (i in Book.SOURCES.indices) if (b.count[i] > 0)
            AmountLine(Book.SOURCES[i] + " (${b.count[i]})", euros(b.sums[i], store.hidden), if (i == 5) extra.positive else MaterialTheme.colorScheme.onSurface) { go("@src$i") }
        HorizontalDivider()
        AmountLine("Total net", euros(b.total, store.hidden), MaterialTheme.colorScheme.primary) { go("@out") }
        if (flagged.isNotEmpty()) AmountLine("Inclus · doublons ou débits globaux possibles", flagged.size.toString(), extra.negative) { go("@risk") }
        Spacer(Modifier.height(6.dp))
        Muted("L’encours de carte suit le cycle du prochain débit. Ce total suit le mois civil et inclut aussi le compte courant. Les deux ne s’additionnent pas.")
        if (b.excluded.any { it > 0 }) {
            Spacer(Modifier.height(10.dp))
            Text("Hors dépenses", style = MaterialTheme.typography.titleMedium)
            for (i in Book.OMITTED.indices) if (b.excluded[i] > 0) AmountLine(Book.OMITTED[i], b.excluded[i].toString(), extra.muted) { go("@skip$i") }
        } else Muted("Les virements entre tes comptes et les débits globaux identifiés sont exclus.")
    }
}

@Composable
private fun AfterCardSheet(store: Store, balance: Book.Row) {
    var due by remember { mutableStateOf("") }
    BottomSheet({ store.sheet = null }, "💳  Après le débit carte") {
        AmountLine("Solde du " + balance.date.format(shortDay), euros(balance.amount))
        Muted("Indique le prochain débit carte affiché dans Ma Banque, seulement s’il n’est pas encore déduit du solde.")
        Field("Encours à débiter (€)", due, { due = it }, number = true)
        val n = runCatching { Book.cents(due.trim()) }.getOrNull()
        if (n != null && n >= 0) Text("Après la carte ≈ " + euros(balance.amount - n), style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
        Muted("Simulation temporaire, hors autres mouvements. Rien n’est enregistré.")
    }
}

@Composable
private fun PendingSheet(store: Store) {
    val k = store.bank
    val now = YearMonth.now()
    val rows = store.book.rows.filter { it.kind == 1 && it.amount < 0 }.sortedByDescending { it.date }
    BottomSheet({ store.sheet = null }, "💳  Débit différé") {
        Muted(
            if (k?.config?.has("cardIdentity") == true) "Compte courant et carte sont synchronisés ensemble. Les achats détaillés comptent à leur date d’achat. Les débits globaux repérés restent à contrôler."
            else "Compte courant seul. Pour ajouter la carte : Réglages, Connexion bancaire, Comptes."
        )
        Spacer(Modifier.height(4.dp))
        Muted("L’absence de détail ne signifie pas un encours nul.")
        Spacer(Modifier.height(8.dp))
        rows.forEach { x -> AmountLine(x.name, euros(-x.amount, store.hidden), sub = x.date.format(shortDay) + if (YearMonth.from(x.date) != now) " · autre mois" else "") { store.sheet = Sheet.Edit(x, 1) } }
        if (rows.isEmpty()) Muted("Aucun débit en attente connu.")
        Spacer(Modifier.height(8.dp))
        if (!store.hidden) SoftButton("＋ Ajouter un achat manquant", Modifier.fillMaxWidth()) { store.sheet = Sheet.Edit(null, 1) }
    }
}

@Composable
private fun ConnectDialog(store: Store) {
    var token by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = { store.sheet = null },
        title = { Text("🏦  Connexion bancaire") },
        text = {
            Column {
                Text("Crédit Agricole · lecture seule. Saisis le code CAP de production, puis valide dans le parcours officiel de ta banque.")
                Field("Code CAP_TOKEN", token, { token = it; error = false }, password = true)
                if (error) Text("Code invalide (40 à 128 lettres et chiffres).", color = MaterialTheme.colorScheme.error)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val key = token.trim()
                if (!key.matches(Regex("[a-zA-Z0-9]{40,128}"))) error = true
                else { token = ""; store.sheet = null; store.authorize(key) }
            }) { Text("Choisir la banque") }
        },
        dismissButton = { TextButton(onClick = { store.sheet = null }) { Text("Annuler") } },
    )
}

@Composable
private fun BanksSheet(store: Store, s: Sheet.Banks) {
    BottomSheet({ store.sheet = null }, "Choisir ma caisse") {
        s.names.forEach { n -> Action("🏦  $n") { store.chooseBank(s.fresh, n) } }
    }
}

@Composable
private fun AccountsSheet(store: Store, s: Sheet.Accounts) {
    var error by remember { mutableStateOf<String?>(null) }
    val hasCard = store.bank?.config?.has("cardIdentity") == true
    BottomSheet({ store.sheet = null }, if (s.current < 0) "1 · Mon compte courant" else "2 · Mon encours carte") {
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(bottom = 8.dp)) }
        if (s.current < 0) s.names.forEachIndexed { i, n -> Action("🏦  $n") { error = null; store.sheet = s.copy(current = i) } }
        else {
            s.names.forEachIndexed { j, n -> if (j != s.current) Action("💳  $n") { error = store.link(s.grant, s.current, j) } }
            if (!hasCard) Action("Compte courant uniquement") { error = store.link(s.grant, s.current, -1) }
            if (s.names.size == 1 && hasCard) Muted("Autorise les deux comptes auprès de ta banque.")
            TextButton(onClick = { store.sheet = s.copy(current = -1) }) { Text("‹ Retour") }
        }
    }
}

@Composable
private fun PasswordDialog(store: Store, s: Sheet.Password) {
    var pass by remember { mutableStateOf("") }
    var again by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = { store.sheet = null },
        title = { Text(if (s.backup) "🔐  Mot de passe de sauvegarde" else "📥  Mot de passe de la sauvegarde") },
        text = {
            Column {
                Field("12 caractères minimum", pass, { pass = it; error = false }, password = true)
                if (s.backup) Field("Confirmer", again, { again = it; error = false }, password = true)
                if (error) Text("Au moins 12 caractères, identiques.", color = MaterialTheme.colorScheme.error)
            }
        },
        confirmButton = {
            TextButton(enabled = !store.busy, onClick = {
                if (pass.length < 12 || s.backup && pass != again) error = true
                else if (s.backup) store.backup(s.uri, pass) else store.restore(s.uri, pass)
            }) { Text("Continuer") }
        },
        dismissButton = { TextButton(onClick = { store.sheet = null }) { Text("Annuler") } },
    )
}

@Composable
private fun ImportChoiceSheet(store: Store, files: Files) {
    BottomSheet({ store.sheet = null }, "📥  Importer un relevé") {
        Muted("Excel, ODS ou CSV. Utile pour l’historique ou un complément.")
        listOf("🏦  Compte courant", "💳  Encours carte", "🧾  Achats carte déjà réglés").forEachIndexed { i, s ->
            Action(s) { store.importMode = i; store.sheet = null; files.import() }
        }
    }
}

@Composable
private fun ImportSheet(store: Store, s: Sheet.Import) {
    val seen = remember { HashSet<String>().also { set -> store.book.rows.filter { it.kind < 5 }.forEach { set.add(it.fingerprint()) } } }
    val same = remember { s.rows.map { !seen.add(it.fingerprint()) } }
    val checked = remember { mutableStateListOf(*same.map { !it }.toTypedArray()) }
    BottomSheet({ store.sheet = null }, "Contrôle avant import") {
        Muted("${s.rows.size} détectées · ${same.count { it }} similaires · ${s.errors} erreurs · ${s.skipped} ignorées")
        Muted("Les lignes semblables à l’existant sont décochées. Vérifie les signes.")
        Spacer(Modifier.height(8.dp))
        s.rows.forEachIndexed { i, r ->
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable { checked[i] = !checked[i] }) {
                Checkbox(checked[i], { checked[i] = it })
                Column(Modifier.weight(1f)) {
                    Text(r.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Muted((if (same[i]) "Similaire · " else "") + r.date + " · " + Book.types[r.kind] + " · " + r.cat)
                }
                Text(euros(r.amount, sign = true), fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(Modifier.height(10.dp))
        val chosen = s.rows.filterIndexed { i, _ -> checked[i] }
        PrimaryButton("Importer ${chosen.size} lignes", Modifier.fillMaxWidth(), enabled = chosen.isNotEmpty()) { store.importRows(chosen) }
    }
}
