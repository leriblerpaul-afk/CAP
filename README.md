# CAP • Chaque euro a une destination

Version Android 0.5.0 **CAP Privé** sur refonte. Main conserve la 0.1. La version 0.2 reste dans un paquet Android indépendant, pour les essais uniquement. [Connexion Enable Banking](ENABLE_BANKING.md) · [Avancement et limites](PROGRESS.md) · [Besoins](SPECIFICATIONS.md).

La 0.4 utilise la production. Vérifier les chiffres dans Ma Banque, notamment la carte à débit différé, avant de prendre une décision. Ne pas restaurer une sauvegarde de démonstration dans le carnet réel.

- **Accueil** — configurer le mois, consulter le disponible estimé, les budgets et le projet. Un salaire prévu reste séparé des revenus reçus. Le calcul déduit des revenus reçus et encore prévus les dépenses nettes, les charges encore attendues et la plus élevée des deux sommes entre épargne prévue et versée. Les rapprochements de charges reposent sur le nom et le montant. Vérifier le détail en touchant le montant.
- **Dépenses** — sélectionner un mois, toucher une catégorie ou une opération, corriger ou répartir un montant. Dépense négative, crédit positif. Pour un retour sur achat, choisir Remboursement Courses. Une règle de libellé mémorisée agit sur les futures opérations.
- **Objectifs** — créer un projet, saisir le montant initial puis les versements. La simulation ne modifie pas le carnet. Les échéances sont indicatives.
- **Réglages** — gérer le mois, changer le thème, sauvegarder et restaurer. Conserver le mot de passe de sauvegarde hors du téléphone. La restauration remplace les données locales. La connexion bancaire doit être renouvelée séparément sur un autre appareil.

## Import complémentaire

CSV, ODS ou XLSX simples en euros avec Date, Libellé et Montant signé ou Débit et Crédit séparés. Limite de 500 lignes par lot. Vérifier les signes, exclusions, dates et doublons. Appui long pour changer le type à l’aperçu. Le détail carte compte au budget à la date d’achat, le débit global uniquement en trésorerie. La reconnaissance des prélèvements globaux est heuristique. Vérifier le total et solder les encours manuellement si la banque change la référence.

## Construction

Java natif et vues Android pour réutiliser le moteur, le coffre et les imports sans dépendance d’exécution supplémentaire. JDK 21, Gradle 8.14.3, SDK 36, Build Tools 35.0.0, Android 9 minimum. Le carnet CAP1 utilise AES-GCM et Android Keystore. Sauvegardes portables avec PBKDF2-HMAC-SHA256 et AES-GCM. Le fichier atomique est limité à 8 Mo et 20 000 lignes. Réservé à un petit historique.

```sh
bash check.sh
node relay/test.mjs
node relay/production/test.mjs
# Contrôle supplémentaire avec Python et openpyxl
python formats.py
bash check.sh build/card.xlsx build/account.ods
gradle assembleDebug
gradle assembleRelease
```

Le paquet fr.cap.finance.privee exige le même certificat pour une mise à jour. La clé de la 0.3 est locale, sans sauvegarde durable confirmée. Tout changement de clé impose une réinstallation. Ne pas désinstaller une application contenant des données importantes sans avoir vérifié leur restauration. Pour la future signature durable, créer hors dépôt un PKCS12 à une clé et mot de passe commun. Conserver deux copies sécurisées et définir les secrets Actions CAP_STORE_BASE64 et CAP_STORE_PASSWORD. Après validation et fusion, lancer CAP Android manuellement sur main. Incrémenter versionCode à chaque livraison. Aucun secret ou fichier bancaire réel dans Git.

## Nouveautés de la 0.4.0

Installer la mise à jour par-dessus CAP Privé 0.3.1 sans supprimer l’application. Pour actualiser à la demande, toucher la flèche circulaire dans le bloc bancaire de l’accueil. Le défilement ne lance plus de requête.

Dans Dépenses, toucher le libellé de catégorie pour corriger rapidement. Cocher « Mémoriser pour ce commerce » pour réutiliser ce choix sur les opérations similaires de même sens. Les libellés inconnus sont classés localement quand le moteur les reconnaît. Les catégories déjà renseignées sont conservées. « À contrôler » indique un doute comptable indépendant du classement, par exemple un débit carte global ou une référence absente.

## Budget permanent en 0.4.1

Installer par-dessus la 0.4.0. Ouvrir Réglages → Budget permanent pour définir une seule fois les revenus et les charges. Quand un virement ou un prélèvement existe déjà, on peut aussi ouvrir sa ligne dans Dépenses et le rendre récurrent. Éviter de créer deux prévisions pour la même dépense. Les montants sont reconduits depuis la date choisie. Une modification de la règle affecte toute sa période.

Le salaire reconnu remplace la prévision. Par prudence, les autres crédits non rapprochés réduisent aussi les revenus restant à prévoir. Vérifier les charges dont le montant ou le libellé change. Une seule transaction couvre au plus une charge.

Actualiser la banque puis toucher la ligne des débits en attente. Elle indique les débits transmis sur la période de synchronisation du compte choisi. Le détail mensuel comprend les débits en attente retenus, y compris les ajouts manuels. Les données sans référence, les rapprochements incertains et les débits globaux restent à contrôler. Les fonds bloqués ne représentent pas forcément des dépenses par carte.

## Compte courant et carte en 0.5.0

Installer la mise à jour sans désinstaller. Dans Réglages → État bancaire → Comptes, choisir sa caisse puis autoriser les deux comptes dans le parcours bancaire officiel. De retour dans CAP, sélectionner d’abord le compte courant puis l’encours carte. Conserver cet ordre à chaque renouvellement. Le jeton CAP enregistré est réutilisé. Si la session est expirée, passer par Connecter ma banque.

L’actualisation lit les deux sources avant d’enregistrer le carnet. Le solde comptable carte est indiqué séparément si fourni. Il ne s’ajoute pas aux dépenses. Vérifier dans Ma Banque les achats effectivement transmis, le montant de l’encours et le traitement du débit mensuel. Les crédits carte, doublons possibles et débits globaux reconnus restent à contrôler. Une erreur de lecture d’une source interrompt la mise à jour des deux.
