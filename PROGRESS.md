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
