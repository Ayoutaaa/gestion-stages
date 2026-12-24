import { DatePipe } from '@angular/common';
import { booleanAttribute, Component, input } from '@angular/core';

import { StageDetail } from '../coeur/modeles';

/** Le bloc « Le stage » : description, entreprise, dates, et la personne qui intéresse le lecteur. */
@Component({
  selector: 'section[infosStage]',
  imports: [DatePipe],
  host: { class: 'bloc', 'aria-labelledby': 'titre-infos' },
  template: `
    <h2 id="titre-infos">Le stage</h2>
    @if (stage().description) {
      <p class="texte">{{ stage().description }}</p>
    }
    <dl class="fiche">
      <div>
        <dt>Entreprise</dt>
        <dd>
          <span>{{ stage().entreprise.nom }}</span>
          @if (stage().entreprise.adresse) {
            <span class="discret">{{ stage().entreprise.adresse }}</span>
          }
        </dd>
      </div>
      <div>
        <dt>Dates</dt>
        <dd>
          Du {{ stage().dateDebut | date: 'd MMMM yyyy' }} au
          {{ stage().dateFin | date: 'd MMMM yyyy' }}
        </dd>
      </div>
      <div>
        @if (pourEnseignant()) {
          <dt>Étudiant</dt>
          <dd>
            <span>{{ stage().etudiant.nomComplet }}, {{ stage().matricule }}</span>
            <a class="discret" [href]="'mailto:' + stage().etudiant.email">{{
              stage().etudiant.email
            }}</a>
          </dd>
        } @else {
          <dt>Encadrant</dt>
          <dd>
            @if (stage().encadrant; as encadrant) {
              <span>{{ encadrant.nomComplet }}</span>
              <a class="discret" [href]="'mailto:' + encadrant.email">{{ encadrant.email }}</a>
            } @else {
              <span>Pas encore affecté</span>
            }
          </dd>
        }
      </div>
    </dl>
    <ng-content />
  `,
})
export class InfosStage {
  readonly stage = input.required<StageDetail>();
  readonly pourEnseignant = input(false, { transform: booleanAttribute });
}
