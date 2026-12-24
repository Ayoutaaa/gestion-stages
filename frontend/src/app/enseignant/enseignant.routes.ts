import { Routes } from '@angular/router';

import { Accueil } from './accueil';
import { Demandes } from './demandes';
import { ReunionFormulaire } from './reunion-formulaire';
import { Reunions } from './reunions';
import { StageSuivi } from './stage-suivi';

const titre = (page: string) => `${page} - Gestion des stages`;

export const routesEnseignant: Routes = [
  { path: '', title: titre('Mes étudiants'), component: Accueil },
  { path: 'demandes', title: titre('Demandes'), component: Demandes },
  { path: 'reunions', title: titre('Réunions'), component: Reunions },
  { path: 'stages/:id', title: titre('Stage'), component: StageSuivi },
  { path: 'stages/:id/reunions/:reunionId', title: titre('Réunion'), component: ReunionFormulaire },
];
