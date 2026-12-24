import { DatePipe } from '@angular/common';
import { Component, computed, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';

import { ignorerErreur } from '../coeur/erreurs';
import { Icone } from '../partage/icone';
import { InfosStage } from '../partage/infos-stage';
import { ZoneMessages } from '../partage/messages';
import { Parcours } from '../partage/parcours';
import { Progression } from '../partage/progression';
import { EtudiantApi } from './etudiant-api';
import { SansStage } from './sans-stage';

@Component({
  selector: 'app-mon-stage',
  imports: [
    DatePipe,
    Icone,
    InfosStage,
    Parcours,
    Progression,
    RouterLink,
    SansStage,
    ZoneMessages,
  ],
  templateUrl: './mon-stage.html',
})
export class MonStage {
  private readonly maintenant = new Date();

  // undefined pendant le chargement, null quand l'étudiant n'a pas encore de stage
  protected readonly stage = toSignal(inject(EtudiantApi).monStage().pipe(ignorerErreur()));

  protected readonly prochaineEtape = computed(() =>
    this.stage()?.etapes.find((etape) => etape.avancement < 100),
  );
  protected readonly prochaineReunion = computed(
    () =>
      this.stage()
        ?.reunions.filter((reunion) => new Date(reunion.dateHeure) > this.maintenant)
        .sort((a, b) => a.dateHeure.localeCompare(b.dateHeure))[0],
  );
}
