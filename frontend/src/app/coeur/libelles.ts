import { StatutDemande, StatutEtape, StatutStage, TypeObservation } from './modeles';

// Les textes affichés pour chaque valeur reçue de l'API (messages.properties pour les pages SSR)

export const LIBELLES_STAGE: Record<StatutStage, string> = {
  INITIAL: 'Initial',
  AFFECTE: 'Affecté',
  DEMARRE: 'Démarré',
  EN_COURS: 'En cours',
  PRET_SOUTENANCE: 'Prêt à la soutenance',
  SOUTENANCE_PLANIFIEE: 'Soutenance planifiée',
  SOUTENU: 'Soutenu',
  ANNULE: 'Annulé',
};

export const STATUTS_STAGE = Object.keys(LIBELLES_STAGE) as StatutStage[];

/** Le bouton qui fait passer un stage à cet état. */
export const ACTIONS_STAGE: Partial<Record<StatutStage, string>> = {
  DEMARRE: 'Démarrer le stage',
  EN_COURS: 'Passer en cours',
  PRET_SOUTENANCE: 'Déclarer prêt à la soutenance',
  SOUTENU: 'Marquer comme soutenu',
};

export const LIBELLES_ETAPE: Record<StatutEtape, string> = {
  A_FAIRE: 'À faire',
  EN_COURS: 'En cours',
  TERMINEE: 'À valider',
  VALIDEE: 'Validée',
};

export const LIBELLES_DEMANDE: Record<StatutDemande, string> = {
  EN_ATTENTE: 'En attente',
  ACCEPTEE: 'Acceptée',
  REFUSEE: 'Refusée',
  ANNULEE: 'Annulée',
};

export const LIBELLES_OBSERVATION: Record<TypeObservation, string> = {
  OBSERVATION: 'Observation',
  RECOMMANDATION: 'Recommandation',
};

/** compter(2, 'étudiant') donne « 2 étudiants », compter(0, 'étudiant') donne « Aucun étudiant ». */
export function compter(
  nombre: number,
  singulier: string,
  pluriel = singulier + 's',
  aucun = 'Aucun',
): string {
  if (nombre === 0) {
    return `${aucun} ${singulier}`;
  }
  return `${nombre} ${nombre === 1 ? singulier : pluriel}`;
}
