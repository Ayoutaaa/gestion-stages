import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

import { Icone } from '../partage/icone';

/** Ce que voit un étudiant sur toutes ses pages tant que son stage n'est pas enregistré. */
@Component({
  selector: 'app-sans-stage',
  imports: [Icone, RouterLink],
  styles: ':host { display: contents }',
  template: `
    <header class="titre">
      <h1>Mon stage</h1>
      <p class="sous-titre">Votre espace est prêt.</p>
      <div class="bandeau">
        <svg icone="stage"></svg>
        <p>Votre stage commence bientôt</p>
      </div>
    </header>
    <main id="page" class="etroit">
      <section class="bloc">
        <p>
          Aucun stage n'est encore enregistré à votre nom. L'administration pédagogique l'ajoutera,
          puis vous retrouverez ici vos étapes, vos réunions et les retours de votre encadrant.
        </p>
        <p>En attendant, vous pouvez déjà chercher un encadrant.</p>
        <a class="bouton" routerLink="/etudiant/encadrement">Demander un encadrant</a>
      </section>
    </main>
  `,
})
export class SansStage {}
