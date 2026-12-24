import { booleanAttribute, Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';

import { LIBELLES_STAGE } from '../coeur/libelles';
import { Stage } from '../coeur/modeles';

/** Les stages, un par ligne. « adresse » est la page qui ouvre un stage. */
@Component({
  selector: 'div[tableauStages]',
  imports: [RouterLink],
  host: { class: 'cadre' },
  template: `
    <table class="liste">
      <caption class="invisible">
        Suivi des stages
      </caption>
      <thead>
        <tr>
          <th>Étudiant</th>
          <th>Entreprise</th>
          @if (avecEncadrant()) {
            <th>Encadrant</th>
          }
          <th>Avancement</th>
          <th>Statut</th>
          <th><span class="invisible">Actions</span></th>
        </tr>
      </thead>
      <tbody>
        @for (stage of stages(); track stage.id) {
          <tr>
            <td data-titre="Étudiant">
              <strong>{{ stage.etudiant }}</strong> <span class="discret">{{ stage.sujet }}</span>
            </td>
            <td data-titre="Entreprise">{{ stage.entreprise }}</td>
            @if (avecEncadrant()) {
              <td data-titre="Encadrant">{{ stage.encadrant ?? 'Pas encore affecté' }}</td>
            }
            <td data-titre="Avancement">
              <span class="jauge" [style.--fait]="stage.avancement + '%'"
                ><span class="piste" aria-hidden="true"></span
                ><span>{{ stage.avancement }} %</span></span
              >
            </td>
            <td data-titre="Statut">
              @if (stage.enRetard) {
                <strong class="retard">En retard</strong>
              } @else {
                <strong>{{ libelles[stage.statut] }}</strong>
              }
              @if (!avecEncadrant() && stage.aValider > 0) {
                <span class="discret">{{
                  stage.aValider === 1 ? '1 étape à valider' : stage.aValider + ' étapes à valider'
                }}</span>
              }
            </td>
            <td class="gestes">
              <a [routerLink]="[adresse(), stage.id]"
                >Ouvrir<span class="invisible"> le stage de {{ stage.etudiant }}</span></a
              >
            </td>
          </tr>
        }
      </tbody>
    </table>
  `,
})
export class TableauStages {
  readonly stages = input.required<Stage[]>();
  readonly adresse = input.required<string>();
  readonly avecEncadrant = input(false, { transform: booleanAttribute });
  protected readonly libelles = LIBELLES_STAGE;
}
