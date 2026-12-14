package cap.finance

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

/** Calculs partagés par l’accueil. */
class HomeData(store: Store) {
    val book = store.book
    val bank = store.bank
    val now: YearMonth = YearMonth.now()
    val totals: Book.Totals = book.totals(now)
    val model = Template(book)
    val sorted = book.rows.sortedByDescending { it.date }
    val balance: Book.Row? = run {
        val k = bank
        var b = sorted.firstOrNull { it.key == "bank-balance" && k?.config?.optBoolean("balance") == true }
        if (b == null && k?.ready() != true && k?.config?.has("last") != true) b = sorted.firstOrNull { it.kind == 10 && it.key != "bank-balance" }
        b
    }
    val review = book.rows.count { it.kind == 13 && YearMonth.from(it.date) == now }
    val unknown = book.rows.count { (Book.income(it) || Book.expense(it)) && it.cat == Classifier.UNKNOWN && YearMonth.from(it.date) == now }
    val flagged: Set<Book.Row> = Book.suspects(book, now)
    val waiting = book.rows.count { it.kind == 1 && it.amount < 0 }
    val holds = book.rows.filter { it.kind == 1 && it.amount < 0 && it.key.startsWith("eb:" + (bank?.config?.optString("identity") ?: "") + ":") }.sumOf { -it.amount }
    val future = sorted.filter { it.kind == 13 && it.key.startsWith("eb:") && it.date.isAfter(LocalDate.now()) }.take(2)
    val goals = book.rows.filter { it.kind == 8 }.sortedBy { it.date }
}

fun saved(book: Book, goal: Book.Row) = book.rows.filter { (it.kind == 11 || it.kind == 14) && it.cat == goal.name }.sumOf { it.amount }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(store: Store) {
    val version = store.bankVersion
    val d = remember(store.book, version) { HomeData(store) }
    val hidden = store.hidden
    val extra = LocalExtra.current
    val list = rememberLazyListState()
    LazyColumn(state = list, contentPadding = screenPadding, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (d.book.rows.isEmpty() && d.bank?.ready() != true) item("welcome") {
            Panel {
                Text("👋  Bienvenue dans CAP", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(6.dp))
                Muted("Tu utilises déjà CAP ? Restaure ta sauvegarde avant de connecter la banque.")
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PrimaryButton("🔐 Restaurer", Modifier.weight(1f)) { store.sheet = Sheet.Settings }
                    SoftButton("🏦 Connecter", Modifier.weight(1f)) { store.connect() }
                }
            }
        }
        item("hero") { Hero(store, d) }
        item("month") { MonthCard(store, d) }
        if (d.unknown > 0 || d.review > 0 || d.flagged.isNotEmpty()) item("alerts") {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (d.unknown > 0) Tag("🏷️ ${d.unknown} à classer", extra.warning) { store.openCategory(Classifier.UNKNOWN) }
                if (d.review > 0) Tag("🔎 ${d.review} à vérifier", extra.negative) { store.openCategory("#") }
                if (d.flagged.isNotEmpty()) Tag("⚠️ ${d.flagged.size} doublons possibles", extra.negative) { store.openCategory("@risk") }
            }
        }
        item("card") { CardPanel(store, d) }
        if (d.model.caps.isNotEmpty()) item("envelopes") { EnvelopesCard(store, d) }
        item("goal") { GoalTeaser(store, d) }
        item("recent") { Recent(store, d) }
    }
}

@Composable
private fun Hero(store: Store, d: HomeData) {
    val extra = LocalExtra.current
    val b = d.balance
    val ready = d.bank?.ready() == true
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(heroBrush(extra.heroStart, extra.heroEnd))
    ) {
        Waves(Modifier.matchParentSize())
        Column(Modifier.padding(20.dp)) {
            Text(
                if (b == null) "Compte courant" else (if (b.key == "bank-balance") "Compte courant" else "Solde manuel") + " · au " + b.date.format(shortDay),
                color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelLarge,
            )
            Spacer(Modifier.height(4.dp))
            if (b == null) Text("Solde indisponible", color = Color.White, style = MaterialTheme.typography.headlineMedium)
            else AnimatedMoney(b.amount, store.hidden, MaterialTheme.typography.displaySmall, Color.White)
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Metric("↙ Recettes du mois", d.totals.income, store.hidden) { store.openCategory("@in") }
                Metric("↗ Dépenses du mois", d.totals.out, store.hidden) { store.openCategory("@out") }
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (store.syncing) "Actualisation en cours…" else d.bank?.status() ?: "",
                    color = Color.White.copy(alpha = 0.75f), style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f),
                )
                Surface(
                    shape = RoundedCornerShape(50), color = Color.White.copy(alpha = 0.18f),
                    modifier = Modifier.clip(RoundedCornerShape(50)).clickable(enabled = !store.busy) { if (ready) store.refresh() else store.connect() },
                ) {
                    Text(
                        if (ready) "🔄  Actualiser" else if (d.bank?.config?.optBoolean("expired") == true) "🔑  Renouveler" else "🏦  Connecter",
                        color = Color.White, style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    )
                }
            }
        }
    }
}

/** Houle décorative en bas de la carte principale. */
@Composable
private fun Waves(modifier: Modifier) {
    Canvas(modifier) {
        val w = size.width; val h = size.height
        for ((i, alpha) in listOf(0.07f, 0.05f).withIndex()) {
            val base = h * (0.62f + i * 0.12f)
            val p = Path().apply {
                moveTo(0f, base)
                cubicTo(w * 0.25f, base - 40f, w * 0.5f, base + 40f, w * 0.75f, base)
                cubicTo(w * 0.88f, base - 20f, w * 0.95f, base - 10f, w, base - 18f)
                lineTo(w, h); lineTo(0f, h); close()
            }
            drawPath(p, Color.White.copy(alpha = alpha))
        }
        drawCircle(Ink.Sand.copy(alpha = 0.22f), radius = 44f, center = Offset(w - 70f, 70f))
    }
}

@Composable
private fun MonthCard(store: Store, d: HomeData) {
    val extra = LocalExtra.current
    val m = d.model
    Panel(onClick = { store.go(2) }) {
        if (m.caps.isEmpty()) {
            Text("✨  Ton mois idéal", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(4.dp))
            Muted("Indique ton salaire, tes charges et tes enveloppes une seule fois. CAP calcule ce que tu peux dépenser et épargner.")
            Spacer(Modifier.height(12.dp))
            PrimaryButton("🎯  Créer mon budget", Modifier.fillMaxWidth()) { store.go(2) }
        } else {
            val left = m.left(d.totals)
            val days = (d.now.lengthOfMonth() - LocalDate.now().dayOfMonth + 1).coerceAtLeast(1)
            Text("Reste dans mes enveloppes", style = MaterialTheme.typography.labelLarge, color = extra.muted)
            AnimatedMoney(left, store.hidden, MaterialTheme.typography.headlineMedium, if (left < 0) extra.negative else extra.positive)
            Spacer(Modifier.height(8.dp))
            Gauge(m.used(d.totals), m.variable)
            Spacer(Modifier.height(8.dp))
            Row {
                Muted(if (left >= 0) "≈ ${euros(left / days, store.hidden)} par jour pendant $days j" else "Dépassement de ${euros(-left, store.hidden)}", Modifier.weight(1f))
                Muted("sur ${euros(m.variable, store.hidden)}")
            }
            if (d.review > 0 || d.flagged.isNotEmpty()) Text("Provisoire · opérations à vérifier", color = extra.warning, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun CardPanel(store: Store, d: HomeData) {
    val extra = LocalExtra.current
    val k = d.bank ?: return
    val hasCard = k.config.has("cardIdentity")
    if (!hasCard && d.waiting == 0 && d.future.isEmpty() && d.balance == null) return
    Panel {
        Text("💳  Carte et à venir", style = MaterialTheme.typography.titleLarge)
        if (hasCard) {
            AmountLine("Encours carte", if (k.config.has("cardBalance")) euros(k.config.optLong("cardBalance"), store.hidden) else "Non transmis", sub = "Cycle de débit différé, à part du solde")
        }
        d.future.forEach { x ->
            AmountLine(x.date.format(shortDay) + " · à confirmer", euros(x.amount, store.hidden), extra.warning, sub = x.name) { store.sheet = Sheet.Operation(x) }
        }
        if (d.waiting > 0) {
            AmountLine("Débits en attente", euros(d.totals.pending, store.hidden), extra.negative) { store.sheet = Sheet.Pending }
            val b = d.balance
            if (b != null && b.key == "bank-balance" && b.name == "Solde comptable" && d.holds > 0)
                AmountLine("Solde après ces débits ≈", euros(b.amount - d.holds, store.hidden))
        } else Muted("Aucun débit en attente connu", Modifier.padding(vertical = 6.dp))
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            val b = d.balance
            if (b != null) SoftButton("🧮 Après la carte", Modifier.weight(1f)) { if (store.hidden) store.msg("Réaffiche les montants.") else store.sheet = Sheet.AfterCard(b) }
            SoftButton("📋 Détail", Modifier.weight(1f)) { store.sheet = Sheet.Pending }
        }
    }
}

@Composable
private fun EnvelopesCard(store: Store, d: HomeData) {
    val extra = LocalExtra.current
    Panel {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("🎯  Mes enveloppes", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            Text("Tout voir ›", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge, modifier = Modifier.clickable { store.go(2) })
        }
        Spacer(Modifier.height(6.dp))
        val caps = d.model.caps.values.sortedByDescending { d.totals.by.getOrDefault(it.cat, 0L).toDouble() / it.amount.coerceAtLeast(1) }
        caps.forEach { x ->
            val used = d.totals.by.getOrDefault(x.cat, 0L)
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable { store.openCategory(x.cat) }.padding(vertical = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CategoryBadge(x.cat, 36.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(x.cat, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        if (used > x.amount) "+" + euros(used - x.amount, store.hidden) else "reste " + euros(x.amount - used, store.hidden),
                        color = if (used > x.amount) extra.negative else extra.positive, fontWeight = FontWeight.SemiBold,
                    )
                }
                Spacer(Modifier.height(6.dp))
                Gauge(used, x.amount, color = Categories.color(x.cat), height = 8.dp)
            }
        }
    }
}

@Composable
private fun GoalTeaser(store: Store, d: HomeData) {
    val goal = d.goals.firstOrNull()
    Panel(onClick = { store.go(2) }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (goal == null) {
                Column(Modifier.weight(1f)) {
                    Text("🌴  Polynésie 2027", style = MaterialTheme.typography.titleLarge)
                    Muted("Crée ton objectif de voyage et suis ta progression.")
                }
            } else {
                val s = saved(d.book, goal)
                val ratio = if (goal.amount <= 0) 0f else s.toFloat() / goal.amount
                Ring(ratio, Modifier.size(74.dp), color = Ink.Turquoise) {
                    Text(if (store.hidden) "•%" else "${(ratio * 100).toInt().coerceIn(0, 100)} %", style = MaterialTheme.typography.titleSmall)
                }
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text("🌴  " + goal.name, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    val days = ChronoUnit.DAYS.between(LocalDate.now(), goal.date)
                    Muted(euros(s, store.hidden) + " sur " + euros(goal.amount, store.hidden))
                    Muted(if (days >= 0) "J − $days" else "Échéance passée")
                }
            }
        }
    }
}

@Composable
private fun Recent(store: Store, d: HomeData) {
    val extra = LocalExtra.current
    val rows = d.sorted.filter { it.kind < 5 && YearMonth.from(it.date) == d.now }.take(4)
    Panel {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("🧾  Derniers mouvements", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            Text("Tout voir ›", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge, modifier = Modifier.clickable { store.go(1) })
        }
        if (rows.isEmpty()) Muted("Aucun mouvement ce mois", Modifier.padding(vertical = 8.dp))
        rows.forEach { r ->
            AmountLine(
                r.name, euros(r.amount, store.hidden, sign = true), if (r.amount > 0) extra.positive else MaterialTheme.colorScheme.onSurface,
                sub = r.date.format(shortDay) + " · " + (if (r.cat.contains("|")) "Répartie" else r.cat),
                onClick = { store.sheet = Sheet.Operation(r) },
                lead = { CategoryBadge(r.cat, 38.dp) },
            )
        }
    }
}
