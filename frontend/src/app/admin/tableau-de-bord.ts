import { DatePipe } from '@angular/common';
import { Component, computed, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';

import { ignorerErreur } from '../coeur/erreurs';
import { LIBELLES_STAGE } from '../coeur/libelles';
import { Icone } from '../partage/icone';
import { ZoneMessages } from '../partage/messages';
import { TableauStages } from '../partage/tableau-stages';
import { AdminApi } from './admin-api';
import { dessinerAnneau, dessinerCourbe } from './graphiques';

@Component({
  selector: 'app-tableau-de-bord',
  imports: [DatePipe, Icone, RouterLink, TableauStages, ZoneMessages],
  templateUrl: './tableau-de-bord.html',
})
export class TableauDeBordPage {
  protected readonly donnees = toSignal(inject(AdminApi).tableauDeBord().pipe(ignorerErreur()));
  protected readonly courbe = computed(() => dessinerCourbe(this.donnees()?.etapesParMois ?? []));
  protected readonly anneau = computed(() => dessinerAnneau(this.donnees()?.parStatut ?? []));
  protected readonly libelles = LIBELLES_STAGE;
}
