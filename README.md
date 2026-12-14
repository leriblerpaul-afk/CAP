# CAP • Chaque euro a une destination

Version Android 0.7.0 **CAP Duo** sur refonte. Main conserve la 0.1. La version 0.2 reste dans un paquet Android indépendant, pour les essais uniquement. [Connexion Enable Banking](ENABLE_BANKING.md) · [Avancement et limites](PROGRESS.md) · [Besoins](SPECIFICATIONS.md).

Cette version utilise la production. Vérifier les chiffres dans Ma Banque, notamment la carte à débit différé, avant de prendre une décision. Ne pas restaurer une sauvegarde de démonstration dans le carnet réel.

- **Accueil** — consulter le compte, les débits en attente, les enveloppes et les mouvements récents. Le bouton Mes projets ouvre notamment la Polynésie. L’estimation après débits en attente ne s’affiche que pour un solde comptable et les débits du compte courant identifiés. Le solde de carte est séparé.
- **Bilan** — comparer recettes et dépenses du mois. Toucher une barre pour retrouver les opérations, ou une catégorie du graphique pour son détail. Les remboursements réduisent les dépenses. Les virements internes, débits globaux identifiés et opérations à contrôler sont exclus du calcul net.
- **Budget** — imaginer un mois type indépendant du calendrier. Ajouter des revenus, charges et enveloppes. Les charges trimestrielles et annuelles sont ramenées au mois en arrondissant au centime supérieur. L’épargne possible est calculée avant la cible. La marge à répartir tient compte de cette cible. Le curseur loisirs est temporaire. Toucher une ligne pour la modifier ou la retirer.
- **Réglages** — règles, soldes, banque, thème et sauvegardes. Une restauration remplace les données locales. La connexion bancaire doit être rétablie séparément.

## Widget Android

Appui long sur une zone vide de l’écran d’accueil → Widgets → CAP • Mes enveloppes → Ajouter. Le montant affiché est la somme des enveloppes moins les dépenses nettes du mois dans ces catégories uniquement. Les dépenses hors enveloppes figurent dans Bilan. Le widget utilise le carnet local et se met à jour après une synchronisation, une modification ou une demande d’Android. Les autres personnes qui voient ton écran peuvent lire ce montant. Utilise l’œil de CAP pour le masquer, ou retire le widget.

Les anciennes lignes récurrentes servent de point de départ au budget type. Pour une enveloppe ayant plusieurs versions, la plus récente sert de référence. Une modification de cette enveloppe remplace ses anciennes versions. Les transactions sont conservées.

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

## Historique des versions précédentes

### Nouveautés de la 0.4.0

Installer la mise à jour par-dessus CAP Privé 0.3.1 sans supprimer l’application. Pour actualiser à la demande, toucher la flèche circulaire dans le bloc bancaire de l’accueil. Le défilement ne lance plus de requête.

Dans Dépenses, toucher le libellé de catégorie pour corriger rapidement. Cocher « Mémoriser pour ce commerce » pour réutiliser ce choix sur les opérations similaires de même sens. Les libellés inconnus sont classés localement quand le moteur les reconnaît. Les catégories déjà renseignées sont conservées. « À contrôler » indique un doute comptable indépendant du classement, par exemple un débit carte global ou une référence absente.

### Budget permanent en 0.4.1

Installer par-dessus la 0.4.0. Ouvrir Réglages → Budget permanent pour définir une seule fois les revenus et les charges. Quand un virement ou un prélèvement existe déjà, on peut aussi ouvrir sa ligne dans Dépenses et le rendre récurrent. Éviter de créer deux prévisions pour la même dépense. Les montants sont reconduits depuis la date choisie. Une modification de la règle affecte toute sa période.

Le salaire reconnu remplace la prévision. Par prudence, les autres crédits non rapprochés réduisent aussi les revenus restant à prévoir. Vérifier les charges dont le montant ou le libellé change. Une seule transaction couvre au plus une charge.

Actualiser la banque puis toucher la ligne des débits en attente. Elle indique les débits transmis sur la période de synchronisation du compte choisi. Le détail mensuel comprend les débits en attente retenus, y compris les ajouts manuels. Les données sans référence, les rapprochements incertains et les débits globaux restent à contrôler. Les fonds bloqués ne représentent pas forcément des dépenses par carte.

## Compte courant et carte en 0.5.0

Installer la mise à jour sans désinstaller. Dans Réglages → État bancaire → Comptes, choisir sa caisse puis autoriser les deux comptes dans le parcours bancaire officiel. De retour dans CAP, sélectionner d’abord le compte courant puis l’encours carte. Conserver cet ordre à chaque renouvellement. Le jeton CAP enregistré est réutilisé. Si la session est expirée, passer par Connecter ma banque.

L’actualisation lit les deux sources avant d’enregistrer le carnet. Le solde comptable carte est indiqué séparément si fourni. Il ne s’ajoute pas aux dépenses. Vérifier dans Ma Banque les achats effectivement transmis, le montant de l’encours et le traitement du débit mensuel. Les crédits carte, doublons possibles et débits globaux reconnus restent à contrôler. Une erreur de lecture d’une source interrompt la mise à jour des deux.

## Comprendre un écart

Dans Bilan, toucher « D’où vient ce total ? ». Les dépenses nettes incluent les débits du mois par origine, y compris les débits en attente retenus, moins les remboursements identifiés. La date d’achat est utilisée si disponible. Chaque sous-total ouvre ses opérations. Les lignes exclues sont indiquées en nombre. Le cycle de carte peut couvrir deux mois et certaines opérations peuvent manquer.

Toucher le bouton de catégorie sous un commerce pour changer son classement. Toucher le nom pour traiter un transfert, un doublon possible ou un débit global. Exclure le débit global uniquement lorsque les achats correspondants sont déjà détaillés. Le contrôle automatique ne garantit pas la détection de tous les doublons.

Dans Accueil, la simulation après carte part du solde affiché. Indiquer uniquement la somme encore à prélever et non déduite du solde. Ce scénario n’enregistre aucune opération.

## CAP Duo 0.7.0

CAP Duo utilise le paquet fr.cap.finance.duo et une nouvelle signature Android. L’ancienne clé temporaire a disparu lors du nettoyage de l’espace de travail. Ne pas désinstaller CAP Privé. Dans l’ancienne application, choisir Réglages puis Sauvegarder et attendre la confirmation de relecture. Dans CAP Duo, restaurer le fichier .cap avec son mot de passe avant de reconnecter la banque. Vérifier les montants, puis autoriser le compte et la carte depuis Duo. La sauvegarde ne contient ni le jeton du relais ni la session. Si Android demande avec quelle application ouvrir le retour bancaire, sélectionner CAP Duo.

Le certificat de CAP Duo a pour empreinte SHA-256 cafee72723470b135300f382e5def6bd4d1e4235606b8ed4159f2f7230770fcc. Conserver le PKCS12 chiffré et son mot de passe séparément, hors Git. Ne pas les utiliser pour se connecter à la banque.

Dans Bilan, la barre Recettes ouvre le détail des revenus. Le bouton Crédits hors recettes liste les crédits en attente, remboursements, virements internes et lignes à contrôler. Une référence manquante peut empêcher la validation automatique. Confirmer uniquement un crédit encaissé, absent des revenus déjà comptés. Un revenu fictif du budget ne crée jamais de recette.

La légende du graphique affiche toutes les catégories, triées par montant. Les pourcentages utilisent la somme des catégories positives. Les catégories entièrement remboursées ou négatives restent visibles hors anneau. Toucher une catégorie pour voir son détail. Rechercher un nom dans le sélecteur pour le créer et l’utiliser.
