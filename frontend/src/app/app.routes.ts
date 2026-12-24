import { Routes } from '@angular/router';

import { gardeConnecte, gardeVisiteur, versMonEspace } from './coeur/gardes';
import { Gabarit } from './partage/gabarit';
import { Introuvable } from './partage/introuvable';

export const routes: Routes = [
  {
    path: 'connexion',
    title: 'Connexion - Gestion des stages',
    canActivate: [gardeVisiteur],
    loadComponent: () => import('./connexion/connexion').then((m) => m.Connexion),
  },
  {
    path: '',
    component: Gabarit,
    canActivate: [gardeConnecte],
    children: [
      // Chaque rôle arrive dans son espace
      { path: '', pathMatch: 'full', canActivate: [versMonEspace], children: [] },
      { path: '**', title: 'Page introuvable - Gestion des stages', component: Introuvable },
    ],
  },
];
