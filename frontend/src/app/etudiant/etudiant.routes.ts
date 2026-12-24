import { Routes } from '@angular/router';

import { Avancement } from './avancement';
import { EncadrementPage } from './encadrement';
import { Livrables } from './livrables';
import { MonStage } from './mon-stage';
import { Retours } from './retours';

const titre = (page: string) => `${page} - Gestion des stages`;

export const routesEtudiant: Routes = [
  { path: '', title: titre('Mon stage'), component: MonStage },
  { path: 'encadrement', title: titre('Encadrement'), component: EncadrementPage },
  { path: 'avancement', title: titre('Avancement'), component: Avancement },
  { path: 'livrables', title: titre('Livrables'), component: Livrables },
  { path: 'retours', title: titre('Retours'), component: Retours },
];
