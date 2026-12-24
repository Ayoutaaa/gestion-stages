import { DatePipe } from '@angular/common';
import { Component, computed, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';

import { ignorerErreur } from '../coeur/erreurs';
import { compter } from '../coeur/libelles';
import { Calendrier } from '../partage/calendrier';
import { Icone } from '../partage/icone';
import { ListeObservations } from '../partage/liste-observations';
import { ZoneMessages } from '../partage/messages';
import { EtudiantApi } from './etudiant-api';
import { SansStage } from './sans-stage';

@Component({
  selector: 'app-retours',
  imports: [Calendrier, DatePipe, Icone, ListeObservations, SansStage, ZoneMessages],
  template: `
    @if (stage(); as s) {
      <header class="titre">
        <h1>Les retours de votre encadrant</h1>
        <p class="sous-titre">
          Ses observations, ses recommandations et les comptes rendus de réunion.
        </p>
        <div class="bandeau">
          <svg icone="retour"></svg>
          <p>{{ total() }}</p>
        </div>
      </header>
    }
    <app-messages />

    @if (stage(); as s) {
      <main id="page">
        <div class="colonnes">
          <section class="bloc" aria-labelledby="titre-observations">
            <h2 id="titre-observations">Observations et recommandations</h2>
            @if (s.observations.length === 0) {
              <p class="vide">Aucun retour pour le moment.</p>
            } @else {
              <ul [observations]="s.observations"></ul>
            }
          </section>
          <section class="bloc" aria-labelledby="titre-reunions">
            <h2 id="titre-reunions">Réunions</h2>
            @if (reunions().length === 0) {
              <p class="vide">Aucune réunion.</p>
            } @else {
              <ul class="agenda">
                @for (reunion of reunions(); track reunion.id) {
                  <li>
                    <app-calendrier [date]="reunion.dateHeure" />
                    <div>
                      <strong class="fort">{{ reunion.ordreDuJour || 'Réunion de suivi' }}</strong>
                      <p class="discret">
                        {{ reunion.dateHeure | date: 'HH:mm'
                        }}{{ reunion.lieu ? ', ' + reunion.lieu : '' }}
                      </p>
                      @if (reunion.compteRendu) {
                        <p class="texte">{{ reunion.compteRendu }}</p>
                      }
                    </div>
                  </li>
                }
              </ul>
            }
          </section>
        </div>
      </main>
    } @else if (stage() === null) {
      <app-sans-stage />
    }
  `,
})
export class Retours {
  protected readonly stage = toSignal(inject(EtudiantApi).monStage().pipe(ignorerErreur()));
  // La réunion la plus récente en premier
  protected readonly reunions = computed(() => [...(this.stage()?.reunions ?? [])].reverse());
  protected readonly total = computed(() =>
    compter(this.stage()?.observations.length ?? 0, 'retour'),
  );
}
