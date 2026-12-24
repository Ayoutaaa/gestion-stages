import { Component, computed, inject, input } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';

import { ignorerErreur } from '../coeur/erreurs';
import { compter, LIBELLES_STAGE, STATUTS_STAGE } from '../coeur/libelles';
import { Icone } from '../partage/icone';
import { ZoneMessages } from '../partage/messages';
import { TableauStages } from '../partage/tableau-stages';
import { AdminApi } from './admin-api';

@Component({
  selector: 'app-stages',
  imports: [Icone, RouterLink, TableauStages, ZoneMessages],
  template: `
    <header class="titre">
      <h1>Stages</h1>
      <p class="sous-titre">Ouvrez un stage pour voir ses étapes et ses livrables.</p>
      <div class="bandeau">
        <svg icone="stage"></svg>
        <p>{{ total() }}</p>
        <a class="bouton" routerLink="/admin/stages/nouveau">Ajouter un stage</a>
      </div>
    </header>
    <app-messages />

    <main id="page">
      <nav class="filtres" aria-label="Filtrer par statut">
        <a routerLink="/admin/stages" [attr.aria-current]="statut() ? null : true">Tous</a>
        @for (choix of statuts; track choix) {
          <a
            routerLink="/admin/stages"
            [queryParams]="{ statut: choix }"
            [attr.aria-current]="statut() === choix ? true : null"
            >{{ libelles[choix] }}</a
          >
        }
      </nav>
      @if (affiches(); as stages) {
        @if (stages.length === 0) {
          <p class="vide">Aucun stage ici. Changez de filtre ou ajoutez un stage.</p>
        } @else {
          <div tableauStages [stages]="stages" adresse="/admin/stages" avecEncadrant></div>
        }
      }
    </main>
  `,
})
export class Stages {
  /** Vient de l'adresse : /admin/stages?statut=EN_COURS */
  readonly statut = input<string>();

  private readonly stages = toSignal(inject(AdminApi).stages().pipe(ignorerErreur()));
  // Le filtre se fait dans le navigateur : la liste change sans nouvelle requête
  protected readonly affiches = computed(() =>
    this.stages()?.filter((stage) => !this.statut() || stage.statut === this.statut()),
  );
  protected readonly total = computed(() => compter(this.affiches()?.length ?? 0, 'stage'));
  protected readonly statuts = STATUTS_STAGE;
  protected readonly libelles = LIBELLES_STAGE;
}
