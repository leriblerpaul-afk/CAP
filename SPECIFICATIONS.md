# CAP — Application Android de finances personnelles
Révision prioritaire du 13 décembre 2026. Cette version remplace les anciennes demandes fonctionnelles et graphiques. Conserver les composants fiables de main et travailler sur refonte.

## 1. Objectif
Application Android personnelle via GitHub avec APK. Maîtriser les dépenses et maximiser l’épargne pour la Polynésie française en 2027. Simplicité extrême, clarté, ergonomie, esthétique, animation fluide, automatisation, gratuité, sécurité, respect des données et français intégral. Garder la complexité dans le moteur.

## 2. Priorité absolue — synchronisation bancaire
Crédit Agricole, carte à débit différé. Éviter les exports Excel hebdomadaires. Intégrer d’abord Enable Banking. Vérifier la gratuité personnelle non commerciale et guider pas à pas. Références officielles sous https://enablebanking.com/ — sign-in/, docs/api/quick-start/, docs/api/linked-accounts/, docs/api/reference/, docs/markets/fr/ et terms/.

1. Vérifier les conditions, préparer l’architecture puis développer et tester en Sandbox.
2. Accompagner la création du compte et l’enregistrement de CAP dans le Control Panel. Configurer URL et certificat.
3. Créer une application Production. Activer « Activate by linking accounts » en accès restreint. Choisir la caisse régionale. Effectuer ensuite l’autorisation bancaire distincte via l’API officielle.
4. Lire soldes et transactions. Vérifier sur le compte autorisé les achats individuels, le mois en cours, les opérations en attente, l’encours non débité, les prélèvements globaux et l’historique disponible. Communiquer les lacunes et un complément simple.
5. Automatiser les mises à jour à l’ouverture, par glissement vers le bas et quotidiennement en arrière-plan selon Android. Indiquer discrètement la dernière synchronisation. Gérer consentement expiré et reconnexion. Recalculer catégories, budgets, statistiques et capacité d’épargne.
6. Séparer dates d’achat et de débit. Ne jamais doubler les achats et le débit global. Réserver Excel, ODS et CSV aux compléments et à l’historique.

Réaliser les étapes accessibles sans sollicitation superflue. L’utilisateur effectue ses authentifications. Lecture seule, aucune initiation de paiement ou virement. Authentification bancaire officielle hors CAP. Clé de signature privée exclusivement sur le serveur, jamais dans l’APK, Git ou une conversation. Relais minimal privé authentifié, HTTPS, sans conservation superflue ni journaux financiers. Étudier Vercel et Cloudflare. Viser 0 €/mois, aucune souscription payante sans accord.

## 3. Navigation
Trois onglets uniquement — Accueil, Dépenses, Objectifs. Petite icône de réglages en haut. Accès contextuel au détail sans menus interminables, imbrication ou surcharge.

## 4. Accueil
Afficher d’abord le disponible mensuel, les dépenses, l’épargne réalisée et prévue, les principaux budgets, la progression Polynésie et un conseil bref et chiffré. Sélecteur de mois, jauges animées ouvrant les opérations. Exemples fictifs modifiables en euros — Courses 203/375, Restaurants 19/60, Loisirs 45/100. Montrer le reste de courses ou l’impact d’une économie sur le voyage. Éviter les indicateurs techniques.

## 5. Revenus et dépenses fixes
Configuration initiale simple et modifiable du salaire net, autres revenus, loyer, électricité, assurances, transport, abonnements, autres charges et objectif mensuel. Pour chaque charge, montant, fréquence et date habituelle. Détecter les récurrences et proposer leur ajout. Ne pas doubler une prévision et son débit. Distinguer solde bancaire et reste à vivre intégrant charges payées et à venir, dépenses variables et épargne prévue.

## 6. Dépenses
Total mensuel, graphique de répartition, comparaison au mois précédent, historique, opérations à vérifier, statistiques et moyennes. Catégories personnalisables — courses alimentaires, restaurants et repas extérieurs, logement, transport, abonnements, santé, sport, loisirs, shopping, cadeaux, vacances et autres.

Classification locale sans IA payante. Reconnaître enseignes, motifs de virement, troncatures et raisons sociales. Super U, E.Leclerc, Intermarché et Grand Frais en courses, McDonald’s et fast-foods en restauration, Intermarché DAC en carburant probable, MyProtein en compléments. Signaler les incertitudes, mémoriser les corrections au choix, proposer une recherche facultative sur le seul nom commercial anonymisé. Aucun relevé transmis pour analyse.

Règles Wero par bénéficiaire avec exceptions pour loyer et concert. Ventilation par catégorie (exemple fictif, 200 € répartis en 130 € de courses et 70 € de cadeaux). Remboursements reçus et reste personnel net.

Détail Courses — enveloppe mensuelle, moyenne historique, budget hebdomadaire, enseignes, remboursements, évolution et économies estimées. Comparer les périodes personnalisées, exclure les vacances et signaler les mois incomplets pour préserver les moyennes.

## 7. Budgets intelligents
Enveloppes mensuelles manuelles et suggestions réalistes selon les habitudes. Par catégorie, consommation, reste, moyenne, projection si données suffisantes. Conseils courts, personnalisés et chiffrés sur les écarts, abonnements annuels, disponible quotidien et débit carte à venir. Moteur statistique local sans chatbot. Distinguer estimations et certitudes.

## 8. Objectifs
Nom, image, cible, épargne initiale et date. Calculer reste, effort mensuel, progression, atteinte estimée et faisabilité. Séparer versements et intentions. Polynésie 2027 — illustration immersive du lagon, progression animée, décompte, acquis, reste, estimation au départ, échéances billets et hébergements. Bateau ou itinéraire reliant des îles, célébrations de paliers. Curseur de simulation instantanée sans mutation du carnet, par exemple 50 € de courses en moins par mois.

## 9. Direction artistique
CAP — « Chaque euro a une destination. » Identité originale évoquant boussole, navigation et progression, icône adaptative et démarrage élégant. Niveau visuel des meilleures applications financières sans copie. Bleu nuit #0B2336, lagon #219E90, turquoise #52D6BA, sable #E9C686, blanc cassé #F5F7FA. Modes sombre et clair. Cartes aérées, grands chiffres, typographies harmonieuses, dégradés discrets, icônes cohérentes, graphiques et illustrations originales, boutons accessibles. Éviter textes longs, tableaux compliqués, petites polices, formulaires administratifs et animations gênantes. Animer compteurs, jauges, graphiques, transitions, synchronisation, objectifs et paliers. Micro-interactions et vibration discrète. Respecter la réduction des animations. Vérifier visuellement les trois écrans sur appareil ou émulateur avant généralisation. Cible Samsung récent.

## 10. Confidentialité et fiabilité
Base locale chiffrée, biométrie facultative, masquage intégral, sauvegarde chiffrée complète, restauration testée, consultation hors ligne, conservation après mise à jour. Centimes entiers ou décimaux exacts. Aucun secret, relevé ou donnée financière réelle sur GitHub. Tests et démonstrations fictifs. Vérifier synchronisation, doublons, débit différé, classification, remboursements, charges, disponible, objectifs, sauvegarde, restauration et persistance après fermeture et mise à jour.

## 11. Livraison GitHub
Dépôt dédié idéalement privé. Réutiliser l’architecture fiable. Pour une nouvelle architecture privilégier Kotlin et Compose sauf justification. Actions de test et compilation, identifiant stable, signature durable et sécurisée, mises à jour sans perte, README simple, guide Enable Banking et véritable APK compilé installable.

## 12. Priorités
Automatisation et validation CA, moteur financier, refonte des trois écrans, objectifs et recommandations, recette et livraison.

## 13. Crédits IA
Maintenir SPECIFICATIONS.md et PROGRESS.md, modules cohérents, composants réutilisés, lectures ciblées, dépendances minimales, commits réguliers, peu de comptes rendus. Préserver sécurité et tests critiques. Ne pas complexifier sans besoin.

## 14. Résultat attendu
Ouvrir CAP, actualiser les dépenses automatiquement, comprendre immédiatement le disponible, explorer éventuellement les catégories, voir la capacité d’épargne pour le voyage. Aucune administration quotidienne. Simplicité, automatisation, fiabilité et excellence visuelle.

## Révision du 14 décembre 2026
Éviter toute actualisation involontaire pendant la consultation et conserver la position au retour dans la liste. Privilégier un bouton explicite sur l’accueil pour éviter la confusion avec le glissement. Revoir les trois écrans, les couleurs, les boutons et les animations. Classer automatiquement les opérations anciennes non attribuées et les nouvelles, conserver les corrections, distinguer la catégorie du contrôle comptable et apprendre localement sur demande.

## Budget permanent et débits en attente • 14 décembre 2026
Saisir une fois le salaire, le loyer et les charges. Reconduire le plan automatiquement et intégrer les opérations synchronisées sans additionner prévision et réalisation. Distinguer budget prévisionnel, revenus reçus et solde. Montrer les encours transmis et les limites de couverture sans conclure à un encours nul en l’absence de données.

## 0.5.0 • Compte courant et carte
Permettre de choisir dans une même autorisation le compte courant et son encours carte en euros. Les synchroniser ensemble, distinguer les soldes et les sources et protéger le budget contre le double comptage du débit différé.

## 0.6.0 • Révision prioritaire du 14 décembre 2026

Cette demande remplace l’ancienne organisation. Conserver la palette et les fonctions fiables, privilégier les actions directes, les boutons contrastés, les émojis et les animations discrètes. Exactement trois onglets.

- Accueil réunit le compte actuel, les opérations à venir connues, le suivi des enveloppes et les projets.
- Bilan présente graphiquement les dépenses et recettes bancaires du mois, les catégories et l’historique.
- Budget simule un mois type permanent, indépendant du calendrier et des écritures réelles. Les revenus, les charges et les enveloppes servent à estimer l’épargne possible et la marge de loisirs.
- Le widget Android compare les dépenses du mois aux enveloppes théoriques. Il respecte le masquage des montants.

## Explication et cohérence des montants
La première valeur de l’accueil est un solde bancaire daté ou une indication d’indisponibilité. Séparer le solde de départ, les flux du mois, les encours propres au cycle carte et la simulation. Permettre de retrouver les lignes retenues et exclues derrière chaque total, identifier les doublons potentiels et proposer une affectation directe avec mémorisation facultative.

## 0.7 • Catégories et recettes
Afficher toutes les catégories du mois sous le graphique, sans limite de trois. Améliorer les sous-menus, la recherche, la création de catégories et la distinction entre revenu et remboursement. Expliquer une vue Recettes vide, rendre les crédits exclus consultables avec leur motif et conserver la séparation entre simulation et flux réels.
