import { Component } from '@angular/core';

/** Le dessin de la page de garde : une marche par étape du stage. */
@Component({
  selector: 'svg[escalier]',
  templateUrl: './escalier.svg',
  host: {
    class: 'escalier',
    viewBox: '-146 -692 1123 1049',
    preserveAspectRatio: 'xMaxYMax',
    'aria-hidden': 'true',
  },
})
export class Escalier {}
