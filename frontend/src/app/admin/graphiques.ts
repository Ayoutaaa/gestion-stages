import { TableauDeBord } from '../coeur/modeles';

// Les dimensions du dessin de la courbe (viewBox 640 x 200)
const GAUCHE = 48;
const LARGEUR = 558;
const BAS = 162;
const HAUTEUR = 116;

/** Transforme le nombre d'étapes par mois en points sur le dessin SVG. */
export function dessinerCourbe(mois: TableauDeBord['etapesParMois']) {
  const plusGrand = Math.max(0, ...mois.map((m) => m.nombre));
  // Quatre intervalles sur l'échelle, avec des nombres entiers
  const pas = Math.max(1, Math.ceil(plusGrand / 4));
  const hauteur = (valeur: number) => BAS - (valeur * HAUTEUR) / (pas * 4);

  const points = mois.map((m, rang) => ({
    ...m,
    x: GAUCHE + (rang * LARGEUR) / Math.max(1, mois.length - 1),
    y: hauteur(m.nombre),
  }));
  const trace = points.map((point) => `${point.x},${point.y}`).join(' ');
  return {
    points,
    trace,
    // La même ligne, refermée sur l'axe pour colorer la surface
    aire: `${GAUCHE},${BAS} ${trace} ${GAUCHE + LARGEUR},${BAS}`,
    reperes: [0, 1, 2, 3, 4].map((i) => ({ valeur: i * pas, y: hauteur(i * pas) })),
  };
}

/** Ajoute à chaque statut le nombre de stages déjà dessinés : son arc commence à cet endroit de l'anneau. */
export function dessinerAnneau(parStatut: TableauDeBord['parStatut']) {
  let avant = 0;
  return parStatut.map((part) => {
    const arc = { ...part, avant };
    avant += part.nombre;
    return arc;
  });
}
