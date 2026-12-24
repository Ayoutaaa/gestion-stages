// Les mêmes champs que les DTO Java (package tn.iit.stages.dto). Les dates arrivent en texte ISO.

export type Role = 'ADMIN' | 'ENSEIGNANT' | 'ETUDIANT';

export type StatutStage =
  | 'INITIAL'
  | 'AFFECTE'
  | 'DEMARRE'
  | 'EN_COURS'
  | 'PRET_SOUTENANCE'
  | 'SOUTENANCE_PLANIFIEE'
  | 'SOUTENU'
  | 'ANNULE';

export type StatutEtape = 'A_FAIRE' | 'EN_COURS' | 'TERMINEE' | 'VALIDEE';
export type StatutDemande = 'EN_ATTENTE' | 'ACCEPTEE' | 'REFUSEE' | 'ANNULEE';
export type TypeObservation = 'OBSERVATION' | 'RECOMMANDATION';

export interface Utilisateur {
  email: string;
  nomComplet: string;
  role: Role;
}

export interface Personne {
  id: number;
  nomComplet: string;
  email: string;
}

export interface Entreprise {
  id: number;
  nom: string;
  secteur: string | null;
  adresse: string | null;
  email: string | null;
  telephone: string | null;
}

export interface Enseignant extends Personne {
  nom: string;
  prenom: string;
  telephone: string | null;
  specialite: string | null;
}

/** La liste de l'administrateur ajoute l'accès et les étudiants suivis. */
export interface EnseignantAdmin extends Enseignant {
  avecCompte: boolean;
  etudiantsSuivis: string[];
}

export interface Etudiant extends Personne {
  matricule: string;
  nom: string;
  prenom: string;
  telephone: string | null;
  filiere: string | null;
  encadrantId: number | null;
  encadrant: string | null;
  avecCompte: boolean;
}

/** Un étudiant que le formulaire de stage peut proposer. */
export interface EtudiantSansStage {
  id: number;
  nomComplet: string;
  matricule: string;
}

/** Un stage dans une liste. */
export interface Stage {
  id: number;
  sujet: string;
  etudiant: string;
  entreprise: string;
  encadrant: string | null;
  statut: StatutStage;
  avancement: number;
  enRetard: boolean;
  aValider: number;
}

export interface Etape {
  id: number;
  titre: string;
  description: string | null;
  ordre: number;
  dateLimite: string | null;
  avancement: number;
  statut: StatutEtape;
  dateValidation: string | null;
}

export interface Reunion {
  id: number;
  dateHeure: string;
  lieu: string | null;
  ordreDuJour: string | null;
  compteRendu: string | null;
}

export interface Observation {
  id: number;
  type: TypeObservation;
  contenu: string;
  dateCreation: string;
}

export interface Livrable {
  id: number;
  titre: string;
  lien: string;
  description: string | null;
  dateDepot: string;
}

/** La fiche complète d'un stage. */
export interface StageDetail {
  id: number;
  sujet: string;
  description: string | null;
  dateDebut: string;
  dateFin: string;
  dateSoutenance: string | null;
  statut: StatutStage;
  prochainStatut: StatutStage | null;
  avancementOuvert: boolean;
  etudiant: Personne;
  matricule: string;
  encadrant: Personne | null;
  entreprise: Entreprise;
  avancement: number;
  joursRestants: number;
  etapes: Etape[];
  reunions: Reunion[];
  observations: Observation[];
  livrables: Livrable[];
}

export interface RendezVous {
  stageId: number;
  etudiant: string;
  reunion: Reunion;
}

export interface TableauDeBord {
  total: number;
  entreprises: number;
  enCours: number;
  enRetard: number;
  avancementMoyen: number;
  etudiants: number;
  sansEncadrant: number;
  prochaineReunion: RendezVous | null;
  parStatut: { statut: StatutStage; nombre: number }[];
  etapesParMois: { mois: string; nombre: number; actuel: boolean }[];
  stages: Stage[];
}

export interface EspaceEnseignant {
  stages: Stage[];
  sansStage: Personne[];
  demandesEnAttente: number;
  prochainesReunions: RendezVous[];
}

export interface DemandeRecue {
  id: number;
  etudiant: Personne;
  matricule: string;
  filiere: string | null;
  sujet: string | null;
  entreprise: string | null;
  message: string | null;
  statut: StatutDemande;
  motif: string | null;
  dateDemande: string;
}

export interface DemandeEnvoyee {
  id: number;
  enseignant: string;
  message: string | null;
  statut: StatutDemande;
  motif: string | null;
  dateDemande: string;
}

export interface Encadrement {
  encadrant: Enseignant | null;
  demandes: DemandeEnvoyee[];
  enseignants: { id: number; nomComplet: string; specialite: string | null }[];
}
