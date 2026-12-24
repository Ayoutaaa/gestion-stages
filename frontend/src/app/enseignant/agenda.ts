import { DatePipe } from '@angular/common';
import { booleanAttribute, Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';

import { RendezVous } from '../coeur/modeles';
import { Calendrier } from '../partage/calendrier';

/** Les réunions de l'enseignant avec tous ses étudiants. */
@Component({
  selector: 'ul[agenda]',
  imports: [Calendrier, DatePipe, RouterLink],
  host: { class: 'agenda' },
  template: `
    @for (rdv of agenda(); track rdv.reunion.id) {
      <li>
        <app-calendrier [date]="rdv.reunion.dateHeure" />
        <div>
          <a
            class="fort"
            [routerLink]="['/enseignant/stages', rdv.stageId, 'reunions', rdv.reunion.id]"
            >{{ rdv.etudiant }}</a
          >
          <p>{{ rdv.reunion.ordreDuJour }}</p>
          <p class="discret">
            {{ rdv.reunion.dateHeure | date: 'HH:mm'
            }}{{ rdv.reunion.lieu ? ', ' + rdv.reunion.lieu : '' }}
          </p>
          @if (avecCompteRendu()) {
            @if (rdv.reunion.compteRendu) {
              <p class="texte">{{ rdv.reunion.compteRendu }}</p>
            } @else {
              <p class="vide">Compte rendu à écrire</p>
            }
          }
        </div>
      </li>
    }
  `,
})
export class Agenda {
  readonly agenda = input.required<RendezVous[]>();
  readonly avecCompteRendu = input(false, { transform: booleanAttribute });
}
