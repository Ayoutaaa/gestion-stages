import { Component, input } from '@angular/core';

import { LIBELLES_ETAPE } from '../coeur/libelles';
import { Etape } from '../coeur/modeles';
import { Icone } from './icone';

/** L'avancement d'un stage : le bandeau, puis un anneau par étape. */
@Component({
  selector: 'figure[progression]',
  imports: [Icone],
  host: { class: 'progression' },
  template: `
    <figcaption class="bandeau">
      <svg icone="tendance"></svg>
      <p>
        <span class="total">{{ avancement() }} %</span> du stage réalisé
      </p>
      @if (joursRestants() > 0) {
        <p class="reste">
          {{ joursRestants() === 1 ? '1 jour' : joursRestants() + ' jours' }} avant la fin
        </p>
      }
    </figcaption>
    @if (etapes().length > 0) {
      <ol class="anneaux bloc">
        @for (etape of etapes(); track etape.id) {
          <li [style.--fait]="etape.avancement + '%'">
            <span class="lien-etape"
              ><span class="anneau"
                ><span class="part">{{ etape.avancement }} %</span></span
              ></span
            >
            <span class="nom">{{ etape.titre }}</span>
            <span class="etat">{{ libelles[etape.statut] }}</span>
          </li>
        }
      </ol>
    }
  `,
})
export class Progression {
  readonly avancement = input.required<number>();
  readonly joursRestants = input.required<number>();
  readonly etapes = input.required<Etape[]>();
  protected readonly libelles = LIBELLES_ETAPE;
}
