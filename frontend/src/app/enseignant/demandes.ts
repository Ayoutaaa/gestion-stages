import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';

import { ignorerErreur } from '../coeur/erreurs';
import { compter } from '../coeur/libelles';
import { Messages } from '../coeur/messages';
import { DemandeRecue } from '../coeur/modeles';
import { Icone } from '../partage/icone';
import { ZoneMessages } from '../partage/messages';
import { Statut } from '../partage/statut';
import { EnseignantApi } from './enseignant-api';

@Component({
  selector: 'app-demandes',
  imports: [DatePipe, Icone, Statut, ZoneMessages],
  templateUrl: './demandes.html',
})
export class Demandes {
  private readonly api = inject(EnseignantApi);
  private readonly messages = inject(Messages);

  protected readonly demandes = signal<DemandeRecue[] | null>(null);
  // L'API donne les plus récentes d'abord : on traite la plus ancienne en premier
  protected readonly enAttente = computed(
    () =>
      this.demandes()
        ?.filter((d) => d.statut === 'EN_ATTENTE')
        .reverse() ?? [],
  );
  protected readonly traitees = computed(
    () => this.demandes()?.filter((d) => d.statut !== 'EN_ATTENTE') ?? [],
  );
  protected readonly total = computed(
    () => compter(this.enAttente().length, 'demande', 'demandes', 'Aucune') + ' en attente',
  );

  constructor() {
    this.charger();
  }

  private charger(): void {
    this.api
      .demandes()
      .pipe(ignorerErreur())
      .subscribe((demandes) => this.demandes.set(demandes));
  }

  protected accepter(demande: DemandeRecue): void {
    this.api
      .accepter(demande.id)
      .pipe(ignorerErreur())
      .subscribe(() => {
        this.messages.succes(`Vous encadrez maintenant ${demande.etudiant.nomComplet}`);
        this.charger();
      });
  }

  protected refuser(demande: DemandeRecue, motif: string): void {
    this.api
      .refuser(demande.id, motif)
      .pipe(ignorerErreur())
      .subscribe(() => {
        this.messages.succes('Demande refusée');
        this.charger();
      });
  }
}
