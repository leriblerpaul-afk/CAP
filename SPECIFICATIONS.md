# CAP — Développement intégral d'une application Android de finances personnelles

## 1. Mission générale

Tu es un développeur senior Android, architecte logiciel, spécialiste de la sécurité des données financières, de l'analyse statistique, de l'expérience utilisateur et du design d'applications mobiles.

Je souhaite que tu développes intégralement une nouvelle application Android de gestion de finances personnelles, provisoirement nommée **CAP — Finance personnelle**.

Slogan : « Chaque euro a une destination. »

Le développement doit être réalisé via GitHub et aboutir à un véritable APK Android fonctionnel, installable et utilisable quotidiennement sur mon smartphone Samsung.

Tu disposes d'une grande liberté concernant l'architecture technique, le design, les animations et les fonctionnalités complémentaires.

Je ne souhaite cependant pas une simple application de saisie de dépenses. Je veux un véritable assistant financier personnel capable :

- De comprendre mes habitudes financières.
- D'analyser automatiquement mes relevés bancaires.
- De classifier intelligemment mes transactions.
- D'apprendre de mes corrections.
- De suivre mes revenus et mes dépenses fixes.
- D'anticiper mes dépenses futures.
- De me recommander des budgets adaptés.
- De détecter les économies réalisables.
- De calculer ma capacité d'épargne réelle.
- De m'accompagner dans mes projets financiers.
- De me permettre de savoir précisément combien je peux encore dépenser.

Mon objectif prioritaire est de maîtriser mes finances afin de financer un voyage en Polynésie française prévu en septembre ou octobre 2027.

L'application doit néanmoins être suffisamment généraliste pour rester utile pendant de nombreuses années, indépendamment de ce voyage.

---

## 2. Contraintes fondamentales

L'application est initialement destinée à mon usage personnel.

Les contraintes suivantes sont impératives :

- Application Android installable par APK.
- Interface intégralement en français.
- Devise principale en euros.
- Compatibilité avec les smartphones Samsung récents.
- Aucun abonnement nécessaire.
- Aucun serveur payant obligatoire.
- Aucune API d'intelligence artificielle payante nécessaire.
- Fonctionnement hors ligne pour toutes les fonctionnalités essentielles.
- Aucune publicité.
- Aucun compte utilisateur obligatoire.
- Conservation durable et fiable des données.
- Possibilité de sauvegarder et restaurer intégralement les données.
- Possibilité de mettre à jour l'application sans perdre son historique.
- Architecture évolutive, propre et documentée.
- Excellente fluidité.
- Design premium et soigné.

La priorité absolue est la fiabilité des calculs, de l'import bancaire et du stockage des données.

Une fonctionnalité esthétique ne doit jamais être développée au détriment de la fiabilité financière.

---

## 3. Architecture technique

Étudier et retenir la solution technique la plus fiable pour une application Android de ce type.

Privilégier, si pertinent :

- Kotlin.
- Jetpack Compose.
- Material 3 personnalisé.
- Architecture MVVM ou Clean Architecture.
- Room et une solution de chiffrement local adaptée.
- Android Keystore.
- DataStore.
- WorkManager pour les tâches compatibles avec les restrictions Android.
- Coroutines et Flow.
- Gradle.
- GitHub Actions pour la compilation automatisée.

L'utilisation de Flutter est également envisageable si elle apporte un bénéfice significatif en matière de design, de performances ou de maintenabilité.

Justifier brièvement le choix technique avant l'implémentation.

Utiliser exclusivement des bibliothèques maintenues, compatibles entre elles et dont les licences permettent cet usage.

Les montants financiers doivent être stockés en centimes entiers ou avec un type décimal exact. Ne jamais utiliser des nombres flottants approximatifs pour les calculs financiers.

Prévoir des migrations de base de données afin de préserver toutes les données lors des futures mises à jour.

---

## 4. Connexion bancaire et récupération des transactions

### 4.1 Étude de faisabilité de la synchronisation automatique

Ma banque principale est le Crédit Agricole.

Étudier sérieusement les possibilités permettant de récupérer automatiquement mes transactions :

- API officielles du Crédit Agricole.
- Open Banking.
- DSP2 et réglementation applicable.
- Prestataires d'agrégation bancaire agréés.
- Powens.
- Bridge.
- GoCardless Bank Account Data.
- Autres solutions réellement disponibles en France au moment du développement.

Vérifier notamment :

- Leur disponibilité pour un développeur particulier.
- Le coût réel.
- Les restrictions contractuelles et réglementaires.
- La nécessité éventuelle d'un serveur.
- Les modalités d'authentification.
- La fréquence d'actualisation.
- La récupération de l'historique.
- La compatibilité avec les cartes à débit différé.
- La disponibilité des encours de carte non encore débités.
- Les modalités de révocation des accès.

Ne pas supposer qu'une ancienne offre gratuite est encore disponible.

Si une solution légitime, gratuite, sécurisée et durable existe réellement, proposer son intégration.

Dans le cas contraire, ne pas bloquer le développement.

Ne jamais :

- Stocker mes identifiants bancaires dans l'application.
- Contourner les mécanismes d'authentification bancaire.
- Automatiser frauduleusement la connexion à mon espace bancaire.
- Utiliser des API privées non documentées.
- Intégrer de secrets directement dans l'APK.
- Mettre en œuvre du scraping de l'application bancaire.
- Utiliser un service d'accessibilité pour récupérer les informations de ma banque.

L'accès bancaire doit être en lecture seule. L'application ne doit jamais pouvoir initier un paiement ou un virement.

Prévoir une interface technique de type BankProvider permettant d'intégrer ultérieurement un agrégateur bancaire sans refondre l'application.

### 4.2 Import bancaire intelligent — fonctionnalité obligatoire

Qu'une synchronisation automatique soit possible ou non, développer un moteur d'import bancaire particulièrement robuste.

Formats à prendre en charge :

- CSV.
- XLSX.
- XLS.
- ODS.
- OFX.
- QIF.
- PDF bancaire textuel, lorsque son interprétation est suffisamment fiable.

Priorité absolue aux formats ODS, XLSX et CSV utilisés par le Crédit Agricole.

L'utilisateur doit pouvoir :

1. Télécharger un relevé bancaire depuis sa banque.
2. Télécharger séparément ses encours de carte si nécessaire.
3. Partager directement les fichiers avec CAP depuis Android.
4. Importer plusieurs fichiers simultanément.
5. Vérifier les nouvelles opérations détectées.
6. Valider leur classification.
7. Actualiser automatiquement son tableau de bord.

Permettre également la sélection d'un dossier d'import via le Storage Access Framework d'Android.

Avec l'autorisation explicite de l'utilisateur, l'application pourra rechercher les nouveaux fichiers présents dans ce dossier au démarrage ou lors d'une actualisation manuelle.

Une surveillance périodique facultative pourra être étudiée, dans les limites imposées par Android.

Ne pas demander un accès général à tous les fichiers du téléphone.

### 4.3 Intelligence du moteur d'import

Le moteur doit reconnaître automatiquement :

- Les en-têtes de colonnes.
- Les dates d'opération.
- Les dates de valeur.
- Les dates réelles d'achat.
- Les libellés bancaires.
- Les débits et crédits.
- Les montants signés.
- Les nombres utilisant une virgule décimale.
- Les différentes structures de fichiers.
- Les transactions présentes dans plusieurs feuilles.
- Les lignes vides.
- Les sous-totaux.
- Les soldes bancaires.
- Les virements.
- Les paiements par carte.
- Les remboursements.
- Les prélèvements.
- Les opérations en devises étrangères.
- Les encours de carte.

Prévoir un système de correspondance manuelle des colonnes lorsque le format n'est pas reconnu.

Conserver les profils d'import pour ne pas devoir les configurer à chaque utilisation.

Afficher systématiquement un bilan :

- Nombre d'opérations détectées.
- Nombre de nouvelles opérations.
- Nombre de doublons.
- Nombre d'opérations mises à jour.
- Nombre d'opérations à vérifier.
- Nombre d'erreurs.
- Période couverte.
- Montant total importé.

Un nouvel import ne doit jamais altérer silencieusement les opérations précédemment corrigées.

Prévoir l'annulation d'un import complet.

---

## 5. Gestion avancée des cartes à débit différé

Cette fonctionnalité est fondamentale.

Mes relevés bancaires peuvent comporter :

- Les dépenses enregistrées sur mon compte courant.
- Le prélèvement mensuel global de ma carte bancaire.
- Le détail individuel des paiements à débit différé.
- Un export séparé contenant les paiements en attente de débit.

L'application doit absolument éviter de comptabiliser deux fois une même dépense.

Exemple :

- Un achat alimentaire de 80 € le 12 novembre.
- Un prélèvement mensuel global de carte de 1 200 € le 30 novembre comprenant cet achat.

Les 80 € doivent être intégrés au budget alimentaire de novembre.

Le prélèvement global de 1 200 € ne doit pas être ajouté une seconde fois aux dépenses budgétaires lorsqu'il correspond aux transactions détaillées.

Développer une logique de rapprochement robuste entre :

- Transactions en attente.
- Transactions définitives.
- Prélèvements globaux de carte.
- Cycles de débit.
- Dates d'achat et dates de prélèvement.

Une transaction en attente doit être actualisée lorsqu'elle apparaît dans un relevé définitif, et non recréée inutilement.

Utiliser plusieurs critères de rapprochement :

- Identifiant bancaire lorsqu'il existe.
- Date.
- Montant.
- Libellé normalisé.
- Compte et carte concernés.
- Statut de la transaction.
- Cycle de débit.

Ne jamais fusionner automatiquement deux achats réellement distincts simplement parce qu'ils ont le même montant et la même date.

Distinguer clairement deux visions financières :

**Vision budgétaire :** les dépenses sont affectées à la date réelle d'achat.

**Vision trésorerie :** les mouvements sont affectés à leur date de débit effective.

L'application doit pouvoir afficher les encours de carte et anticiper leur impact sur mon solde bancaire.

Signaler explicitement les périodes pour lesquelles les données sont incomplètes.

---

## 6. Classification intelligente des dépenses

Développer un véritable moteur de catégorisation automatique fonctionnant localement.

### 6.1 Catégories initiales

Prévoir des catégories et sous-catégories entièrement personnalisables :

**Alimentation**

- Courses alimentaires.
- Supermarchés.
- Boulangeries.
- Boucheries.
- Producteurs locaux.
- Restaurants.
- Fast-foods.
- Livraisons de repas.
- Repas professionnels.
- Compléments alimentaires.

**Logement**

- Loyer.
- Électricité.
- Eau.
- Assurance habitation.
- Internet.
- Mobilier.
- Équipement domestique.
- Entretien.

**Transport**

- Carburant.
- Recharge électrique.
- Train.
- Abonnements de transport.
- Assurance automobile.
- Entretien automobile.
- Péages.
- Stationnement.

**Autres catégories**

- Santé.
- Sport.
- Abonnements numériques.
- Loisirs.
- Shopping.
- Vêtements.
- Cadeaux.
- Vacances.
- Impôts.
- Frais bancaires.
- Dépenses exceptionnelles.
- Épargne.
- Virements internes.
- Remboursements.
- Revenus.
- Opérations à vérifier.

### 6.2 Reconnaissance avancée des commerçants

Le moteur ne doit pas simplement rechercher des mots-clés évidents.

Les relevés bancaires comportent régulièrement des raisons sociales qui ne correspondent pas au nom commercial connu.

Prévoir un dictionnaire évolutif de commerçants et d'alias.

Exemples de règles :

- E.Leclerc → Courses alimentaires.
- Grand Frais → Courses alimentaires.
- Super U → Courses alimentaires.
- Intermarché → Courses alimentaires.
- McDonald's → Restauration.
- Intermarché DAC → Carburant probable.
- Super U Station → Carburant probable.
- MyProtein → Compléments alimentaires.
- SodaStream → Équipement domestique par défaut, à vérifier selon l'achat.

Normaliser les libellés :

- Suppression des références bancaires inutiles.
- Harmonisation des accents.
- Gestion des caractères tronqués.
- Gestion des variantes orthographiques.
- Reconnaissance approximative.
- Identification des enseignes.
- Distinction entre enseigne et station-service.

Conserver le libellé original pour permettre sa consultation.

Pour les commerçants inconnus, proposer une recherche Internet facultative à partir du seul nom commercial préalablement anonymisé, avec accord de l'utilisateur.

Ne jamais transmettre les montants, identifiants bancaires ou relevés complets à un service externe pour identifier un commerce.

### 6.3 Apprentissage progressif

Chaque fois que je corrige une catégorie, l'application doit me proposer :

- Corriger uniquement cette transaction.
- Appliquer la correction aux transactions similaires.
- Mémoriser cette règle pour les prochaines transactions.
- Appliquer rétroactivement la règle sur une période choisie.

Développer un moteur de classification combinant :

- Règles explicites.
- Dictionnaire de commerçants.
- Historique des corrections.
- Correspondances textuelles approximatives.
- Contexte des transactions.
- Montants récurrents.
- Bénéficiaires de virements.
- Historique comportemental.

Étudier l'utilisation d'un petit modèle statistique local, si cela améliore réellement les performances.

Il n'est pas nécessaire d'intégrer un grand modèle de langage payant.

Chaque transaction automatiquement classifiée doit disposer d'un niveau de confiance et d'une explication consultable.

Les opérations incertaines doivent être placées dans une boîte de réception intelligente intitulée « À vérifier ».

---

## 7. Virements aux proches et dépenses partagées

Je partage certaines dépenses avec des proches, notamment dans le cadre de mon logement.

Il faut donc pouvoir créer des règles personnalisées complexes.

Exemple de configuration :

- À partir d'une date donnée, les virements Wero vers un bénéficiaire choisi correspondent généralement à des remboursements de courses.
- Les virements correspondant au loyer doivent être classés en logement.
- Les virements relatifs à des concerts ou billets doivent être classés en loisirs.
- Les virements contenant plusieurs motifs doivent pouvoir être ventilés entre plusieurs catégories.

Les règles doivent pouvoir combiner :

- Nom du bénéficiaire.
- Sens du virement.
- Montant exact.
- Fourchette de montants.
- Motif.
- Période.
- Fréquence.
- Type de transaction.
- Mots-clés d'exclusion.

Prévoir un ordre de priorité entre les règles.

Une exception explicite doit toujours pouvoir prendre le dessus sur une règle générale.

Permettre de diviser une transaction en plusieurs postes.

Exemple : un virement de 200 € comprenant 130 € de courses et 70 € de cadeaux.

Développer également un système de dépenses partagées :

- Montant total payé.
- Quote-part personnelle.
- Part avancée pour un proche.
- Remboursement attendu.
- Remboursement reçu.
- Reste à charge réel.

Permettre d'associer un remboursement à une dépense antérieure, même lorsqu'il est intégré à un virement de loyer.

Distinguer dans les analyses :

- Les dépenses brutes.
- Les dépenses remboursées.
- Les dépenses personnelles nettes.
- Les sommes avancées temporairement.

L'objectif est de connaître ce que je dépense réellement pour moi, et non simplement tous les mouvements sortants de mon compte.

---

## 8. Revenus et dépenses fixes

Créer une interface simple permettant de renseigner manuellement tous mes revenus et charges récurrentes.

### Revenus

- Salaire net.
- Primes.
- Indemnités.
- Remboursements professionnels.
- Revenus complémentaires.
- Revenus exceptionnels.

Pour chaque revenu :

- Montant.
- Date habituelle.
- Fréquence.
- Compte destinataire.
- Niveau de certitude.
- Historique.
- Date de début et de fin.

### Dépenses fixes

- Loyer.
- Électricité.
- Eau.
- Internet.
- Téléphone.
- Assurances.
- Mutuelle.
- Transport.
- Abonnements.
- Salle de sport.
- Crédits éventuels.
- Impôts.
- Autres engagements financiers.

Gérer les dépenses mensuelles, trimestrielles, semestrielles et annuelles.

Permettre la mensualisation théorique des charges annuelles afin de connaître leur véritable poids sur mon budget.

L'application doit également détecter les dépenses récurrentes à partir des relevés bancaires.

Exemples :

- Un prélèvement identique chaque mois.
- Un abonnement annuel.
- Une augmentation de tarif.
- Une charge variable mais récurrente.
- Un prélèvement inhabituel.

Proposer la création automatique d'une charge fixe après validation de l'utilisateur.

Une charge fixe prévisionnelle et sa transaction bancaire correspondante ne doivent jamais être comptabilisées deux fois.

Prévoir une frise chronologique des prochaines échéances.

---

## 9. Tableau de bord principal

L'écran d'accueil doit être exceptionnellement soigné.

Il doit permettre de comprendre ma situation financière en quelques secondes.

Afficher notamment :

- Solde bancaire connu et date de mise à jour.
- Revenus du mois.
- Dépenses du mois.
- Charges fixes restantes.
- Encours de carte bancaire.
- Épargne réalisée.
- Capacité d'épargne estimée.
- Reste à vivre.
- Budget quotidien disponible.
- Budget hebdomadaire disponible.
- Projection de fin de mois.
- Progression des objectifs financiers.
- Recommandation principale du jour.

Distinguer visuellement :

- Les montants confirmés.
- Les montants en attente.
- Les montants estimés.
- Les prévisions.

Ne jamais présenter une estimation comme un montant bancaire certain.

Prévoir un mode confidentialité permettant de masquer tous les montants instantanément.

Ajouter des widgets Android si leur intégration est pertinente et sécurisée.

---

## 10. Gestion intelligente des budgets

L'utilisateur doit pouvoir définir des enveloppes mensuelles par catégorie.

Exemples indicatifs :

- Courses : 375 €.
- Restaurants : 60 €.
- Loisirs : 100 €.
- Transport : 150 €.
- Shopping : 80 €.

Ces valeurs sont uniquement des exemples modifiables.

Pour chaque catégorie, afficher :

- Budget prévu.
- Montant consommé.
- Montant restant.
- Pourcentage consommé.
- Moyenne historique.
- Évolution par rapport au mois précédent.
- Projection de fin de mois.
- Nombre de jours restants.
- Montant quotidien et hebdomadaire encore disponible.

Développer plusieurs modes de budgétisation :

1. Budget manuel.
2. Budget automatique basé sur les dépenses historiques.
3. Budget optimisé pour atteindre un objectif d'épargne.
4. Budget flexible avec report des sommes inutilisées.
5. Budget base zéro, où chaque euro disponible reçoit une affectation.
6. Budget prudent intégrant une marge de sécurité.

Ne pas imposer une méthode unique telle que la règle 50/30/20.

Adapter les recommandations à ma situation réelle.

Proposer une révision du budget lorsque mes habitudes évoluent significativement.

---

## 11. Analyse statistique approfondie

Je souhaite retrouver dans l'application le niveau de détail d'une véritable analyse financière personnalisée.

Développer des statistiques portant sur :

- Les dépenses mensuelles.
- Les dépenses hebdomadaires.
- Les moyennes mobiles sur 3, 6 et 12 mois.
- Les médianes.
- Les tendances.
- La variabilité des dépenses.
- Le panier moyen par enseigne.
- La fréquence des achats.
- Les dépenses par commerçant.
- Les dépenses par catégorie.
- Les dépenses par jour de la semaine.
- Les dépenses fixes et variables.
- Les dépenses essentielles et facultatives.
- Les dépenses exceptionnelles.
- La progression de l'épargne.
- Le taux d'épargne.
- Le coût annuel de chaque abonnement.

Prévoir des graphiques interactifs :

- Histogrammes.
- Courbes temporelles.
- Diagrammes en anneau.
- Graphiques empilés.
- Calendriers thermiques.
- Graphiques de flux financiers de type Sankey.
- Comparaisons avant/après.

Tous les graphiques doivent permettre d'accéder aux transactions qui composent les résultats.

### 11.1 Comparaison de périodes personnalisées

Il doit être possible de comparer n'importe quelles périodes.

Par exemple :

- Avant et après un déménagement.
- Avant et après un changement professionnel.
- Avant et après une augmentation de salaire.
- Avant et après la mise en place d'un budget.

Permettre de créer des événements financiers datés.

Exemple : « Emménagement », le 1er août 2026.

L'application doit alors calculer automatiquement les différences de dépenses avant et après cet événement.

### 11.2 Gestion des vacances et périodes atypiques

Pouvoir renseigner des périodes de vacances ou d'absence.

Exemples :

- Madère, du 19 au 24 septembre 2026.
- Espagne, du 25 octobre au 4 novembre 2026.

Permettre d'associer les transactions à ces voyages.

Ne pas exclure automatiquement une dépense ordinaire uniquement parce qu'elle survient pendant des vacances.

Distinguer les dépenses réellement liées au voyage des dépenses habituelles.

Proposer plusieurs lectures :

- Dépenses totales réellement payées.
- Dépenses hors vacances.
- Budget habituel ramené à un mois complet.
- Budget incluant les dépenses exceptionnelles.
- Budget hors dépenses exceptionnelles.

Pour les calculs normalisés, utiliser le nombre réel de jours couverts par les données, retirer les jours exclus et appliquer une durée mensuelle moyenne cohérente.

Ne pas confondre un mois incomplet avec un mois peu coûteux.

Afficher les périodes couvertes et les hypothèses utilisées.

Détecter les mois atypiques sans les supprimer silencieusement.

Permettre à l'utilisateur de décider de leur intégration aux moyennes.

---

## 12. Assistant financier intelligent — le Coach CAP

Créer un véritable espace de recommandations financières.

Ce coach doit fonctionner principalement grâce à un moteur local d'analyse, de règles, de statistiques et de simulations.

Il doit produire des recommandations personnalisées, concrètes et chiffrées.

Exemples :

- « Tes courses représentent 24 € de plus que ta moyenne habituelle. »
- « Tu disposes encore de 172 € pour tes courses jusqu'à la fin du mois. »
- « Ton prochain prélèvement de carte réduira ton solde disponible de 480 €. »
- « Réduire tes restaurants de 30 € par mois permettrait d'épargner 270 € supplémentaires d'ici septembre. »
- « Tes abonnements représentent 486 € par an. »
- « Ton objectif Polynésie reste atteignable au rythme actuel. »
- « Trois opérations restent à vérifier et pourraient modifier ton budget. »
- « Ton historique est incomplet sur les dix derniers jours. La projection doit être interprétée avec prudence. »

Le coach doit détecter :

- Les dépassements budgétaires.
- Les augmentations progressives de dépenses.
- Les abonnements oubliés ou potentiellement redondants.
- Les dépenses inhabituelles.
- Les charges à venir.
- Les catégories permettant des économies réalistes.
- Les baisses de capacité d'épargne.
- Les erreurs potentielles de classification.
- Les incohérences comptables.

Chaque recommandation doit préciser :

- Pourquoi elle est proposée.
- Les données utilisées.
- L'économie potentielle.
- Son impact sur mes objectifs.
- Son niveau d'incertitude lorsque nécessaire.

Ne jamais inventer une dépense, un revenu ou une économie.

Ne pas culpabiliser l'utilisateur.

Ne pas recommander des économies irréalistes sur les dépenses essentielles.

Le coach doit également pouvoir reconnaître les bonnes habitudes et mettre en valeur les progrès réalisés.

### 12.1 Bilan financier automatique

Générer :

- Un bilan hebdomadaire.
- Un bilan mensuel.
- Un bilan annuel.
- Un bilan à la demande.

Le bilan mensuel doit notamment répondre aux questions suivantes :

- Combien ai-je gagné ?
- Combien ai-je dépensé ?
- Combien ai-je réellement épargné ?
- Où est passé mon argent ?
- Quelles catégories ont augmenté ?
- Quelles catégories ont diminué ?
- Ai-je respecté mon budget ?
- Quelles économies puis-je réaliser le mois prochain ?
- Suis-je toujours en mesure d'atteindre mes objectifs ?

Présenter un résumé clair, accompagné de données détaillées et vérifiables.

---

## 13. Objectifs financiers et projets d'épargne

Développer un module particulièrement abouti consacré aux objectifs.

Chaque objectif doit pouvoir contenir :

- Un nom.
- Une image personnalisée.
- Un montant cible.
- Une somme déjà épargnée.
- Une date cible.
- Un niveau de priorité.
- Des dépenses intermédiaires.
- Des contributions prévues.
- Un historique des versements.
- Une réserve de sécurité.

Exemples :

- Voyage en Polynésie.
- Fonds d'urgence.
- Achat automobile.
- Projet immobilier.
- Vacances.
- Équipement informatique.

Pour chaque objectif, calculer :

- Montant restant à financer.
- Épargne mensuelle nécessaire.
- Épargne hebdomadaire nécessaire.
- Date d'atteinte estimée.
- Avance ou retard sur l'objectif.
- Impact des économies supplémentaires.
- Faisabilité au regard du budget disponible.

Éviter de compter deux fois une somme affectée à plusieurs objectifs.

Distinguer l'épargne réellement disponible des sommes simplement prévues.

Les virements entre mes propres comptes ne sont pas des dépenses de consommation.

---

## 14. Module immersif dédié à la Polynésie 2027

Mon premier grand objectif est un voyage en Polynésie française en septembre ou octobre 2027.

Je souhaite que ce projet bénéficie d'une présentation particulièrement belle et motivante.

Créer une fiche projet permettant de détailler :

- Billets d'avion.
- Bagages.
- Hébergements.
- Vols inter-îles.
- Transports locaux.
- Locations de véhicules.
- Alimentation.
- Activités.
- Excursions.
- Assurances.
- Dépenses diverses.
- Marge de sécurité.

Gérer les dépenses déjà réglées et celles restant à payer.

Permettre de distinguer :

- Le coût total du voyage.
- Ma quote-part personnelle.
- La quote-part éventuelle d'un accompagnant.
- Les dépenses déjà engagées.
- Les sommes épargnées.
- Les échéances de paiement avant le départ.
- Le budget disponible pour les dépenses sur place.

Ne pas supposer que toutes les dépenses doivent être financées uniquement à la date du départ.

Intégrer les dates auxquelles les billets, hébergements ou autres prestations doivent effectivement être payés.

### Dimension visuelle

Créer un univers graphique immersif inspiré de la Polynésie :

- Lagons turquoise.
- Îles tropicales.
- Montagnes.
- Océan.
- Navigation.
- Horizon.
- Soleil.

Utiliser une progression visuelle originale, par exemple un itinéraire maritime animé reliant plusieurs îles symboliques.

Les étapes représentent les paliers d'épargne atteints.

Prévoir des animations légères lors du franchissement des paliers de 10 %, 25 %, 50 %, 75 % et 100 %.

Créer un compte à rebours avant le voyage.

L'ensemble doit être élégant, motivant et adulte, sans ressembler à un jeu pour enfants.

---

## 15. Simulateur financier avancé

Développer un simulateur permettant de tester différents scénarios sans modifier mes données réelles.

Exemples :

- Que se passe-t-il si je réduis mon budget courses de 50 € ?
- Si je diminue mes restaurants de 30 € ?
- Si je supprime un abonnement ?
- Si mon salaire augmente ?
- Si mon assurance augmente ?
- Si j'ai une dépense imprévue de 500 € ?
- Si je souhaite épargner davantage chaque mois ?
- Si je modifie la date de départ de mon voyage ?

Afficher instantanément :

- Nouvelle capacité d'épargne.
- Nouvelle projection financière.
- Économie mensuelle.
- Économie annuelle.
- Impact sur la date d'atteinte des objectifs.
- Reste à vivre prévisionnel.

Prévoir trois scénarios :

- Prudent.
- Réaliste.
- Optimiste.

Les hypothèses doivent être visibles et modifiables.

Intégrer des réserves pour les dépenses imprévues.

Ne pas considérer comme disponible une somme nécessaire à une future charge connue.

Permettre d'enregistrer un scénario et, après confirmation, de l'appliquer à mon budget.

---

## 16. Prévision de trésorerie

Développer un calendrier financier anticipant les mouvements à venir.

Il doit intégrer :

- Prochain salaire.
- Charges fixes.
- Encours de carte.
- Prélèvements annuels.
- Dépenses exceptionnelles prévues.
- Épargne planifiée.
- Échéances des projets.

Afficher la projection quotidienne du solde sur :

- 7 jours.
- 30 jours.
- 90 jours.
- 6 mois.
- 12 mois.

Signaler les dates où le solde risque de passer sous un seuil défini.

Calculer le montant que je peux raisonnablement dépenser sans compromettre mes charges futures et mes objectifs.

Prévoir une distinction entre :

- Solde comptable.
- Solde prévisionnel.
- Argent engagé.
- Argent réservé aux objectifs.
- Argent réellement disponible.

Ce module doit devenir l'un des principaux atouts de l'application.

---

## 17. Suivi et optimisation des courses alimentaires

Les courses alimentaires constituent un poste de dépenses particulièrement important pour moi.

Je souhaite un espace d'analyse dédié.

Afficher :

- Budget mensuel moyen.
- Budget hebdomadaire moyen.
- Budget quotidien moyen.
- Panier moyen.
- Nombre de passages en magasin.
- Répartition par enseigne.
- Évolution historique.
- Virements de remboursement de courses.
- Dépenses personnelles nettes.
- Comparaison avec les objectifs budgétaires.

Permettre de distinguer les courses :

- Alimentaires.
- Produits d'hygiène.
- Entretien ménager.
- Compléments alimentaires.
- Équipement domestique.

Lorsqu'un achat en supermarché n'est pas détaillé, ne pas inventer sa composition.

Autoriser une ventilation manuelle facultative.

Détecter les changements de comportement.

Exemple : diminution des achats directs en magasin, compensée par une augmentation des remboursements de courses à un proche.

Proposer des objectifs progressifs d'économie basés sur les dépenses réelles.

Ne pas prétendre qu'une enseigne est moins chère uniquement parce que mes dépenses totales y sont plus faibles.

---

## 18. Abonnements et dépenses récurrentes

Créer une page spécifique regroupant tous mes abonnements.

Pour chaque abonnement :

- Nom.
- Logo ou icône.
- Montant.
- Fréquence.
- Prochaine échéance.
- Coût annuel.
- Date de début.
- Statut.
- Historique des tarifs.

Prévoir une classification :

- Indispensable.
- Utile.
- Facultatif.
- À réévaluer.

Permettre de renseigner les dates de renouvellement ou de résiliation.

Afficher les économies possibles en cas de suppression.

Détecter les variations de prix.

Ne jamais résilier automatiquement un abonnement.

---

## 19. Notifications et rappels

Mettre en place des notifications locales, personnalisables et désactivables.

Exemples :

- Rappel hebdomadaire d'import bancaire.
- Nouvel abonnement détecté.
- Échéance importante à venir.
- Dépassement de 80 % d'un budget.
- Dépassement de 100 % d'un budget.
- Opérations à vérifier.
- Objectif d'épargne atteint.
- Bilan mensuel disponible.
- Risque de trésorerie insuffisante.
- Absence d'actualisation des données depuis plusieurs jours.

Les notifications doivent être utiles et non envahissantes.

Ne pas afficher de montants sensibles sur l'écran verrouillé par défaut.

Respecter les restrictions Android concernant les tâches en arrière-plan et les notifications.

---

## 20. Charte graphique et identité visuelle

Je souhaite une application dont le niveau esthétique se rapproche des meilleures applications financières modernes.

Références d'inspiration :

- Revolut.
- N26.
- Monzo.
- YNAB.
- Wallet.
- Applications premium de suivi d'objectifs.

Ne pas copier directement leur identité graphique.

Créer une identité originale.

### Palette indicative

- Bleu nuit profond : #0B2336.
- Vert lagon : #219E90.
- Turquoise lumineux : #52D6BA.
- Doré sable : #E9C686.
- Blanc cassé : #F5F7FA.
- Couleurs d'alerte sobres et accessibles.

Prévoir un mode clair et un mode sombre intégralement travaillés.

### Logo

Créer un véritable logo original, moderne, minimaliste et reconnaissable.

Explorer une combinaison entre :

- Une boussole.
- Un cap maritime.
- Une progression financière.
- Une flèche ascendante.
- Une évocation subtile du voyage.

Produire :

- Un logo vectoriel.
- Une version claire.
- Une version sombre.
- Une icône Android adaptative.
- Une icône monochrome compatible avec les thèmes Android.
- Un écran de démarrage cohérent.

Ne pas utiliser une simple icône générique téléchargée.

### Animations

Accorder une importance particulière aux animations :

- Apparition progressive des statistiques.
- Animation des graphiques.
- Compteurs numériques animés.
- Transitions fluides entre écrans.
- Micro-interactions.
- Animations de progression d'épargne.
- Feedback haptique discret.
- Indicateurs de chargement élégants.
- Célébrations sobres lors des objectifs atteints.

Les animations doivent rester fluides, rapides et optimisées.

Respecter les préférences système de réduction des animations.

### Expérience utilisateur

Utiliser des cartes élégantes, des espaces généreux, une hiérarchie visuelle forte et une excellente lisibilité.

Éviter les écrans surchargés.

Les chiffres importants doivent immédiatement ressortir.

Prévoir des états vides soignés, des messages d'erreur compréhensibles et des aides contextuelles.

---

## 21. Organisation des écrans

Prévoir une navigation principale comprenant cinq onglets.

### Accueil

- Situation financière.
- Reste à vivre.
- Prévision mensuelle.
- Recommandation principale.
- Objectifs prioritaires.

### Opérations

- Historique bancaire.
- Import.
- Filtres.
- Recherche.
- Classification.
- Opérations à vérifier.
- Encours de carte.

### Budget

- Enveloppes.
- Revenus.
- Charges fixes.
- Abonnements.
- Statistiques.
- Analyses comparatives.

### Objectifs

- Projets.
- Polynésie 2027.
- Épargne.
- Progression.
- Simulateurs.

### Coach

- Recommandations.
- Alertes.
- Bilan financier.
- Économies potentielles.
- Analyse des habitudes.

Les paramètres doivent rester facilement accessibles.

Prévoir un parcours d'accueil initial permettant de configurer progressivement mon salaire, mes charges, mes comptes, mes budgets et mes objectifs.

Toutes ces informations doivent pouvoir être modifiées ultérieurement.

---

## 22. Confidentialité et sécurité

Les informations financières sont extrêmement sensibles.

Appliquer une politique de confidentialité maximale.

- Stockage local chiffré.
- Protection des clés via Android Keystore.
- Verrouillage facultatif par biométrie ou code.
- Verrouillage automatique après inactivité.
- Masquage des informations sensibles dans les applications récentes si activé.
- Possibilité de masquer les montants.
- Aucune transmission réseau sans justification et consentement approprié.
- Aucune télémétrie contenant des données financières.
- Aucun outil publicitaire.
- Aucun relevé bancaire envoyé automatiquement à une IA.
- Aucune donnée personnelle dans les journaux techniques.
- Suppression intégrale des données sur demande.

Ne jamais intégrer de véritables relevés bancaires, noms de bénéficiaires, revenus personnels, numéros de compte ou informations financières dans le dépôt GitHub.

Utiliser uniquement des données fictives et anonymisées pour les tests.

Les fichiers importés doivent pouvoir être traités sans être conservés intégralement après l'import, sauf choix explicite de l'utilisateur.

Protéger l'application contre les fichiers malformés et les imports anormalement volumineux.

En cas d'évolution vers une publication Play Store, vérifier les obligations réglementaires et les règles de Google Play relatives aux applications financières et aux données personnelles.

---

## 23. Sauvegarde, restauration et export

Développer un système irréprochable de sauvegarde et de restauration.

La sauvegarde doit contenir :

- Transactions.
- Catégories.
- Règles de classification.
- Revenus.
- Charges fixes.
- Budgets.
- Objectifs.
- Historique d'épargne.
- Scénarios.
- Paramètres.
- Corrections manuelles.
- Rapprochements bancaires.

Prévoir :

- Sauvegarde complète chiffrée et protégée par mot de passe.
- Restauration sur un autre téléphone.
- Vérification d'intégrité.
- Compatibilité entre versions.
- Gestion des erreurs.
- Export CSV.
- Export XLSX.
- Rapport financier PDF facultatif.

Tester réellement l'export et la réimportation.

Une sauvegarde vide ou corrompue ne doit jamais être annoncée comme réussie.

La restauration doit pouvoir être annulée ou sécurisée par une sauvegarde préalable.

Configurer correctement les mécanismes de sauvegarde Android afin de ne pas transférer involontairement les données sensibles vers un service cloud.

---

## 24. Tests et validation

Développer des tests automatisés couvrant les fonctionnalités critiques.

Cas de test obligatoires :

1. Import d'un relevé ODS Crédit Agricole.
2. Import d'un fichier XLSX contenant les encours de carte.
3. Import répété du même relevé.
4. Import de périodes qui se chevauchent.
5. Rapprochement d'une transaction en attente avec sa version définitive.
6. Non-duplication des prélèvements globaux de carte.
7. Reconnaissance des supermarchés.
8. Distinction entre supermarché et station-service.
9. Classification des virements Wero.
10. Identification des virements de loyer.
11. Ventilation d'un virement mixte.
12. Prise en compte des remboursements.
13. Comparaison avant et après une date.
14. Exclusion des dépenses liées aux vacances.
15. Gestion des mois incomplets.
16. Calcul exact du reste à vivre.
17. Calcul des objectifs d'épargne.
18. Projection de trésorerie.
19. Sauvegarde complète.
20. Restauration complète.
21. Mise à jour de la base de données sans perte d'historique.
22. Utilisation sans connexion Internet.

Créer un jeu de données bancaire synthétique couvrant au moins douze mois avec des cas réalistes.

Vérifier les résultats financiers avec des valeurs attendues calculées indépendamment.

Tester également :

- Navigation tactile.
- Défilement.
- Clavier.
- Petits et grands écrans.
- Mode sombre.
- Accessibilité.
- Performances.
- Fermeture et réouverture de l'application.
- Gestion des fichiers incorrects.
- Rotation et recréation de l'activité si prises en charge.

Ne pas considérer une fonctionnalité comme terminée uniquement parce que son interface est visible.

---

## 25. Développement via GitHub et livraison APK

Créer ou utiliser un dépôt GitHub dédié à CAP.

Le dépôt doit idéalement être privé.

Prévoir :

- Code source complet.
- README détaillé.
- Documentation technique.
- Guide d'installation.
- Guide utilisateur.
- Historique des versions.
- Tests.
- Workflow GitHub Actions.
- Compilation reproductible.
- Fichiers de configuration nécessaires.
- Gestion rigoureuse du fichier .gitignore.

Configurer une compilation automatique de l'APK.

Prévoir une stratégie de signature Android durable permettant d'installer les futures mises à jour par-dessus les précédentes.

Ne jamais exposer la clé de signature dans le dépôt.

Les clés et mots de passe nécessaires à la signature doivent être gérés par des mécanismes sécurisés.

Choisir un identifiant d'application stable.

Utiliser un système de versionnement explicite.

À chaque version fonctionnelle :

- Compiler l'application.
- Exécuter les tests.
- Corriger les erreurs détectées.
- Vérifier le fichier APK.
- Documenter les nouveautés.
- Fournir un moyen réel de récupérer l'APK compilé.

Ne pas prétendre avoir effectué une compilation, installé l'application ou testé un APK si ces actions n'ont pas réellement été réalisées.

Si une limitation de l'environnement empêche une étape, documenter précisément le blocage et fournir les instructions nécessaires.

---

## 26. Ordre de développement

### Phase 1 — Socle financier fiable

- Architecture.
- Base de données.
- Sécurité.
- Transactions.
- Import bancaire.
- Détection des doublons.
- Gestion du débit différé.
- Catégorisation.
- Règles personnalisées.
- Revenus et charges fixes.
- Sauvegarde et restauration.

### Phase 2 — Gestion budgétaire complète

- Tableau de bord.
- Budgets.
- Statistiques.
- Dépenses partagées.
- Comparaison de périodes.
- Gestion des vacances.
- Abonnements.
- Prévision de trésorerie.

### Phase 3 — Intelligence financière

- Coach personnalisé.
- Apprentissage des corrections.
- Recommandations.
- Détection des anomalies.
- Bilans automatiques.
- Simulateur financier.
- Optimisation des budgets.

### Phase 4 — Objectifs et expérience premium

- Projets d'épargne.
- Polynésie 2027.
- Progression immersive.
- Animations.
- Notifications.
- Logo final.
- Polissage général.

### Phase 5 — Validation et livraison

- Tests complets.
- Audit des calculs.
- Audit de sécurité.
- Correction des bugs.
- Optimisation.
- Compilation.
- Livraison APK.

Le développement doit cependant intégrer dès le départ un design cohérent et une architecture permettant toutes les phases suivantes.

---

## 27. Attentes finales

Je souhaite obtenir une application extrêmement aboutie, réellement utile et suffisamment agréable pour devenir mon outil financier quotidien.

Je veux pouvoir ouvrir CAP et savoir immédiatement :

- Où en sont mes finances.
- Combien j'ai dépensé.
- Pourquoi j'ai dépensé cette somme.
- Combien je peux encore dépenser.
- Combien je peux épargner.
- Si je suis dans les temps pour mon voyage.
- Ce que je peux améliorer concrètement.

Je te donne carte blanche pour proposer et intégrer des fonctionnalités supplémentaires si elles apportent une réelle valeur.

La qualité esthétique est très importante, mais la fiabilité des données et des calculs est non négociable.

Ne te limite pas à produire un cahier des charges, une maquette, un prototype HTML ou des extraits de code.

Prends en charge le développement réel du projet GitHub jusqu'à obtenir une application compilable et un APK utilisable.

Travaille de manière autonome autant que possible.

Ne m'interromps pas pour des décisions techniques secondaires que tu peux raisonnablement prendre toi-même.

Ne me sollicite que lorsqu'une décision essentielle, un accès GitHub, une autorisation, une clé de signature ou une information indispensable est réellement nécessaire.

À la fin, fournis un bilan transparent des fonctionnalités implémentées, des tests effectués, des limitations restantes et du coût réel de fonctionnement de l'application.

Objectif final : créer le meilleur assistant financier personnel gratuit, privé et autonome possible pour mes besoins.
## Optimisation de la consommation de crédits IA

Le développement doit être réalisé en optimisant la consommation de ressources et de crédits, sans compromettre la qualité finale de l'application.

- Enregistrer le cahier des charges complet dans SPECIFICATIONS.md.
- Maintenir un fichier PROGRESS.md synthétique indiquant les fonctionnalités réalisées, les tests effectués, les problèmes restants et les prochaines étapes.
- Développer de manière incrémentale, par modules cohérents.
- Ne pas réécrire les composants déjà fonctionnels sans nécessité technique.
- Limiter l'analyse aux fichiers pertinents pour chaque tâche.
- Éviter les recherches redondantes et les dépendances inutiles.
- Privilégier les solutions éprouvées, maintenables et gratuites.
- Limiter les comptes rendus intermédiaires aux informations réellement utiles.
- Réutiliser les composants graphiques et techniques.
- Effectuer des commits réguliers permettant de reprendre le développement avec un autre modèle IA sans perte de contexte.
- Ne jamais sacrifier la sécurité, la fiabilité des calculs financiers ou les tests critiques pour économiser des crédits.

L'objectif est de maximiser la quantité de développement fonctionnel et validé pour chaque crédit consommé.
