# CAP • 0.2.0 • 13 décembre 2026

Branche refonte. Version de test, données fictives uniquement. Main reste en 0.1. Reprendre par ENABLE_BANKING.md.

## Réalisé
- Relais Vercel HTTPS en ligne, accès par jeton privé, signature RSA serveur, flux AIS, sélection d’un compte EUR, synchronisation paginée, révocation, stockage local chiffré. Actualisation manuelle, à l’ouverture après six heures et tâche quotidienne selon Android.
- Trois onglets, thèmes, icône adaptative, diagramme, jauges, lagon et bateau animés. Prévisions, ventilation, règles, remboursements, objectifs et simulation. Conservation du coffre et des imports.

## Vérifié
- 45 contrôles JVM dont imports ODS et XLSX fictifs, ventilation, doublons, charges, disponible, sauvegarde et restauration mémoire. Tests Node du relais avec API simulée.
- Vercel a obtenu HTTP 200 sur /application en SANDBOX, /aspsps et /auth Mock ASPSP. Le déploiement de contrôle a ensuite échoué faute de dossier public. Redéploiement standard réussi, READY. Retour public 200, API sans jeton 401. Aucun secret journalisé par le code de test.
- Compilation locale debug et release, lint release exclu localement car absent du cache hors ligne. APK de test signé v3 installé et lancé sur émulateur Android 11. Vérification visuelle des trois écrans avec et sans données fictives sur variante de recette. APK livré vide, accueil vérifié. SHA-256 39905edafe0c52a79785a04975b619bd26d6c6536cde2e1334405f06decb10a9.

## Suite impérative
1. Finaliser sur téléphone l’autorisation simulée. Tester retour du navigateur, session, soldes, pagination, réimport, expiration, révocation et reprise hors ligne. Aucun essai sur compte réel effectué.
2. Fiabiliser cartes et rapprochements. Un compte à la fois. Absence de référence, montants modifiés, changement de référence, coexistence entre imports et API ou débit global mal reconnu nécessitent contrôle. Pas de rapprochement certain par cycle. Les prévisions peuvent être incomplètes.
3. Valider persistance, concurrence avec tâche quotidienne, migration, restauration interappareils, protection biométrique, signature durable, sécurité du relais et confidentialité des journaux hébergeur avant production. Aucun test Samsung ni exécution Actions confirmés.
4. Compléter recommandations, historique hors vacances, images personnalisées, faisabilité et calcul par échéance. Contrôler le thème sombre et l’accessibilité.
