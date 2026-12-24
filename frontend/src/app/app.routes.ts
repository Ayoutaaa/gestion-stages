import { Routes } from '@angular/router';

import { gardeConnecte, gardeRole, gardeVisiteur, versMonEspace } from './coeur/gardes';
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
      {
        path: 'admin',
        canActivate: [gardeRole('ADMIN')],
        loadChildren: () => import('./admin/admin.routes').then((m) => m.routesAdmin),
      },
      {
        path: 'enseignant',
        canActivate: [gardeRole('ENSEIGNANT')],
        loadChildren: () =>
          import('./enseignant/enseignant.routes').then((m) => m.routesEnseignant),
      },
      {
        path: 'etudiant',
        canActivate: [gardeRole('ETUDIANT')],
        loadChildren: () => import('./etudiant/etudiant.routes').then((m) => m.routesEtudiant),
      },
      { path: '**', title: 'Page introuvable - Gestion des stages', component: Introuvable },
    ],
  },
];
