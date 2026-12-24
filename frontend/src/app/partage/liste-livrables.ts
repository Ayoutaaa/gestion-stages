import { DatePipe } from '@angular/common';
import { Component, input } from '@angular/core';

import { Livrable } from '../coeur/modeles';

@Component({
  selector: 'ul[livrables]',
  imports: [DatePipe],
  host: { class: 'fil' },
  template: `
    @for (livrable of livrables(); track livrable.id) {
      <li>
        <a class="fort" [href]="livrable.lien" target="_blank" rel="noopener noreferrer">{{
          livrable.titre
        }}</a>
        @if (livrable.description) {
          <p>{{ livrable.description }}</p>
        }
        <p class="discret">Déposé le {{ livrable.dateDepot | date: 'd MMMM yyyy' }}</p>
      </li>
    }
  `,
})
export class ListeLivrables {
  readonly livrables = input.required<Livrable[]>();
}
