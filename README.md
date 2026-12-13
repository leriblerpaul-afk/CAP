# CAP • Chaque euro a une destination

Version Android 0.2.0 de test, branche refonte. Main conserve la 0.1. Utiliser uniquement des données fictives. [Connexion Enable Banking](ENABLE_BANKING.md) · [Avancement et limites](PROGRESS.md) · [Besoins](SPECIFICATIONS.md).

- **Accueil** — configurer le mois, consulter le disponible estimé, les budgets et le projet. Un salaire prévu reste séparé des revenus reçus. Le calcul déduit des revenus reçus les dépenses nettes, les charges encore attendues et la plus élevée des deux sommes entre épargne prévue et versée. Les rapprochements de charges reposent sur le nom et le montant. Vérifier le détail en touchant le montant.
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
# Contrôle supplémentaire avec Python et openpyxl
python formats.py
bash check.sh build/card.xlsx build/account.ods
gradle assembleDebug
gradle assembleRelease
```

Le paquet fr.cap.finance.personnelle exige le même certificat pour une mise à jour. La signature de test 0.2 est temporaire et incompatible avec la 0.1. Ne pas désinstaller une application contenant des données importantes sans avoir vérifié leur restauration. Pour la future signature durable, créer hors dépôt un PKCS12 à une clé et mot de passe commun. Conserver deux copies sécurisées et définir les secrets Actions CAP_STORE_BASE64 et CAP_STORE_PASSWORD. Après validation et fusion, lancer CAP Android manuellement sur main. Incrémenter versionCode à chaque livraison. Aucun secret ou fichier bancaire réel dans Git.
