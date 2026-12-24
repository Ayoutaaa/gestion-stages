import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { Envoi } from '../coeur/envoi';
import { ignorerErreur } from '../coeur/erreurs';
import { Messages } from '../coeur/messages';
import { DemandeEnvoyee, Encadrement } from '../coeur/modeles';
import { Champ } from '../partage/champ';
import { Icone } from '../partage/icone';
import { ZoneMessages } from '../partage/messages';
import { Statut } from '../partage/statut';
import { EtudiantApi } from './etudiant-api';

const { required, maxLength } = Validators;

@Component({
  selector: 'app-encadrement',
  imports: [Champ, DatePipe, Icone, ReactiveFormsModule, Statut, ZoneMessages],
  templateUrl: './encadrement.html',
})
export class EncadrementPage {
  private readonly api = inject(EtudiantApi);
  private readonly messages = inject(Messages);

  protected readonly envoi = new Envoi();
  protected readonly encadrement = signal<Encadrement | null>(null);
  protected readonly choix = computed(
    () =>
      this.encadrement()?.enseignants.map(({ id, nomComplet, specialite }) => ({
        id,
        texte: specialite ? `${nomComplet}, ${specialite}` : nomComplet,
      })) ?? [],
  );

  protected readonly formulaire = inject(FormBuilder).group({
    enseignantId: ['' as string | number, required],
    message: ['', maxLength(1000)],
  });

  constructor() {
    this.charger();
  }

  private charger(): void {
    this.api
      .encadrement()
      .pipe(ignorerErreur())
      .subscribe((encadrement) => this.encadrement.set(encadrement));
  }

  protected envoyer(): void {
    this.envoi.lancer(
      this.formulaire,
      () => this.api.envoyerDemande(this.formulaire.getRawValue()),
      (demande) => {
        this.formulaire.reset({ enseignantId: '', message: '' });
        this.messages.succes(`Demande envoyée à ${demande.enseignant}`);
        this.charger();
      },
    );
  }

  protected annuler(demande: DemandeEnvoyee): void {
    this.api
      .annulerDemande(demande.id)
      .pipe(ignorerErreur())
      .subscribe(() => {
        this.messages.succes('Demande annulée');
        this.charger();
      });
  }
}
