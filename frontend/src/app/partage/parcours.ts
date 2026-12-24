import { Component, computed, input } from '@angular/core';

import { LIBELLES_STAGE, STATUTS_STAGE } from '../coeur/libelles';
import { StatutStage } from '../coeur/modeles';
import { Statut } from './statut';

/** Le chemin du stage, de « initial » à « soutenu », avec son état actuel. */
@Component({
  selector: 'div[parcours]',
  imports: [Statut],
  template: `
    @if (statut() === 'ANNULE') {
      <p><app-statut [stage]="statut()" /></p>
    } @else {
      <ol class="parcours">
        @for (etat of etats; track etat; let rang = $index) {
          <li
            [class.passe]="rang < actuel()"
            [attr.aria-current]="rang === actuel() ? 'step' : null"
          >
            {{ libelles[etat] }}
          </li>
        }
      </ol>
    }
  `,
})
export class Parcours {
  readonly statut = input.required<StatutStage>();
  protected readonly libelles = LIBELLES_STAGE;
  protected readonly etats: StatutStage[] = STATUTS_STAGE.filter((etat) => etat !== 'ANNULE');
  protected readonly actuel = computed(() => this.etats.indexOf(this.statut()));
}
