import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';

export interface Inscrit {
  id: number;
  nom: string;
  details: (string | null)[];
}

/** Un rappel sous un formulaire d'ajout : les huit premiers noms déjà enregistrés. */
@Component({
  selector: 'section[dejaInscrits]',
  imports: [RouterLink],
  host: { 'aria-labelledby': 'titre-inscrits' },
  template: `
    <div class="ligne-titre">
      <h2 id="titre-inscrits">{{ titre() }}</h2>
      <a [routerLink]="adresse()">{{ voirTout() }}</a>
    </div>
    <div class="cadre">
      <table class="liste">
        <thead>
          <tr>
            @for (colonne of colonnes(); track colonne) {
              <th>{{ colonne }}</th>
            }
            <th><span class="invisible">Actions</span></th>
          </tr>
        </thead>
        <tbody>
          @for (inscrit of dejaInscrits().slice(0, 8); track inscrit.id) {
            <tr>
              <td class="fort" [attr.data-titre]="colonnes()[0]">{{ inscrit.nom }}</td>
              @for (detail of inscrit.details; track $index) {
                <td [attr.data-titre]="colonnes()[$index + 1]">{{ detail }}</td>
              }
              <td class="gestes">
                <a [routerLink]="[adresse(), inscrit.id, 'modifier']"
                  >Modifier<span class="invisible"> {{ inscrit.nom }}</span></a
                >
              </td>
            </tr>
          }
        </tbody>
      </table>
    </div>
  `,
})
export class DejaInscrits {
  readonly dejaInscrits = input.required<Inscrit[]>();
  readonly titre = input.required<string>();
  readonly voirTout = input.required<string>();
  readonly adresse = input.required<string>();
  readonly colonnes = input.required<string[]>();
}
