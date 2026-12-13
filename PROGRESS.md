# CAP • 0.1.0 • 13 décembre 2026

**Phase 1 partielle. Version de test exclusivement.** Reprendre depuis main. Lire README.md pour les conventions et consulter uniquement les sections utiles de SPECIFICATIONS.md.

## Réalisé

- Java natif, cinq onglets en français, thème sombre, symbole vectoriel, masquage, mode hors ligne. Carnet CAP1 chiffré et sauvegarde portable avec contrôle de relecture.
- Saisie, modification, suppression, recherche mensuelle, CSV, ODS et XLSX simples avec aperçu, lots annulables, détection de similitudes, classement par mots et règles apprises.
- Débit différé à rapprochement manuel, budget et trésorerie séparés. Prévisions mensuelles, enveloppes, écarts, objectifs, versements, seuils et simulation simple.
- Gradle et workflow Actions. Exécution distante non confirmée. Signature de production en attente des secrets du propriétaire.

## Vérifié

- 33 contrôles JVM via bash check.sh et 3 supplémentaires via python formats.py puis bash check.sh build/card.xlsx build/account.ods. Douze mois fictifs, formats simplifiés, mauvais mot de passe, contenu modifié, restauration en mémoire. Deux achats à 80,25 € et débit global de 160,50 € comptés une fois dans chaque vue.
- Compilation debug et release locale. Lint release exclu localement car lint-gradle 31.13.0 absent du cache hors ligne. Contrôle ZIP et apksigner v3 sur CAP-0.1.0-test.apk, sans permission réseau. SHA-256 4f95aa72defc3d795afb316618092922eaf445de2132709fabdb979fe6d032f5. Clé de test temporaire.
- Pas de recette Samsung. Keystore, sélecteur de fichiers, rotation, reprise après interruption, accessibilité et sauvegarde sur appareil non validés.

## Suite prioritaire

1. Tester sur Android et valider restauration interappareils, concurrence lors de recréation, authentification, intégrité, migration et signature durable. Éviter la désinstallation avec données non exportées.
2. Tester les variantes Crédit Agricole anonymisées hors Git. Ajouter correspondance de colonnes, validation de devise et de signe, identifiants, rapprochement par carte et cycle, gestion des encours partiels. Actuellement un débit global mal typé peut fausser le bilan. Pas de calcul fiable du disponible futur.
3. Compléter les tests obligatoires §24, notamment les chevauchements, ventilations, périodes et échéances. Ajouter les autres formats, partage Android, récurrences avancées, dépenses partagées et exports.
4. Terminer phases 2 à 5. Prévisions quotidiennes, statistiques, coach avancé, détail Polynésie, notifications, modes clair et sombre, ergonomie et audits. Étude des agrégateurs encore partielle.
- Recette complémentaire du 13 décembre 2026. APK signé de test installé avec succès sur émulateur Android 11 x86_64. Activité cap.finance.Main confirmée au premier plan par dumpsys après 30 secondes. Capture vide, rendu visuel et interactions non vérifiés.
