# Connecter CAP en toute sécurité

## Essai actuel sur Android

1. Installer CAP 0.2.0 de test. La signature diffère de la version 0.1. Si elle est installée, sauvegarder et vérifier une restauration sur un autre appareil avant toute désinstallation. Ne pas mélanger de données réelles et fictives.
2. Sur le téléphone, ouvrir CAP, appuyer sur **Connecter ma banque** et saisir le code privé CAP_TOKEN enregistré dans le gestionnaire de mots de passe. Ne jamais utiliser un mot de passe bancaire, une clé PEM ou l’identifiant EB_ID à cet endroit.
3. Choisir **Mock ASPSP**. Utiliser uniquement des comptes fictifs en EUR. Si la liste est vide, ouvrir le [Control Panel](https://enablebanking.com/sign-in/) et ajouter un jeu de données dans Mock ASPSP, pour la France. [Guide officiel et démonstration](https://enablebanking.com/docs/api/sandbox/).
4. Terminer l’autorisation simulée dans Chrome sur le même téléphone. Sur la page de retour, toucher **Revenir dans CAP**, puis choisir le compte courant fictif en euros. L’autorisation en cours expire localement au bout de 15 minutes.
5. Ouvrir la roue dentée puis **État bancaire**. Vérifier la période, le solde et le nombre d’opérations. Tirer l’accueil vers le bas puis comparer les totaux après une deuxième synchronisation. Fermer et rouvrir CAP hors connexion. Vérifier la persistance du carnet.
6. Si un problème survient, noter l’étape et le texte du message. Ne pas partager le lien de retour, un identifiant, un code, une clé ou une capture contenant des données bancaires.

## État du relais

Le déploiement Vercel cap-ais-personnel reçoit les requêtes de CAP sur /api/bank. La signature RSA est calculée côté serveur. Les requêtes non authentifiées sont rejetées. Aucune base bancaire côté serveur. Le fournisseur d’hébergement traite les requêtes et peut conserver des métadonnées techniques. Vérifier ses paramètres de journalisation et de rétention avant toute utilisation réelle. Le relais ne contient aucune route de paiement. La session Android est chiffrée hors de la sauvegarde du carnet.

Le 13 décembre 2026, le contrôle exécuté sur Vercel a reçu HTTP 200 pour GET /application (SANDBOX), GET /aspsps et POST /auth avec Mock ASPSP. Le service a fourni une URL d’autorisation. Cette demande technique n’a pas créé de session. L’utilisateur lance sa propre autorisation dans CAP. La lecture des comptes, la pagination en ligne et la révocation restent à vérifier.

## Reproduire la configuration

Dans le [Control Panel](https://enablebanking.com/sign-in/), enregistrer une application Sandbox pour lecture des comptes. Saisir exactement https://cap-ais-personnel.vercel.app/retour sans barre finale. Générer la paire de clés avec la procédure officielle et conserver la clé privée dans un espace sûr. Ne jamais l’envoyer dans une conversation.

Dans les [variables du projet](https://vercel.com/leriblerpaul-5435s-projects/cap-ais-personnel/settings/environment-variables), sélectionner Production pour le déploiement Vercel. Ce choix est indépendant de l’environnement bancaire. EB_ID contient l’identifiant de l’application, EB_PEM le PEM privé complet avec ses lignes de début et fin, CAP_ORIGIN vaut https://cap-ais-personnel.vercel.app et CAP_TOKEN contient 64 caractères alphanumériques aléatoires générés par un gestionnaire de mots de passe. Marquer EB_PEM et CAP_TOKEN comme sensibles. Redéployer après tout changement. Ne déployer que les fichiers api/bank.mjs, retour.html et vercel.json du dossier relay. Le contrôle probe.mjs est facultatif, réservé à la construction Sandbox, jamais exposé comme route.

## Avant la production bancaire

Ne pas basculer cette version de test sur les comptes réels. Valider notamment la signature Android durable, le retour bancaire, la conservation de l’historique, la gestion des doublons et la séparation des données de test. Prévoir un relais de production distinct et une nouvelle clé. Vérifier les conditions et le tarif au moment de l’activation. Les règles du mode restreint limitent l’accès aux comptes personnels rattachés.

1. Créer une **nouvelle** application Production sous le compte personnel, avec la bonne URL HTTPS du relais retenu et les informations de confidentialité et de contact requises. Confirmer soi-même les conditions. Ne jamais demander de service de paiement.
2. Utiliser **Activate by linking accounts**, choisir la caisse régionale exacte du Crédit Agricole, puis confirmer dans Ma Banque. Cette étape rattache les comptes au profil restreint.
3. Effectuer ensuite une deuxième autorisation en partant de CAP. Saisir les informations bancaires uniquement dans le parcours officiel de la banque. Ne jamais accepter une demande de paiement.
4. Comparer les transactions du mois aux achats et encours visibles dans Ma Banque, contrôler la date la plus ancienne, les dates d’achat et de débit, les prélèvements globaux et les remboursements. Vérifier si une carte apparaît comme compte distinct. CAP ne synchronise actuellement qu’un compte à la fois. Une demande sur 90 jours ne garantit ni 90 jours disponibles ni le détail de la carte. Si nécessaire, compléter avec l’export spécifique de la carte après vérification des doublons.
5. Utiliser **Déconnecter la banque** pour révoquer la session. En cas d’échec, vérifier l’autorisation auprès de la banque avant toute suppression locale.

Références — [Démarrage](https://enablebanking.com/docs/api/quick-start/) · [Comptes rattachés](https://enablebanking.com/docs/api/linked-accounts/) · [API](https://enablebanking.com/docs/api/reference/) · [France](https://enablebanking.com/docs/markets/fr/) · [Conditions](https://enablebanking.com/terms/).
