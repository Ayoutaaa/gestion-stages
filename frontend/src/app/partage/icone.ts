import { Component, computed, input } from '@angular/core';

const DESSINS = {
  accueil: 'M4 11 12 4l8 7M6 10v10h4v-6h4v6h4V10',
  tendance: 'M3 17l6-6 4 4 8-9M15 6h6v6',
  horloge: 'M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18zM12 7v5l3 2',
  suivi: 'M9 4h6v3H9zM9 5H5v16h14V5h-4M9 12h6M9 16h4',
  alerte: 'M12 4 2.5 20h19zM12 10v4M12 17v.5',
  stage: 'M4 8h16v11H4zM9 8V5h6v3M4 13h16',
  etudiant: 'M12 4 2 9l10 5 10-5zM6 11.5V17c3 2.5 9 2.5 12 0v-5.5',
  enseignant:
    'M9 11a3.5 3.5 0 1 0 0-7 3.5 3.5 0 0 0 0 7zM3 20c.6-4 3-5 6-5s5.4 1 6 5M16 4.5a3.5 3.5 0 0 1 0 6M18 15c2 .6 3 2 3.3 5',
  entreprise: 'M5 20V5h9v15M14 10h5v10M3 20h18M8 9h3M8 13h3',
  reunion: 'M4 6h16v14H4zM4 10h16M8 3v5M16 3v5',
  avancement: 'M5 20v-6M12 20V9M19 20V4',
  livrable: 'M6 3h8l4 4v14H6zM14 3v4h4M9 13h6M9 17h6',
  demande: 'M3 6h18v13H3zM3 7l9 7 9-7',
  retour: 'M4 5h16v11h-9l-5 4v-4H4z',
};

export type NomIcone = keyof typeof DESSINS;

/** Une icône dessinée au trait : <svg icone="stage"></svg> */
@Component({
  selector: 'svg[icone]',
  template: '<svg:path [attr.d]="dessin()" />',
  host: { class: 'icone', viewBox: '0 0 24 24', 'aria-hidden': 'true' },
})
export class Icone {
  readonly icone = input.required<NomIcone>();
  protected readonly dessin = computed(() => DESSINS[this.icone()]);
}
