import { DatePipe } from '@angular/common';
import { Component, input } from '@angular/core';

import { LIBELLES_OBSERVATION } from '../coeur/libelles';
import { Observation } from '../coeur/modeles';

@Component({
  selector: 'ul[observations]',
  imports: [DatePipe],
  host: { class: 'fil' },
  template: `
    @for (observation of observations(); track observation.id) {
      <li class="retour" [class.recommandation]="observation.type === 'RECOMMANDATION'">
        <p class="genre">
          <span>{{ libelles[observation.type] }}</span>
          <time class="discret">{{ observation.dateCreation | date: 'd MMMM yyyy' }}</time>
        </p>
        <p class="texte">{{ observation.contenu }}</p>
      </li>
    }
  `,
})
export class ListeObservations {
  readonly observations = input.required<Observation[]>();
  protected readonly libelles = LIBELLES_OBSERVATION;
}
