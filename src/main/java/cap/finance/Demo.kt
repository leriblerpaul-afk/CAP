package cap.finance

import java.time.LocalDate
import java.time.YearMonth

/**
 * Carnet fictif pour les captures et essais sur émulateur (builds debug uniquement).
 * Aucune donnée réelle. Rien n’est écrit tant que l’utilisateur ne modifie rien.
 */
object Demo {
    fun book(): Book {
        val b = Book()
        val now = YearMonth.now()
        fun row(kind: Int, date: LocalDate, name: String, euros: Double, cat: String) =
            Book.Row(kind, date, name, Math.round(euros * 100), cat).also { b.rows.add(it) }
        for (i in 5 downTo 0) {
            val m = now.minusMonths(i.toLong())
            val last = if (i == 0) LocalDate.now().dayOfMonth else m.lengthOfMonth()
            fun day(d: Int) = m.atDay(d.coerceAtMost(last).coerceAtLeast(1))
            if (i > 0 || last >= 1) row(0, day(1), "VIR SALAIRE ENTREPRISE", 2450.0, "Salaire")
            row(0, day(2), "PRLV LOYER AGENCE", -720.0, "Loyer")
            row(0, day(4), "PRLV EDF", -64.0, "Énergie")
            row(0, day(5), "PRLV FREE MOBILE", -15.99, "Téléphone")
            row(2, day(3), "CB SUPER U", -58.4 - i * 3, "Courses")
            row(2, day(6), "CB GRAND FRAIS", -31.2, "Courses")
            row(2, day(7), "CB MC DONALDS", -12.9, "Fast-food")
            row(2, day(9), "CB E.LECLERC", -74.15 + i * 2, "Courses")
            row(2, day(10), "CB INTERMARCHE DAC", -55.0, "Carburant")
            row(2, day(11), "CB NETFLIX", -13.49, "Streaming")
            row(2, day(12), "CB BASIC FIT", -29.99, "Sport")
            row(2, day(13), "CB BOULANGERIE DU PORT", -6.8, "Boulangerie")
            row(2, day(14), "CB RESTAURANT LE LAGON", -38.0 - i * 4, "Restaurants")
            row(2, day(16), "CB PHARMACIE CENTRALE", -18.5, "Pharmacie")
            row(2, day(17), "CB DECATHLON", -44.99, "Sport")
            row(2, day(18), "CB CINEMA PATHE", -11.5, "Culture")
            row(2, day(19), "CB ZARA", -39.95, "Vêtements")
            row(0, day(20), "VIR INST WERO CAMILLE", 25.0, "Remboursement Restaurants")
            row(2, day(21), "CB AMAZON MKTP", -27.0, Classifier.UNKNOWN)
        }
        row(1, LocalDate.now(), "CB CARREFOUR CITY", -21.3, "Courses")
        listOf(5 to ("Salaire" to 2450.0), 6 to ("Loyer" to 720.0), 6 to ("Énergie" to 64.0), 6 to ("Assurances" to 420.0))
            .forEach { (k, p) -> b.rows.add(Template.line(k, p.first, Math.round(p.second * 100)).also { if (p.first == "Assurances") it.key = "annual" }) }
        listOf("Courses" to 375.0, "Restaurants" to 60.0, "Loisirs" to 100.0, "Fast-food" to 30.0)
            .forEach { (c, v) -> b.rows.add(Template.line(7, c, Math.round(v * 100))) }
        b.rows.add(Template.line(12, "Épargne", 50000))
        row(8, LocalDate.of(2027, 9, 1), "Polynésie 2027", 6000.0, "")
        row(14, LocalDate.now().minusMonths(4), "Déjà épargné", 1500.0, "Polynésie 2027")
        row(11, LocalDate.now().minusMonths(1), "Versement", 400.0, "Polynésie 2027")
        row(15, LocalDate.of(2027, 3, 15), "Billets d’avion", 1800.0, "Polynésie 2027")
        row(10, LocalDate.now(), "Compte courant", 1843.27, "")
        return b
    }
}
