# CAP • Chaque euro a une destination

Version 0.1.0 de test pour Android 9 et plus récent. Utiliser uniquement des données fictives. La recette sur téléphone, les migrations et le rapprochement bancaire complet restent à faire. Voir [PROGRESS.md](PROGRESS.md) avant toute reprise et [SPECIFICATIONS.md](SPECIFICATIONS.md) pour le périmètre cible.

## Installation et mise à jour

Ouvrir l’APK sur Android, autoriser ponctuellement l’installation depuis la source choisie puis retirer cette autorisation. Vérifier la provenance du fichier. Ne pas désinstaller une version contenant des données sans une sauvegarde externe vérifiée. Le paquet fr.cap.finance.personnelle exige le même certificat pour une mise à jour en place. L’APK 0.1 fourni séparément utilise une signature temporaire. Une future version signée durablement nécessitera une réinstallation.

## Découvrir le carnet

1. Dans Budget, créer les prévisions de salaire et de charges, en positif. Elles se répètent chaque mois à partir du mois de départ. Elles ne sont jamais ajoutées aux transactions constatées. Modifier une ligne en touchant sa carte modifie tout son historique prévisionnel.
2. Dans Opérations, saisir un achat en négatif ou un revenu en positif. Choisir le type Compte. Une catégorie vide déclenche le classement. Pour un retour sur achat, inscrire par exemple Remboursement Courses et un montant positif. Le remboursement réduit les dépenses du mois où il apparaît.
3. Importer un seul compte en euros. Utiliser un fichier par type de flux, avec dates AAAA-MM-JJ ou JJ/MM/AAAA, Libellé et Montant signé ou Débit et Crédit séparés. Exemple dans le bloc suivant. Découper au-delà de 500 lignes par lot. Contrôler les signes, les lignes ignorées et la période. Refuser un lot douteux. Les détections reposent sur des heuristiques.
4. Appui long sur une ligne de prévisualisation pour changer son type. Une ressemblance date, libellé normalisé et montant décoche la ligne, y compris au sein du lot. Recocher un achat distinct. En cas de doublon après changement du libellé, décocher manuellement. Toucher une ligne importée après validation permet de corriger sa catégorie ou de retirer tout le lot.
5. Pour le débit différé, saisir les achats en Encours carte puis changer leur type en Achat carte réglé à la clôture. Garder leur date d’achat. Enregistrer le prélèvement du compte comme Débit global carte à sa date de débit. Seul le détail compte dans le budget et seul le global compte en trésorerie. Si le détail manque, le budget sous-estime les dépenses. Contrôler que les totaux se compensent. Aucun lien automatique entre les cycles.
6. Dans Budget, créer une enveloppe par catégorie et par mois. Utiliser exactement le même texte que dans les transactions. Les règles utilisent des mots entiers normalisés et s’appliquent aux futures saisies. Le solde budgétaire est le revenu saisi moins les dépenses nettes et les versements. Il ne garantit aucune disponibilité future.
7. Dans Objectifs, saisir une cible puis ajouter les versements. Éviter de saisir à nouveau le débit comme virement interne. Septembre 2027 est une date proposée modifiable. L’effort mensuel est arrondi au centime supérieur.
8. Dans Réglages, enregistrer un fichier .cap dans un emplacement privé. Conserver le mot de passe séparément. Attendre la confirmation de relecture. Créer une nouvelle sauvegarde avant toute restauration qui remplace tout le carnet. Le masquage de l’accueil laisse visibles les libellés, ne vaut pas verrouillage et se réinitialise à la réouverture.

```csv
Date;Libellé;Montant
12/11/2026;Grand Frais;-80,25
```

## Construction et architecture

JDK 21, Gradle 8.14.3, SDK 36 et Build Tools 35.0.0. Java 17 et vues natives réduisent les dépendances. Book calcule en centimes, BankProvider isole les imports, Vault utilise un fichier atomique privé AES-GCM et une clé Android Keystore. Crypto protège les exports avec PBKDF2-HMAC-SHA256, 600 000 itérations, sel aléatoire et AES-GCM. Le format CAP1 est versionné, limité à 20 000 lignes et 8 Mo. Toute modification du format doit conserver un lecteur CAP1 et des tests de migration. La réécriture du carnet entier est adaptée uniquement aux petits volumes. Pas de permission Internet. Aucune synchronisation externe.

```sh
bash check.sh
# Contrôle supplémentaire avec Python et openpyxl
python formats.py
bash check.sh build/card.xlsx build/account.ods
gradle assembleDebug
gradle assembleRelease
```

Actions produit CAP-test avec un certificat de débogage susceptible de changer. Pour la signature durable, créer hors dépôt un PKCS12 à une seule clé, mot de passe commun, conserver deux copies sécurisées. Définir les secrets Actions CAP_STORE_BASE64 (fichier encodé en base64) et CAP_STORE_PASSWORD. Lancer CAP Android manuellement sur main pour obtenir CAP-signe. Incrémenter versionCode à chaque livraison. Ne jamais déposer de clé, relevé ou sauvegarde dans Git. Les tests de signature stable et de mise à jour restent à faire.

## Accès bancaire

Le [portail Crédit Agricole](https://developer.credit-agricole.fr/) réserve l’accès DSP2 de production aux prestataires habilités. [Bridge](https://docs.bridgeapi.io/docs/operation-types) documente le débit différé et [Powens](https://www.powens.com/fr/produits/transactions/) propose une agrégation. Ces éléments ne garantissent pas la couverture des encours de la caisse concernée. Aucune offre gratuite et pérenne pour particulier confirmée, y compris chez GoCardless. Avant tout connecteur, vérifier contrat, tarifs, éligibilité, couverture, historique, fréquence, authentification, révocation, serveur et protection des secrets. Aucune collecte d’identifiants. Le coût de fonctionnement local est nul hors matériel et éventuels frais de compilation GitHub selon le forfait.
