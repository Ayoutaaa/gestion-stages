import { DatePipe } from '@angular/common';
import {
  booleanAttribute,
  Component,
  computed,
  input,
  linkedSignal,
  output,
  signal,
} from '@angular/core';
import { RouterLink } from '@angular/router';

import { ACTIONS_STAGE } from '../coeur/libelles';
import { StageDetail, StatutStage } from '../coeur/modeles';
import { Parcours } from './parcours';

/**
 * L'état du stage et les boutons de l'état suivant, pour l'administrateur et l'enseignant.
 * Ce composant n'appelle pas l'API : il prévient la page, qui sait quelle adresse utiliser.
 */
@Component({
  selector: 'section[cycle]',
  imports: [DatePipe, Parcours, RouterLink],
  host: { class: 'bloc', 'aria-labelledby': 'titre-cycle' },
  templateUrl: './cycle.html',
})
export class Cycle {
  readonly stage = input.required<StageDetail>();
  readonly admin = input(false, { transform: booleanAttribute });

  readonly changer = output<StatutStage>();
  readonly planifier = output<string>();
  readonly annuler = output<void>();
  readonly rejeter = output<string>();

  protected readonly statut = computed(() => this.stage().statut);
  // « yyyy-MM-ddTHH:mm » : le format attendu par le champ de date
  protected readonly date = linkedSignal(() => this.stage().dateSoutenance?.slice(0, 16) ?? '');
  protected readonly motif = signal('');

  /** Le bouton « état suivant ». Trouver un encadrant et choisir une date passent par un autre chemin. */
  protected readonly suivant = computed(() => {
    const prochain = this.stage().prochainStatut;
    const libelle = prochain && ACTIONS_STAGE[prochain];
    return prochain && libelle ? { statut: prochain, libelle } : null;
  });
}
