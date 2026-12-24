import { DatePipe } from '@angular/common';
import { Component, computed, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';

import { ignorerErreur } from '../coeur/erreurs';
import { Session } from '../coeur/session';
import { Icone } from '../partage/icone';
import { ZoneMessages } from '../partage/messages';
import { TableauStages } from '../partage/tableau-stages';
import { Agenda } from './agenda';
import { EnseignantApi } from './enseignant-api';

@Component({
  selector: 'app-accueil-enseignant',
  imports: [Agenda, DatePipe, Icone, RouterLink, TableauStages, ZoneMessages],
  templateUrl: './accueil.html',
})
export class Accueil {
  protected readonly moi = inject(Session).utilisateur;
  protected readonly espace = toSignal(inject(EnseignantApi).accueil().pipe(ignorerErreur()));

  protected readonly retards = computed(
    () => this.espace()?.stages.filter((stage) => stage.enRetard).length ?? 0,
  );
  protected readonly aValider = computed(() => {
    const nombre = this.espace()?.stages.reduce((somme, stage) => somme + stage.aValider, 0) ?? 0;
    if (nombre === 0) {
      return 'Aucune étape à valider';
    }
    return nombre === 1
      ? '1 étape attend votre validation'
      : `${nombre} étapes attendent votre validation`;
  });
}
