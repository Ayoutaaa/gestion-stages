import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

import { ZoneMessages } from './messages';

@Component({
  selector: 'app-introuvable',
  imports: [RouterLink, ZoneMessages],
  template: `
    <header class="titre"><h1>Page introuvable</h1></header>
    <app-messages />
    <main id="page" class="etroit">
      <section class="bloc">
        <p>Cette page n'existe pas.</p>
        <a class="bouton" routerLink="/">Revenir à l'accueil</a>
      </section>
    </main>
  `,
})
export class Introuvable {}
