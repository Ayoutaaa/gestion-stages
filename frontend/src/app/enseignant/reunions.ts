import { Component, computed, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';

import { ignorerErreur } from '../coeur/erreurs';
import { compter } from '../coeur/libelles';
import { Icone } from '../partage/icone';
import { ZoneMessages } from '../partage/messages';
import { Agenda } from './agenda';
import { EnseignantApi } from './enseignant-api';

@Component({
  selector: 'app-reunions',
  imports: [Agenda, Icone, ZoneMessages],
  template: `
    <header class="titre">
      <h1>Réunions de suivi</h1>
      <p class="sous-titre">Vos rendez-vous avec vos étudiants.</p>
      <div class="bandeau">
        <svg icone="reunion"></svg>
        <p>{{ total() }}</p>
      </div>
    </header>
    <app-messages />

    <main id="page">
      @if (reunions()) {
        <div class="colonnes">
          <section class="bloc" aria-labelledby="titre-avenir">
            <h2 id="titre-avenir">À venir</h2>
            @if (aVenir().length === 0) {
              <p class="vide">
                Rien de prévu. Ouvrez la fiche d'un étudiant pour planifier une réunion.
              </p>
            } @else {
              <ul [agenda]="aVenir()"></ul>
            }
          </section>
          <section class="bloc" aria-labelledby="titre-passees">
            <h2 id="titre-passees">Passées</h2>
            @if (passees().length === 0) {
              <p class="vide">Aucune réunion passée.</p>
            } @else {
              <ul [agenda]="passees()" avecCompteRendu></ul>
            }
          </section>
        </div>
      }
    </main>
  `,
})
export class Reunions {
  private readonly maintenant = new Date();

  protected readonly reunions = toSignal(inject(EnseignantApi).reunions().pipe(ignorerErreur()));
  protected readonly aVenir = computed(
    () => this.reunions()?.filter((rdv) => this.estAVenir(rdv.reunion.dateHeure)) ?? [],
  );
  // Les réunions arrivent de la plus ancienne à la plus récente : les passées se lisent dans l'autre sens
  protected readonly passees = computed(
    () =>
      this.reunions()
        ?.filter((rdv) => !this.estAVenir(rdv.reunion.dateHeure))
        .reverse() ?? [],
  );
  protected readonly total = computed(
    () => compter(this.aVenir().length, 'réunion', 'réunions', 'Aucune') + ' à venir',
  );

  private estAVenir(date: string): boolean {
    return new Date(date) > this.maintenant;
  }
}
