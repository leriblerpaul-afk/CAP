package cap.finance

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

/** Données d’un mois pour l’écran Opérations. */
class MonthData(val book: Book, val month: YearMonth, val card: String) {
    val totals: Book.Totals = book.totals(month)
    val credits = Book.Credits(book, month)
    val flagged: Set<Book.Row> = Book.suspects(book, month)
    val rows = book.rows.filter { YearMonth.from(it.date) == month }.sortedByDescending { it.date }
    val review = rows.count { it.kind == 13 }
    val unknown = rows.count { (Book.income(it) || Book.expense(it)) && it.cat == Classifier.UNKNOWN }
    val model = Template(book)

    /** Dépenses regroupées par groupe puis sous-catégorie, triées par montant. */
    val expenseGroups: List<Pair<Group, List<Pair<String, Long>>>> = group(totals.by)
    val incomeGroups: List<Pair<Group, List<Pair<String, Long>>>> = group(credits.by)

    private fun group(by: Map<String, Long>): List<Pair<Group, List<Pair<String, Long>>>> =
        by.entries.groupBy { Categories.groupOf(it.key) }
            .map { (g, list) -> g to list.map { it.key to it.value }.sortedByDescending { it.second } }
            .sortedByDescending { (_, l) -> l.sumOf { it.second } }

    val history: List<Pair<String, Long>> = (5 downTo 0).map { i ->
        val m = month.minusMonths(i.toLong())
        m.format(DateTimeFormatter.ofPattern("MMM", FR)).trimEnd('.').let(::cap) to book.totals(m).out.coerceAtLeast(0)
    }
}

fun accepts(r: Book.Row, filter: String, card: String, flagged: Set<Book.Row>): Boolean {
    if (filter.isEmpty()) return true
    if (filter == "#") return r.kind == 13
    if (filter == "@risk") return r in flagged
    if (filter == "@credits") return Book.creditReason(r).isNotEmpty()
    if (filter.startsWith("@inc/")) return Book.income(r) && filter.substring(5) == Book.incomeLabel(r)
    if (filter.startsWith("@src")) return filter == "@src" + Book.source(r, card)
    if (filter.startsWith("@skip")) return filter == "@skip" + Book.omitted(r)
    if (!Book.expense(r) && !Book.income(r)) return false
    val income = Book.income(r)
    if (filter == "@in") return income
    if (filter == "@out") return !income
    if (filter.startsWith("@grp/")) {
        val g = filter.substring(5)
        return if (income) Categories.groupOf(Book.incomeLabel(r)).name == g
        else Book.allocation(r).keys.any { Categories.groupOf(it).name == g }
    }
    return (filter == Classifier.UNKNOWN || !income) && Book.allocation(r).containsKey(filter)
}

fun filterTitle(filter: String): String = when {
    filter == "#" -> "À vérifier"
    filter == "@risk" -> "Doublons possibles"
    filter == "@credits" -> "Crédits hors recettes"
    filter == "@in" -> "Recettes"
    filter == "@out" -> "Dépenses"
    filter.startsWith("@inc/") -> filter.substring(5)
    filter.startsWith("@grp/") -> filter.substring(5)
    filter.startsWith("@src") -> Book.SOURCES[filter.last() - '0']
    filter.startsWith("@skip") -> Book.OMITTED[filter.last() - '0'] + " · hors total"
    filter == Classifier.UNKNOWN -> "À classer"
    else -> filter
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun OperationsScreen(store: Store, files: Files) {
    val version = store.bankVersion
    val d = remember(store.book, store.month, version) { MonthData(store.book, store.month, store.cardId()) }
    val hidden = store.hidden
    val extra = LocalExtra.current
    var limit by rememberSaveable(store.month, store.filter) { mutableIntStateOf(80) }
    val list = rememberLazyListState()
    val q = Book.norm(store.query)
    val shown = remember(d, store.filter, store.query) {
        d.rows.filter { r ->
            (r.kind < 5 || r.kind == 11 || r.kind == 13) && accepts(r, store.filter, d.card, d.flagged) &&
                Book.norm(r.name + " " + r.cat + " " + Book.types[r.kind]).contains(q)
        }
    }
    val days = remember(shown, limit) { shown.take(limit).groupBy { it.date } }

    LazyColumn(state = list, contentPadding = screenPadding, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item("months") { MonthSelector(store) }
        if (store.filter.isEmpty()) {
            item("summary") { Summary(store, d) }
            item("toggle") {
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    SegmentedButton(store.expenseView, { store.expenseView = true }, SegmentedButtonDefaults.itemShape(0, 2), colors = segmentColors()) { Text("Dépenses") }
                    SegmentedButton(!store.expenseView, { store.expenseView = false }, SegmentedButtonDefaults.itemShape(1, 2), colors = segmentColors()) { Text("Recettes") }
                }
            }
            item("breakdown") { Breakdown(store, d) }
            if (store.expenseView) item("history") {
                Panel {
                    Text("📈  Évolution des dépenses", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(12.dp))
                    if (hidden) Muted("Montants masqués") else Bars(d.history, 5) { i -> store.month = store.month.minusMonths((5 - i).toLong()) }
                    val avg = d.history.take(5).filter { it.second > 0 }.map { it.second }.let { if (it.isEmpty()) 0 else it.sum() / it.size }
                    if (avg > 0) {
                        Spacer(Modifier.height(8.dp))
                        val diff = d.totals.out - avg
                        Muted("Moyenne des mois précédents ${euros(avg, hidden)} · " + (if (diff > 0) "+" else "") + euros(diff, hidden) + " ce mois")
                    }
                }
            }
        } else item("filter") { FilterHeader(store, d) }

        item("search") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = store.query, onValueChange = { store.query = it }, singleLine = true,
                    placeholder = { Text("🔍  Rechercher une opération") }, shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                FilledIconButton(
                    onClick = { if (hidden) store.msg("Réaffiche les montants pour modifier.") else store.sheet = Sheet.Edit(null, 0) },
                    modifier = Modifier.size(56.dp), shape = RoundedCornerShape(18.dp),
                ) { Text("＋", fontSize = 24.sp, color = MaterialTheme.colorScheme.onPrimary) }
                Spacer(Modifier.width(6.dp))
                FilledIconButton(
                    onClick = { if (hidden) store.msg("Réaffiche les montants pour importer.") else store.sheet = Sheet.ImportChoice },
                    modifier = Modifier.size(56.dp), shape = RoundedCornerShape(18.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                ) { Text("📥", fontSize = 20.sp) }
            }
        }

        if (shown.isEmpty()) item("empty") {
            Panel {
                Text("Aucune opération", style = MaterialTheme.typography.titleLarge)
                Muted(if (store.query.isNotEmpty()) "Essaie un autre mot." else "Choisis un autre mois ou ajoute une opération.")
                if (store.filter == "@in" && d.credits.by.isEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    Muted("Le salaire du budget type est une prévision : il n’apparaît pas ici. Vérifie le mois de réception et la synchronisation du compte courant.")
                }
            }
        }
        days.forEach { (day, rows) ->
            stickyHeader("h$day") {
                Text(
                    cap(day.format(dayTitle)), style = MaterialTheme.typography.labelLarge, color = extra.muted,
                    modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).padding(vertical = 6.dp, horizontal = 4.dp),
                )
            }
            item("d$day") {
                Panel(padding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 6.dp)) {
                    rows.forEach { r -> OperationLine(store, r, d.card) }
                }
            }
        }
        if (shown.size > limit) item("more") {
            TextButton(onClick = { limit += 80 }, modifier = Modifier.fillMaxWidth()) { Text("Voir la suite (${shown.size - limit})") }
        }
    }
}

@Composable
private fun MonthSelector(store: Store) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        FilledIconButton(onClick = { store.month = store.month.minusMonths(1) }, colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
            Text("‹", fontSize = 22.sp, color = MaterialTheme.colorScheme.onSurface)
        }
        androidx.compose.animation.AnimatedContent(store.month, Modifier.weight(1f), label = "month") { m ->
            Text(m.label(), style = MaterialTheme.typography.titleLarge, textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.fillMaxWidth())
        }
        FilledIconButton(
            onClick = { store.month = store.month.plusMonths(1) }, enabled = store.month < YearMonth.now(),
            colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        ) { Text("›", fontSize = 22.sp, color = MaterialTheme.colorScheme.onSurface) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Summary(store: Store, d: MonthData) {
    val extra = LocalExtra.current
    val t = d.totals
    val hidden = store.hidden
    val scale = maxOf(Math.abs(t.out), Math.abs(t.income), 1L)
    Panel {
        Row {
            Column(Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).clickable { store.openCategory("@in") }.padding(4.dp)) {
                Text("↙ Recettes", color = extra.muted, style = MaterialTheme.typography.labelMedium)
                AnimatedMoney(t.income, hidden, MaterialTheme.typography.headlineSmall, extra.positive)
            }
            Column(Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).clickable { store.openCategory("@out") }.padding(4.dp), horizontalAlignment = Alignment.End) {
                Text("↗ Dépenses", color = extra.muted, style = MaterialTheme.typography.labelMedium)
                AnimatedMoney(t.out, hidden, MaterialTheme.typography.headlineSmall, MaterialTheme.colorScheme.onSurface)
            }
        }
        Spacer(Modifier.height(10.dp))
        if (!hidden) {
            Gauge(t.income, scale, color = extra.positive, height = 8.dp)
            Spacer(Modifier.height(6.dp))
            Gauge(t.out, scale, color = Ink.Coral, height = 8.dp)
            Spacer(Modifier.height(10.dp))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            val net = t.income - t.out
            Text(if (net >= 0) "Excédent du mois" else "Déficit du mois", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
            Text(euros(Math.abs(net), hidden), color = if (net >= 0) extra.positive else extra.negative, style = MaterialTheme.typography.titleMedium)
        }
        Muted("Hors solde de départ et virements internes.")
        Spacer(Modifier.height(10.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Tag("🔍 D’où vient ce total ?", MaterialTheme.colorScheme.primary) { store.sheet = Sheet.Explain(d.month) }
            if (d.unknown > 0) Tag("🏷️ ${d.unknown} à classer", extra.warning) { store.openCategory(Classifier.UNKNOWN) }
            if (d.review > 0) Tag("🔎 ${d.review} à vérifier", extra.negative) { store.openCategory("#") }
            if (d.flagged.isNotEmpty()) Tag("⚠️ ${d.flagged.size} chevauchements", extra.negative) { store.openCategory("@risk") }
            if (d.credits.excluded > 0) Tag("↩ ${d.credits.excluded} crédit" + (if (d.credits.excluded > 1) "s" else "") + " hors recettes", extra.muted) { store.openCategory("@credits") }
        }
    }
}

@Composable
private fun Breakdown(store: Store, d: MonthData) {
    val expenses = store.expenseView
    val groups = if (expenses) d.expenseGroups else d.incomeGroups
    val hidden = store.hidden
    var selected by remember(groups) { mutableIntStateOf(-1) }
    val positive = groups.map { (g, l) -> g to l.sumOf { it.second } }
    val total = positive.sumOf { it.second.coerceAtLeast(0) }
    Panel {
        Text(if (expenses) "🍩  Répartition des dépenses" else "💶  Origine des recettes", style = MaterialTheme.typography.titleLarge)
        if (groups.isEmpty()) {
            Spacer(Modifier.height(8.dp))
            Muted(if (expenses) "Aucune dépense enregistrée ce mois." else "Aucune recette comptabilisée ce mois.")
            val latest = d.credits.latest
            if (!expenses && latest != null) TextButton(onClick = { store.month = latest; store.openCategory("@in") }) { Text("📆 Dernières recettes · ${latest.label()}") }
            return@Panel
        }
        if (!hidden && total > 0) {
            Spacer(Modifier.height(12.dp))
            Donut(
                positive.map { it.second.coerceAtLeast(0) to it.first.color },
                Modifier.fillMaxWidth().height(210.dp), selected = selected,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val pick = positive.getOrNull(selected)
                    Text(pick?.first?.emoji ?: (if (expenses) "🧾" else "💶"), fontSize = 22.sp)
                    Text(euros(pick?.second ?: total, hidden), style = MaterialTheme.typography.titleLarge)
                    Muted(pick?.first?.name ?: "${groups.size} groupes")
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        groups.forEachIndexed { i, (g, items) ->
            val sum = items.sumOf { it.second }
            val open = selected == i
            Column(Modifier.fillMaxWidth().animateContentSize()) {
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable { selected = if (open) -1 else i }.padding(vertical = 9.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(12.dp).clip(CircleShape).background(g.color))
                    Spacer(Modifier.width(10.dp))
                    Text(g.emoji + "  " + g.name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (!hidden && total > 0 && sum > 0) Text(String.format(FR, "%.0f %%  ", 100.0 * sum / total), color = LocalExtra.current.muted, style = MaterialTheme.typography.bodySmall)
                    Text(euros(sum, hidden), style = MaterialTheme.typography.titleMedium)
                    val turn by animateFloatAsState(if (open) 90f else 0f, label = "chevron")
                    Text("  ›", color = LocalExtra.current.muted, modifier = Modifier.rotate(turn))
                }
                AnimatedVisibility(open) {
                    Column(Modifier.padding(start = 22.dp)) {
                        items.forEach { (name, value) ->
                            AmountLine(name, euros(value, hidden), onClick = { store.openCategory(if (expenses) name else "@inc/$name") }, lead = { CategoryBadge(name, 32.dp) })
                        }
                        if (items.size > 1) TextButton(onClick = { store.openCategory("@grp/" + g.name) }) { Text("Toutes les opérations « ${g.name} »") }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterHeader(store: Store, d: MonthData) {
    val f = store.filter
    val hidden = store.hidden
    val extra = LocalExtra.current
    Panel {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val isCategory = !f.startsWith("@") && f != "#"
            if (isCategory) { CategoryBadge(f, 44.dp); Spacer(Modifier.width(12.dp)) }
            Column(Modifier.weight(1f)) {
                Text(filterTitle(f), style = MaterialTheme.typography.titleLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (isCategory && f != Classifier.UNKNOWN) Muted(Categories.groupOf(f).name)
            }
            TextButton(onClick = { store.filter = "" }) { Text("✕ Fermer") }
        }
        when {
            f == "@credits" -> Muted("Un remboursement réduit les dépenses. Les virements internes et crédits en attente ne sont pas des revenus encaissés.")
            f == "@risk" -> Muted("Ces lignes sont déjà comptées. Touche une ligne pour écarter un doublon ou signaler un débit global.")
            f == "#" -> Muted("Hors total tant que leur nature n’est pas confirmée.")
            f == Classifier.UNKNOWN -> Muted("Touche une opération pour lui donner une catégorie. Coche « Mémoriser » pour classer automatiquement les suivantes.")
            f == "@in" -> AnimatedMoney(d.totals.income, hidden, MaterialTheme.typography.headlineMedium, extra.positive)
            f == "@out" -> AnimatedMoney(d.totals.out, hidden, MaterialTheme.typography.headlineMedium)
            f.startsWith("@inc/") -> AnimatedMoney(d.credits.by.getOrDefault(f.substring(5), 0L), hidden, MaterialTheme.typography.headlineMedium, extra.positive)
            f.startsWith("@grp/") -> AnimatedMoney(
                (if (store.expenseView) d.expenseGroups else d.incomeGroups).firstOrNull { it.first.name == f.substring(5) }?.second?.sumOf { it.second } ?: 0L,
                hidden, MaterialTheme.typography.headlineMedium,
            )
            f.startsWith("@src") || f.startsWith("@skip") -> TextButton(onClick = { store.sheet = Sheet.Explain(d.month) }) { Text("🔍 Détail du calcul") }
            else -> CategoryDetail(store, d, f)
        }
    }
}

@Composable
private fun CategoryDetail(store: Store, d: MonthData, cat: String) {
    val hidden = store.hidden
    val sum = d.totals.by.getOrDefault(cat, 0L)
    val envelope = d.model.caps[cat]
    Spacer(Modifier.height(6.dp))
    AnimatedMoney(sum, hidden, MaterialTheme.typography.headlineMedium)
    if (envelope != null) {
        Spacer(Modifier.height(8.dp))
        Gauge(sum, envelope.amount, color = Categories.color(cat))
        Spacer(Modifier.height(6.dp))
        Muted("Reste ${euros(envelope.amount - sum, hidden)} sur ${euros(envelope.amount, hidden)} · ≈ ${euros(envelope.amount * 7 / d.month.lengthOfMonth(), hidden)} par semaine")
    }
    var avg = 0L; var months = 0
    for (i in 1..6) d.book.totals(d.month.minusMonths(i.toLong())).by[cat]?.let { avg += it; months++ }
    if (months > 0) Muted("Moyenne indicative ${euros(avg / months, hidden)} sur $months mois renseignés")
    val merchants = d.rows.filter { Book.expense(it) && Book.allocation(it).containsKey(cat) }
        .groupBy { Classifier.merchant(it.name).ifEmpty { it.name } }
        .map { (k, v) -> k to v.sumOf { Book.allocation(it)[cat] ?: 0L } }
        .sortedByDescending { it.second }.take(4)
    if (merchants.size > 1) {
        Spacer(Modifier.height(8.dp))
        Text("Où ?", style = MaterialTheme.typography.titleSmall)
        merchants.forEach { (m, v) -> Row { Text(cap(m), Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis); Text(euros(v, hidden)) } }
    }
    Spacer(Modifier.height(10.dp))
    SoftButton(if (envelope == null) "🎯 Créer une enveloppe" else "✏️ Modifier l’enveloppe", Modifier.fillMaxWidth()) {
        if (hidden) store.msg("Réaffiche les montants pour modifier.") else store.sheet = Sheet.TemplateLine(envelope, 7, cat)
    }
}

@Composable
fun OperationLine(store: Store, r: Book.Row, card: String) {
    val extra = LocalExtra.current
    val hidden = store.hidden
    val unknown = r.cat == Classifier.UNKNOWN || r.cat.isEmpty()
    val bucket = Book.source(r, card)
    val skip = Book.omitted(r)
    val origin = when {
        store.filter == "@credits" -> Book.creditReason(r)
        skip >= 0 -> Book.OMITTED[skip] + " · exclu"
        bucket >= 0 -> Book.SOURCES[bucket]
        else -> "Recette"
    }
    val amount = if (r.kind == 11) -r.amount else r.amount
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable { store.sheet = Sheet.Operation(r) }.padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CategoryBadge(r.cat, 42.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(r.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (unknown) Text("🏷️ À classer · ", color = extra.warning, style = MaterialTheme.typography.bodySmall)
                else Text((if (r.cat.contains("|")) "Répartie" else r.cat) + " · ", color = Categories.color(r.cat), style = MaterialTheme.typography.bodySmall, maxLines = 1)
                Text(origin, color = extra.muted, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Spacer(Modifier.width(8.dp))
        Text(
            euros(amount, hidden, sign = true), style = MaterialTheme.typography.titleMedium,
            color = when { skip >= 0 || r.kind == 13 -> extra.muted; amount > 0 -> extra.positive; else -> MaterialTheme.colorScheme.onSurface },
        )
    }
}
