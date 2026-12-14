# CAP Duo • 1.0.0 • 14 décembre 2026

- Interface réécrite en Kotlin + Jetpack Compose (Material 3). Main.java, Art.java et Palette.java remplacés. Moteur Java inchangé : carnet chiffré, banque, classement, imports, sauvegarde. Même identifiant fr.cap.finance.duo, versionCode 10, format du carnet identique.
- Trois onglets Accueil, Opérations, Budget. Accueil : solde daté, recettes et dépenses du mois, reste des enveloppes et budget par jour, carte et débits en attente, objectif. Opérations : sélecteur de mois, anneau par groupe de catégories avec détail, évolution sur 6 mois, filtres, recherche, liste par jour, feuille d'action par opération. Budget : épargne possible, mois type, épargne visée, objectifs avec paliers et simulateur.
- Catégories sur deux niveaux : 14 groupes de dépenses (une cinquantaine de sous-catégories) et un groupe de recettes. Les noms stockés restent ceux de 0.7.0. Création de catégorie avec choix du groupe.
- Charte CAP (bleu nuit, lagon, turquoise, sable), thème auto/clair/sombre, compteurs, jauges, anneaux et transitions animés, retour haptique, respect de la suppression des animations.
- Relais : retour bancaire avec un bouton par application (CAP Duo par défaut), corrige l'échec du contrôle de state quand le retour ouvrait CAP Privé.
- Vérifié : compilation GitHub Actions, contrôles JVM (check.sh), tests Node des relais, captures sur émulateur Android 14 avec le carnet fictif (debug, extra demo). À vérifier : mise à jour par-dessus 0.7.0 sur le Samsung avec le vrai carnet, connexion bancaire réelle après redéploiement du relais.

# CAP Duo • 0.7.0 • 14 décembre 2026

- Bilan complet avec légende interactive, recettes et crédits exclus motivés. Recherche, création, choix récents et catégories enrichies. Budget type indépendant.
- 129 contrôles et relais production validés. Sauvegarde fictive chiffrée 0.6.0 restaurée à l’identique. APK release signé et vérifié.
- Clé Android précédente introuvable. Installation parallèle fr.cap.finance.duo, conserver CAP Privé, restaurer le carnet puis reconnecter la banque. Conserver les fichiers de récupération de signature séparément.
- À vérifier sur Samsung après reconnexion des deux comptes, crédits reçus et encours réels. Aucun accès aux données personnelles pendant les tests.

- Installation de la version signée réussie sur émulateur Android 11. Accueil vérifié avec données fictives en debug. Instabilité du système de l’émulateur, validation visuelle des sous-menus et du Bilan à compléter.

# CAP Privé • 0.6.0 • 14 décembre 2026

- Accueil centré sur le solde daté et les opérations connues. Simulation après carte sans écriture. Bilan avec deux barres interactives et anneau, détail des débits par source et des exclusions, signalement des chevauchements possibles, classement par boutons et nature distincte. Budget type sans calendrier, charges mensualisées, épargne possible, enveloppes, curseur loisirs. Projets accessibles depuis Accueil.
- Widget Android sur les seules enveloppes, données du carnet chiffré, masquage via l’œil. Capture sur hôte de test Android 11 avec données fictives, 242 € restants sur 535 € comme sur l’accueil. Trois écrans, détail du calcul et grille de classement vérifiés en debug. Installation et démarrage release 0.5.0 vers 0.6.0 sur émulateur sans banque, certificat identique.
- 114 contrôles JVM réussis et relais simulé à deux comptes OK. Compilation hors ligne sans lint. Aucun test sur banque réelle, écart individuel à rapprocher dans Bilan. Les libellés, identifiants, dates et cycles peuvent différer. Le détecteur ne garantit pas l’absence de doublons. À vérifier sur Samsung et sécuriser durablement la sauvegarde de la clé de signature.
- SHA-256 CAP-0.6.0.apk e18ea71f95e3a05c426f6ff4929ca753b388afcebe4c94c863dc75fc72579e7d

# CAP Privé • 0.5.0 • 14 décembre 2026

- Double sélection, réautorisation depuis État bancaire, deux lectures paginées avant enregistrement du carnet, soldes séparés, contrôles des doublons et de l’historique mono-compte. Relais déployé inchangé.
- 88 contrôles JVM réussis et relais simulé à deux comptes OK. APK release compilé hors ligne sans lint et certificat identique à 0.4.1. Pas de test Android ni de session bancaire réelle sur cette version.
- À confirmer sur Samsung après autorisation des deux comptes, stabilité des identifiants, disponibilité du solde comptable et des achats individuels, libellé du prélèvement mensuel et doublons. Contrôler les lignes ambiguës avant utilisation des totaux. Sauvegarde durable de la clé de signature à confirmer.
- SHA-256 CAP-0.5.0.apk 225dd2ccf590f66ef44ec1b3abcd8ccdb6758ed109b654b5b969b0e77f39f691

# CAP Privé • 0.4.1 • 14 décembre 2026

- Budget permanent, conversion d’une opération existante en prévision, rapprochement des salaires et charges, crédit en attente exclu des revenus. Débits HOLD et PDNG signalés, annulations référencées, date d’achat conservée lors du débit et contrôle des disparitions.
- 73 contrôles JVM réussis avec données synthétiques et relais simulé OK. APK release compilé hors ligne sans lint et certificat identique à 0.4.0. Pas de test Android de cette version ni de connexion réelle.
- À vérifier sur Samsung après actualisation, présence des encours, traitement des références absentes et des variations de montant. Seul le compte choisi est synchronisé. Vérifier les rapprochements incertains et la sauvegarde durable de la clé de signature.
- SHA-256 CAP-0.4.1.apk ff0d2a7b9947d4328e4f5e46e17e0370d03b972e78a7979e069a1a181e2c259c

# CAP Privé • 0.4.0 • 14 décembre 2026

- Défilement sans déclencheur bancaire, position par onglet, mois et filtre, classement rapide par toucher. Refonte des trois écrans, palette indigo et abricot, icônes vectorielles, transitions, boutons et regroupements par date.
- Classement local des opérations reçues, importées et non classées du carnet. Complément par nom de contrepartie quand fourni. Apprentissage volontaire par libellé normalisé et sens du flux. Contrôle comptable séparé pour éviter de valider des doublons ou débits globaux.
- 63 contrôles JVM réussis et relais simulé OK. Android 11, données fictives en debug, trois vues contrôlées, captures de liste identiques à six secondes d’intervalle et après retour depuis Objectifs. APK release signé, certificat identique et installation 0.3.1 vers 0.4.0 réussie sans désinstallation sur émulateur sans compte. Lint release hors ligne indisponible.
- À vérifier sur Samsung connecté, comportement en navigation, volume de libellés inconnus, références manquantes et carte différée. Pas de mesure sur compte réel. Sauvegarde durable de clé de signature à confirmer.
- SHA-256 CAP-0.4.0.apk 423ca01407a3425426c55f1529b2f2e7c2b882632e222118618d281263e599ca

# CAP Privé • 0.3.1 • 13 décembre 2026

## Correctif du 13 décembre 2026
- Fermeture probable après connexion sur Android 14+ en 0.3.0. Ajout de ACCESS_NETWORK_STATE, contrôle avant planification et isolation des refus JobScheduler. Aucun changement de format ou de clé du carnet.
- 50 contrôles JVM réussis avec les fichiers synthétiques, dont cinq sur la planification. Manifeste compilé et certificat identique vérifiés. Mise à jour 0.3.0 vers 0.3.1 sans désinstallation puis deux lancements après arrêt forcé réussis sur Android 11 sans compte bancaire. Aucun test direct sur le Samsung connecté. Lint release hors ligne toujours indisponible.
- SHA-256 CAP-0.3.1.apk 5bfa0a36934eddbfbace23bb866a19d246b17c2a78987664e40bbd483eac64a7

Branche refonte. Paquet fr.cap.finance.privee indépendant de la Sandbox fr.cap.finance.personnelle. Ne jamais restaurer les données fictives dans CAP Privé.

## Réalisé
- Relais Vercel cap-finances-prive-72f6 déployé. Contrôle serveur des métadonnées de production et du catalogue Crédit Agricole, signature RSA, lecture seule. Pas de demande d’autorisation ou de donnée de compte effectuée par le développeur.
- Retour Android dédié, contrôle d’état, carnet et jeton chiffrés, une caisse puis un compte EUR. Alertes en cas de réponse vide, dates et type de solde, débits globaux suspects à confirmer. Synchronisation manuelle, à l’ouverture après six heures et tâche quotidienne selon Android.
- Trois onglets, thèmes, budgets, ventilation, règles, remboursements, objectifs et simulation repris de la 0.2.

## Vérifié
- Précontrôle réel Enable Banking réussi sur /application et /aspsps. Pages HTTPS 200 et API sans authentification 401. Tests Node des deux relais avec réponses bancaires simulées. 45 contrôles JVM dont imports ODS et XLSX fictifs, ventilation, doublons, charges, disponible et restauration mémoire.
- Compilation locale release, lint release exclu localement car absent du cache hors ligne. APK v3 installé sur émulateur Android 11. SHA-256 65e25b4af3e8e844167c60bfe2ae4d0d241ca12532b260d28329cb565f6ba750. Aucune exécution Actions confirmée. Clé de signature Android locale hors Git, pérennité non garantie.

## Suite
1. Autorisation personnelle sur téléphone et vérification des réponses. Relever uniquement les compteurs, la présence du solde et des encours. Tester expiration, révocation, nouvelle synchronisation et reprise hors ligne.
2. Contrôler carte et rapprochements. Absence de référence, montant modifié, changement de référence, mélange imports et API ou débit global mal reconnu nécessitent contrôle. Un compte à la fois, aucun rapprochement certain par cycle. Ne pas s’appuyer sur la projection sans comparaison avec Ma Banque.
3. Vérifier la rétention des journaux hébergeur, le retour bancaire, la biométrie, la restauration interappareils et la conservation durable de signature avant mise à jour. Pas de recette Samsung. Compléter recommandations, historique hors vacances et échéances.
