# CAP Privé • production AIS

Projet cap-finances-prive-72f6, indépendant du relais Sandbox. Ne pas utiliser relay/retour.html ni relay/api/bank.mjs ici. Déployer le contenu de ce dossier avec vercel.json. Le contrôle de construction interroge uniquement /application et /aspsps. Il échoue si la configuration n’est pas celle de la production active en lecture seule. Seuls les statuts techniques sont consignés. Ne jamais journaliser corps, liens de retour, jetons ou en-têtes.

- https://cap-finances-prive-72f6.vercel.app/retour
- https://cap-finances-prive-72f6.vercel.app/confidentialite
- https://cap-finances-prive-72f6.vercel.app/conditions

Secrets Vercel Production exclusivement. EB_ID, EB_PEM, CAP_ORIGIN (origine HTTPS sans barre finale), CAP_TOKEN (64 caractères alphanumériques aléatoires). Pour toute rotation, redéployer puis vérifier la révocation des anciennes sessions et les anciennes URL de déploiement. La clé de signature Android est indépendante de la clé Enable Banking.

Tester localement avec node relay/production/test.mjs. Le relais transmet les données indispensables au client, sans stockage applicatif. Les journaux d’infrastructure et la rétention des métadonnées dépendent du fournisseur. Le retour utilise un intent ciblé sur fr.cap.finance.privee et une vérification d’état sur le téléphone. Les pages sont produites par generate.py.
