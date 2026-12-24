import { Routes } from '@angular/router';

import { EnseignantFormulaire } from './enseignant-formulaire';
import { Enseignants } from './enseignants';
import { EntrepriseFormulaire } from './entreprise-formulaire';
import { Entreprises } from './entreprises';
import { EtudiantFormulaire } from './etudiant-formulaire';
import { Etudiants } from './etudiants';
import { StageFiche } from './stage-fiche';
import { StageFormulaire } from './stage-formulaire';
import { Stages } from './stages';
import { TableauDeBordPage } from './tableau-de-bord';

const titre = (page: string) => `${page} - Gestion des stages`;

export const routesAdmin: Routes = [
  { path: '', title: titre("Vue d'ensemble"), component: TableauDeBordPage },
  { path: 'stages', title: titre('Stages'), component: Stages },
  { path: 'stages/nouveau', title: titre('Ajouter un stage'), component: StageFormulaire },
  { path: 'stages/:id', title: titre('Stage'), component: StageFiche },
  { path: 'stages/:id/modifier', title: titre('Modifier le stage'), component: StageFormulaire },
  { path: 'etudiants', title: titre('Étudiants'), component: Etudiants },
  { path: 'etudiants/nouveau', title: titre('Ajouter un étudiant'), component: EtudiantFormulaire },
  {
    path: 'etudiants/:id/modifier',
    title: titre("Modifier l'étudiant"),
    component: EtudiantFormulaire,
  },
  { path: 'enseignants', title: titre('Enseignants'), component: Enseignants },
  {
    path: 'enseignants/nouveau',
    title: titre('Ajouter un enseignant'),
    component: EnseignantFormulaire,
  },
  {
    path: 'enseignants/:id/modifier',
    title: titre("Modifier l'enseignant"),
    component: EnseignantFormulaire,
  },
  { path: 'entreprises', title: titre('Entreprises'), component: Entreprises },
  {
    path: 'entreprises/nouvelle',
    title: titre('Ajouter une entreprise'),
    component: EntrepriseFormulaire,
  },
  {
    path: 'entreprises/:id/modifier',
    title: titre("Modifier l'entreprise"),
    component: EntrepriseFormulaire,
  },
];
