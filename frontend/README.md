# Interface Angular (CSR)

Elle utilise l'API REST de Spring Boot (`/api/...`) et le même style que les pages Thymeleaf (`/css/stages.css`).

| Commande | Rôle |
|---|---|
| `npm install` | Installer les bibliothèques, une seule fois (Node.js 24 ou plus) |
| `npm start` | Développer : http://localhost:4200/app/, avec Spring Boot démarré à côté |
| `npm test` | Lancer les tests |
| `npm run build` | Construire l'interface dans `src/main/resources/static/app` : Spring Boot l'affiche ensuite sur `/app/` |

## Organisation de `src/app`

| Dossier | Contenu |
|---|---|
| `coeur` | Session, appels HTTP communs, gardes de navigation, modèles |
| `partage` | Morceaux de page réutilisés |
| `admin`, `enseignant`, `etudiant` | Une partie par rôle, chargée seulement quand on l'ouvre |
