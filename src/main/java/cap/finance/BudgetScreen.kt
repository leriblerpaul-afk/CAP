package cap.finance

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

@Composable
fun BudgetScreen(store: Store) {
    val model = remember(store.book) { Template(store.book) }
    val hidden = store.hidden
    val extra = LocalExtra.current
    LazyColumn(contentPadding = screenPadding, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item("hero") {
            val saving = model.saving()
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(heroBrush(extra.heroStart, extra.heroEnd))) {
                Column(Modifier.padding(20.dp)) {
                    Text("Épargne possible par mois", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelLarge)
                    AnimatedMoney(saving, hidden, MaterialTheme.typography.displaySmall, if (saving < 0) Ink.Coral else Color(0xFF9AFFE0))
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Metric("Revenus", model.income, hidden) {}
                        Metric("Charges et enveloppes", model.fixed + model.variable, hidden) {}
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        if (saving < 0) "⚠️  Budget en déficit" else "🌱  Sur un an : ${euros(12 * saving, hidden)}",
                        color = Ink.Sand, style = MaterialTheme.typography.titleSmall,
                    )
                }
            }
        }
        item("intro") {
            Column {
                if (model.income == 0L && model.fixed == 0L && model.variable == 0L && model.target == 0L)
                    PrimaryButton("🚀  Démarrer en une minute", Modifier.fillMaxWidth()) { guard(store) { store.sheet = Sheet.Setup } }
                Muted("Un mois type, sans date. Il sert à estimer ton épargne ; il ne crée aucune opération bancaire.", Modifier.padding(horizontal = 4.dp, vertical = 6.dp))
            }
        }
        item("income") { TemplateSection(store, 5, "💰  Revenus", model.income, "＋ Ajouter un revenu") }
        item("fixed") { TemplateSection(store, 6, "🏠  Charges fixes", model.fixed, "＋ Ajouter une charge") }
        item("caps") { TemplateSection(store, 7, "🎨  Enveloppes", model.variable, "＋ Ajouter une enveloppe") }
        item("target") { SavingTarget(store, model) }
        item("goalsTitle") { SectionTitle("🌴  Mes objectifs") }
        val goals = store.book.rows.filter { it.kind == 8 }.sortedBy { it.date }
        if (goals.isEmpty()) item("noGoal") {
            Panel {
                Text("Polynésie 2027", style = MaterialTheme.typography.titleLarge)
                Muted("Chaque euro a une destination. Crée ton objectif pour suivre l’effort mensuel et la date d’atteinte.")
            }
        }
        goals.forEach { g -> item("goal" + g.name) { GoalCard(store, g, model) } }
        item("newGoal") { SoftButton("＋  Créer un objectif", Modifier.fillMaxWidth()) { guard(store) { store.sheet = Sheet.Edit(null, 8) } } }
    }
}

fun guard(store: Store, action: () -> Unit) {
    if (store.hidden) store.msg("Réaffiche les montants pour modifier.") else action()
}

@Composable
private fun TemplateSection(store: Store, k: Int, title: String, total: Long, add: String) {
    val model = remember(store.book) { Template(store.book) }
    val hidden = store.hidden
    val rows = store.book.rows.filter { it.kind == k && (k != 7 || model.caps[it.cat] === it) }
    Panel {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            AnimatedMoney(total, hidden, MaterialTheme.typography.titleMedium, MaterialTheme.colorScheme.primary)
        }
        if (rows.isEmpty()) Muted(
            when (k) { 5 -> "Salaire, primes, aides…"; 6 -> "Loyer, énergie, assurances, abonnements…"; else -> "Courses, restaurants, loisirs… chaque enveloppe a sa jauge." },
            Modifier.padding(vertical = 6.dp),
        )
        rows.forEach { x ->
            val freq = when (x.key) { "annual" -> " · annuel"; "quarter" -> " · trimestriel"; else -> "" }
            AmountLine(
                x.name, euros(if (k == 6) Template.monthly(x) else x.amount, hidden),
                sub = if (k == 6 && freq.isNotEmpty()) euros(x.amount, hidden) + freq else if (k == 7) Categories.groupOf(x.cat).name else null,
                onClick = { guard(store) { store.sheet = Sheet.TemplateLine(x, k, x.name) } },
                lead = { CategoryBadge(if (k == 5) "Salaire" else if (k == 7) x.cat else Categories.strip(x.name), 36.dp) },
            )
        }
        Spacer(Modifier.height(6.dp))
        SoftButton(add, Modifier.fillMaxWidth()) {
            guard(store) {
                if (k != 7) store.sheet = Sheet.TemplateLine(null, k)
                else store.picker = PickerRequest("🎯 Nouvelle enveloppe", income = false, refund = false, envelope = true, row = null) { name, _ ->
                    store.sheet = Sheet.TemplateLine(null, 7, name)
                }
            }
        }
    }
}

@Composable
private fun SavingTarget(store: Store, model: Template) {
    val hidden = store.hidden
    val extra = LocalExtra.current
    val target = store.book.rows.firstOrNull { it.kind == 12 }
    var extraFun by remember { mutableFloatStateOf(0f) }
    Panel {
        Text("🐷  Épargne visée", style = MaterialTheme.typography.titleLarge)
        AmountLine("Objectif mensuel", euros(model.target, hidden), MaterialTheme.colorScheme.primary, onClick = { guard(store) { store.sheet = Sheet.TemplateLine(target, 12, "Épargne") } })
        val free = model.free()
        AmountLine(if (free < 0) "Il manque" else "Encore à répartir", euros(Math.abs(free), hidden), if (free < 0) extra.negative else extra.positive)
        if (!hidden) {
            Spacer(Modifier.height(6.dp))
            Text("Et si je dépensais plus en loisirs ?", style = MaterialTheme.typography.titleSmall)
            Slider(
                value = extraFun, onValueChange = { extraFun = it }, valueRange = 0f..300f, steps = 59,
                colors = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.primary),
            )
            val plus = (extraFun.toLong() / 5) * 500
            Muted(if (plus == 0L) "Glisse pour tester de 0 à 300 € de plus par mois." else "Loisirs +${euros(plus)} · épargne ${euros(model.saving() - plus)} par mois")
        }
    }
}

@Composable
private fun GoalCard(store: Store, g: Book.Row, model: Template) {
    val hidden = store.hidden
    val extra = LocalExtra.current
    val s = saved(store.book, g)
    val left = (g.amount - s).coerceAtLeast(0)
    val now = LocalDate.now()
    val days = ChronoUnit.DAYS.between(now, g.date)
    val months = (ChronoUnit.MONTHS.between(YearMonth.now(), YearMonth.from(g.date)) + 1).coerceAtLeast(0)
    val ratio = if (g.amount <= 0) 0f else s.toFloat() / g.amount
    var plus by remember { mutableFloatStateOf(0f) }
    Panel {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Ring(ratio, Modifier.size(104.dp), color = Ink.Turquoise, thickness = 12.dp) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🏝️", fontSize = 24.sp)
                    Text(if (hidden) "•%" else "${(ratio * 100).toInt().coerceIn(0, 100)} %", style = MaterialTheme.typography.titleSmall)
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(g.name, style = MaterialTheme.typography.titleLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Muted(if (days >= 0) "J − $days · " + g.date.format(DateTimeFormatter.ofPattern("d MMMM yyyy", FR)) else "Échéance passée")
                Spacer(Modifier.height(4.dp))
                Text(euros(s, hidden) + " sur " + euros(g.amount, hidden), style = MaterialTheme.typography.titleMedium)
            }
        }
        Spacer(Modifier.height(10.dp))
        Milestones(ratio)
        Spacer(Modifier.height(6.dp))
        AmountLine("Reste à épargner", euros(left, hidden))
        AmountLine("Effort mensuel", euros(Book.monthly(g, now, s), hidden), MaterialTheme.colorScheme.primary, sub = if (months > 0) "sur $months mois" else null)
        val deadlines = store.book.rows.filter { (it.kind == 15 || it.kind == 14 || it.kind == 11) && it.cat == g.name }.sortedByDescending { it.date }
        if (deadlines.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            Text("Versements et échéances", style = MaterialTheme.typography.titleSmall)
            deadlines.take(6).forEach { x ->
                AmountLine(
                    x.name, euros(x.amount, hidden), if (x.kind == 15) extra.warning else extra.positive,
                    sub = x.date.format(DateTimeFormatter.ofPattern("d MMM yyyy", FR)) + if (x.kind == 15) " · échéance prévue" else "",
                    onClick = { guard(store) { store.sheet = Sheet.Edit(x, x.kind) } },
                )
            }
        }
        if (!hidden && months > 0) {
            Spacer(Modifier.height(6.dp))
            Text("Et si j’économisais plus ?", style = MaterialTheme.typography.titleSmall)
            Slider(value = plus, onValueChange = { plus = it }, valueRange = 0f..200f, steps = 39)
            val add = (plus.toLong() / 5) * 500
            val baseline = model.target
            val projection = s + baseline * (months - 1).coerceAtLeast(0) + if (months > 0) (baseline - store.book.totals(YearMonth.now()).saved).coerceAtLeast(0L) else 0L
            Muted("+${euros(add)} / mois → au départ ≈ ${euros(projection + add * months)}" + if (projection + add * months >= g.amount) " 🎉 objectif atteint" else "")
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PrimaryButton("＋ Versement", Modifier.weight(1f)) { guard(store) { store.sheet = Sheet.Edit(null, 11, g.name) } }
            SoftButton("📅 Échéance", Modifier.weight(1f)) { guard(store) { store.sheet = Sheet.Edit(null, 15, g.name) } }
        }
        TextButton(onClick = { guard(store) { store.sheet = Sheet.Edit(g, 8) } }, modifier = Modifier.fillMaxWidth()) { Text("Modifier l’objectif") }
    }
}

/** Paliers 25, 50, 75 et 100 %, célébrés quand ils sont franchis. */
@Composable
private fun Milestones(ratio: Float) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        listOf(0.25f to "🛶", 0.5f to "⛵", 0.75f to "🚤", 1f to "🏝️").forEach { (step, icon) ->
            val reached = ratio >= step
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier.size(38.dp).clip(RoundedCornerShape(12.dp))
                        .background(if (reached) Ink.Turquoise.copy(alpha = 0.25f) else LocalExtra.current.track),
                    contentAlignment = Alignment.Center,
                ) { Text(if (reached) icon else "·", fontSize = 18.sp) }
                Text("${(step * 100).toInt()} %", style = MaterialTheme.typography.bodySmall, color = LocalExtra.current.muted)
            }
        }
    }
}
