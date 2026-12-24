import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';

import { ignorerErreur } from '../coeur/erreurs';
import { Messages } from '../coeur/messages';
import { Etape, StageDetail } from '../coeur/modeles';
import { ZoneMessages } from '../partage/messages';
import { Progression } from '../partage/progression';
import { Statut } from '../partage/statut';
import { EtudiantApi } from './etudiant-api';
import { SansStage } from './sans-stage';

@Component({
  selector: 'app-avancement',
  imports: [DatePipe, Progression, SansStage, Statut, ZoneMessages],
  templateUrl: './avancement.html',
})
export class Avancement {
  private readonly api = inject(EtudiantApi);
  private readonly messages = inject(Messages);

  protected readonly stage = signal<StageDetail | null | undefined>(undefined);
  /** Les curseurs déplacés mais pas encore enregistrés : identifiant de l'étape et pourcentage. */
  private readonly brouillon = signal<Record<number, number>>({});

  // Les étapes avec la position des curseurs : les anneaux bougent en même temps, avant l'enregistrement
  protected readonly etapes = computed(
    () =>
      this.stage()?.etapes.map((etape) => ({
        ...etape,
        avancement: this.brouillon()[etape.id] ?? etape.avancement,
      })) ?? [],
  );
  protected readonly total = computed(() => {
    const etapes = this.etapes();
    const somme = etapes.reduce((cumul, etape) => cumul + etape.avancement, 0);
    return etapes.length === 0 ? 0 : Math.round(somme / etapes.length);
  });

  constructor() {
    this.api
      .monStage()
      .pipe(ignorerErreur())
      .subscribe((stage) => this.stage.set(stage));
  }

  protected bouger(etape: Etape, valeur: string): void {
    this.brouillon.update((brouillon) => ({ ...brouillon, [etape.id]: Number(valeur) }));
  }

  protected enregistrer(etape: Etape): void {
    this.api
      .declarerAvancement(etape.id, etape.avancement)
      .pipe(ignorerErreur())
      .subscribe((declaree) => {
        // On remplace seulement cette étape : les autres curseurs déplacés restent à leur place
        this.stage.update(
          (stage) =>
            stage && {
              ...stage,
              etapes: stage.etapes.map((autre) => (autre.id === declaree.id ? declaree : autre)),
            },
        );
        this.brouillon.update(({ [declaree.id]: _enregistree, ...reste }) => reste);
        this.messages.succes(
          declaree.statut === 'TERMINEE'
            ? `« ${declaree.titre} » est terminée. Votre encadrant peut la valider.`
            : `Avancement enregistré : ${declaree.avancement} %`,
        );
      });
  }
}
