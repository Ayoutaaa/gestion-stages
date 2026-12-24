// Pendant le développement, Angular tourne sur le port 4200 et Spring Boot sur un autre port.
// Le serveur d'Angular transmet ces adresses à Spring Boot : le navigateur croit parler à un seul site.
// Si Spring Boot n'est pas sur le port 8080 : set API_URL=http://localhost:57169
const cible = process.env.API_URL ?? 'http://localhost:8080';

export default ['/api', '/css', '/fonts', '/favicon.svg'].reduce(
  (regles, chemin) => ({ ...regles, [chemin]: { target: cible, secure: false } }),
  {},
);
