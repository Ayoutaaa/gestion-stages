import { DatePipe } from '@angular/common';
import { booleanAttribute, Component, input, output } from '@angular/core';

import { Etape } from '../coeur/modeles';
import { Statut } from './statut';

/** Les étapes d'un stage. L'enseignant a en plus un bouton pour valider une étape terminée. */
@Component({
  selector: 'ol[etapes]',
  imports: [DatePipe, Statut],
  host: { class: 'etapes' },
  template: `
    @for (etape of etapes(); track etape.id) {
      <li>
        <div>
          <strong>{{ etape.titre }}</strong>
          @if (etape.description) {
            <p>{{ etape.description }}</p>
          }
          @if (etape.dateValidation) {
            <p class="discret">Validée le {{ etape.dateValidation | date: 'd MMMM' }}</p>
          } @else if (etape.dateLimite) {
            <p class="discret">À finir le {{ etape.dateLimite | date: 'd MMMM' }}</p>
          }
        </div>
        <div class="etape-etat">
          <span class="pourcent">{{ etape.avancement }} %</span>
          <app-statut [etape]="etape.statut" />
          @if (peutValider() && etape.statut === 'TERMINEE') {
            <button type="button" class="bouton petit" (click)="valider.emit(etape)">
              Valider l'étape
            </button>
          }
        </div>
      </li>
    }
  `,
})
export class ListeEtapes {
  readonly etapes = input.required<Etape[]>();
  readonly peutValider = input(false, { transform: booleanAttribute });
  readonly valider = output<Etape>();
}
