package cap.finance

import android.content.Context
import androidx.compose.ui.graphics.Color
import org.json.JSONObject

/**
 * Catégories sur deux niveaux. Le carnet stocke toujours le nom de la sous-catégorie
 * (ex. « Courses »), ce qui garde le format 0.7.0 intact. Le groupe est déduit ici.
 */
data class Category(val name: String, val emoji: String)

data class Group(
    val name: String,
    val emoji: String,
    val color: Color,
    val items: List<Category>,
    val income: Boolean = false,
)

object Categories {
    private fun c(name: String, emoji: String) = Category(name, emoji)

    val expenses: List<Group> = listOf(
        Group("Alimentation", "🛒", Color(0xFF2BB673), listOf(
            c("Courses", "🛒"), c("Boulangerie", "🥖"), c("Marché", "🧺"), c("Compléments", "🥤"))),
        Group("Restauration", "🍽️", Color(0xFFF2994A), listOf(
            c("Restaurants", "🍜"), c("Fast-food", "🍔"), c("Café", "☕"), c("Livraison repas", "🛵"))),
        Group("Logement", "🏠", Color(0xFF2F80ED), listOf(
            c("Loyer", "🏠"), c("Logement", "🏡"), c("Énergie", "⚡"), c("Eau", "💧"), c("Internet", "🌐"),
            c("Assurance habitation", "🛡️"), c("Maison", "🛋️"), c("Travaux", "🔨"))),
        Group("Transport", "🚗", Color(0xFF56CCF2), listOf(
            c("Transport", "🚗"), c("Carburant", "⛽"), c("Recharge électrique", "🔋"), c("Péages", "🛣️"),
            c("Stationnement", "🅿️"), c("Train", "🚆"), c("Transports en commun", "🚌"), c("Entretien auto", "🔧"))),
        Group("Abonnements", "📱", Color(0xFF9B51E0), listOf(
            c("Abonnements", "🔁"), c("Streaming", "🎬"), c("Téléphone", "📱"), c("Logiciels", "💻"))),
        Group("Santé", "💊", Color(0xFFEB5757), listOf(
            c("Santé", "🩺"), c("Pharmacie", "💊"), c("Médecin", "👩‍⚕️"), c("Mutuelle", "🏥"), c("Optique", "👓"))),
        Group("Sport & bien-être", "🏋️", Color(0xFF27AE9F), listOf(
            c("Sport", "🏋️"), c("Beauté", "💇"), c("Bien-être", "🧘"))),
        Group("Loisirs", "🎡", Color(0xFFF2C94C), listOf(
            c("Loisirs", "🎡"), c("Sorties", "🎉"), c("Culture", "🎭"), c("Concerts", "🎤"), c("Jeux vidéo", "🎮"), c("Livres", "📚"))),
        Group("Shopping", "🛍️", Color(0xFFE56BB0), listOf(
            c("Shopping", "🛍️"), c("Vêtements", "👕"), c("High-tech", "🎧"))),
        Group("Cadeaux & dons", "🎁", Color(0xFFFF7A7A), listOf(
            c("Cadeaux", "🎁"), c("Dons", "❤️"))),
        Group("Voyages", "🌴", Color(0xFF21C5B5), listOf(
            c("Vacances", "🌴"), c("Billets d’avion", "✈️"), c("Hébergement", "🏨"), c("Activités voyage", "🤿"))),
        Group("Famille & animaux", "🐾", Color(0xFFB08968), listOf(
            c("Animaux", "🐾"), c("Enfants", "🧸"))),
        Group("Administratif", "📄", Color(0xFF8395A7), listOf(
            c("Impôts", "📄"), c("Frais bancaires", "🏦"), c("Assurances", "🛡️"), c("Crédit", "💳"), c("Formation", "🎓"))),
        Group("Divers", "✨", Color(0xFFA0A7B4), listOf(
            c("Espèces", "💵"), c("Autres", "📦"))),
    )

    val incomes: List<Group> = listOf(
        Group("Revenus", "💶", Color(0xFF2BB673), listOf(
            c("Salaire", "💶"), c("Prime", "⭐"), c("Aides", "🤝"), c("Vente", "🏷️"), c("Intérêts", "📈"),
            c("Cadeau reçu", "🎁"), c("Loyers reçus", "🔑"), c("Autres revenus", "➕")), income = true),
    )

    val unknownColor = Color(0xFFE9A23B)

    private val byName: Map<String, Pair<Group, Category>> = buildMap {
        for (g in expenses + incomes) for (c in g.items) put(Book.norm(c.name), g to c)
        put(Book.norm("Revenus"), incomes[0] to Category("Revenus", "💶"))
    }

    private var custom: Map<String, String> = emptyMap()

    /** Groupe choisi pour chaque catégorie créée par l’utilisateur. */
    fun load(context: Context) {
        val raw = context.getSharedPreferences("categories", 0).getString("groups", "{}") ?: "{}"
        val json = runCatching { JSONObject(raw) }.getOrDefault(JSONObject())
        custom = json.keys().asSequence().associateWith { json.getString(it) }
    }

    fun assignGroup(context: Context, name: String, group: String) {
        custom = custom + (Book.norm(name) to group)
        val json = JSONObject()
        custom.forEach { (k, v) -> json.put(k, v) }
        context.getSharedPreferences("categories", 0).edit().putString("groups", json.toString()).apply()
    }

    fun strip(name: String) = name.removePrefix("Remboursement ").trim()

    fun groupOf(name: String): Group {
        val n = Book.norm(strip(name))
        byName[n]?.let { return it.first }
        custom[n]?.let { g -> (expenses + incomes).firstOrNull { it.name == g }?.let { return it } }
        if (name == Classifier.UNKNOWN || name.isEmpty()) return unknown
        return expenses.last()
    }

    fun emoji(name: String): String {
        if (name.contains("|")) return "✂️"
        if (name == Classifier.UNKNOWN || name.isEmpty()) return "🏷️"
        return byName[Book.norm(strip(name))]?.second?.emoji ?: groupOf(name).emoji
    }

    fun color(name: String): Color =
        if (name == Classifier.UNKNOWN || name.isEmpty()) unknownColor else groupOf(name).color

    val unknown = Group(Classifier.UNKNOWN, "🏷️", unknownColor, emptyList())

    /** Toutes les catégories proposées, avec celles déjà utilisées dans le carnet. */
    fun options(book: Book, income: Boolean): List<Pair<Group, List<String>>> {
        val used = Classifier.options(book, income)
        val known = (if (income) incomes else expenses)
        val result = known.map { g -> g to g.items.map { it.name }.toMutableList() }.toMutableList()
        for (name in used) {
            if (byName.containsKey(Book.norm(name))) continue
            val g = groupOf(name)
            val slot = result.firstOrNull { it.first.name == g.name }
            if (slot != null) { if (name !in slot.second) slot.second.add(name) }
            else result.add(g to mutableListOf(name))
        }
        return result
    }
}
