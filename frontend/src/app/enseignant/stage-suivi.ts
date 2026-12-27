import { DatePipe } from '@angular/common';
import { Component, inject, input, numberAttribute, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Title } from '@angular/platform-browser';
import { Router, RouterLink } from '@angular/router';
import { Observable } from 'rxjs';

import { Confirmation } from '../coeur/confirmation';
import { Envoi, remplir } from '../coeur/envoi';
import { ignorerErreur } from '../coeur/erreurs';
import { Messages } from '../coeur/messages';
import { Etape, Reunion, StageDetail, StatutStage } from '../coeur/modeles';
import { Calendrier } from '../partage/calendrier';
import { Champ } from '../partage/champ';
import { Cycle } from '../partage/cycle';
import { InfosStage } from '../partage/infos-stage';
import { ListeEtapes } from '../partage/liste-etapes';
import { ListeLivrables } from '../partage/liste-livrables';
import { ListeObservations } from '../partage/liste-observations';
import { ZoneMessages } from '../partage/messages';
import { Progression } from '../partage/progression';
import { EnseignantApi } from './enseignant-api';

const { required, maxLength } = Validators;

/** La fiche d'un stage pour son encadrant : état, étapes, réunions et retours. */
@Component({
  selector: 'app-stage-suivi',
  imports: [
    Calendrier,
    Champ,
    Cycle,
    DatePipe,
    InfosStage,
    ListeEtapes,
    ListeLivrables,
    ListeObservations,
    Progression,
    ReactiveFormsModule,
    RouterLink,
    ZoneMessages,
  ],
  templateUrl: './stage-suivi.html',
})
export class StageSuivi implements OnInit {
  private readonly api = inject(EnseignantApi);
  private readonly router = inject(Router);
  private readonly messages = inject(Messages);
  private readonly titre = inject(Title);
  private readonly confirmation = inject(Confirmation);
  private readonly constructeur = inject(FormBuilder);

  readonly id = input.required({ transform: numberAttribute });
  protected readonly stage = signal<StageDetail | null>(null);
  protected readonly envoi = new Envoi();

  protected readonly etape = this.constructeur.group({
    titre: ['', [required, maxLength(150)]],
    dateLimite: [''],
    description: ['', maxLength(1000)],
  });
  /** L'étape en cours de modification ; null quand le formulaire sert à en ajouter une. */
  protected readonly etapeModifiee = signal<number | null>(null);

  protected readonly reunion = this.constructeur.group({
    dateHeure: ['', required],
    lieu: ['', maxLength(255)],
    ordreDuJour: ['', maxLength(500)],
  });
  protected readonly retour = this.constructeur.group({
    type: ['OBSERVATION'],
    contenu: ['', [required, maxLength(2000)]],
  });

  ngOnInit(): void {
    this.charger();
  }

  private charger(): void {
    this.api
      .stage(this.id())
      .pipe(ignorerErreur())
      .subscribe((stage) => {
        this.stage.set(stage);
        this.titre.setTitle(`${stage.etudiant.nomComplet} - Gestion des stages`);
      });
  }

  // ----- État du stage -----

  protected changer(statut: StatutStage): void {
    this.appliquer(this.api.changerStatut(this.id(), statut), 'Statut du stage changé');
  }

  protected planifier(date: string): void {
    this.appliquer(this.api.planifierSoutenance(this.id(), date), 'Soutenance planifiée');
  }

  protected rejeter(stage: StageDetail, motif: string): void {
    this.api
      .rejeter(stage.id, motif)
      .pipe(ignorerErreur())
      .subscribe(async () => {
        await this.router.navigate(['/enseignant']);
        this.messages.succes(`Vous n'encadrez plus ${stage.etudiant.nomComplet}`);
      });
  }

  // ----- Étapes, réunions et retours -----

  protected ajouterEtape(tiroir: HTMLDetailsElement): void {
    const modifiee = this.etapeModifiee();
    this.envoi.lancer(
      this.etape,
      () =>
        modifiee === null
          ? this.api.ajouterEtape(this.id(), this.etape.getRawValue())
          : this.api.modifierEtape(this.id(), modifiee, this.etape.getRawValue()),
      () => {
        this.abandonnerEtape(tiroir);
        this.reussi(modifiee === null ? 'Étape ajoutée' : 'Étape enregistrée');
      },
    );
  }

  protected modifierEtape(etape: Etape, tiroir: HTMLDetailsElement): void {
    this.etapeModifiee.set(etape.id);
    remplir(this.etape, etape);
    tiroir.open = true;
    tiroir.scrollIntoView({ block: 'nearest' });
  }

  protected abandonnerEtape(tiroir: HTMLDetailsElement): void {
    this.etapeModifiee.set(null);
    this.etape.reset();
    tiroir.open = false;
  }

  protected async supprimerEtape(etape: Etape, tiroir: HTMLDetailsElement): Promise<void> {
    if (
      await this.confirmation.demander('Supprimer cette étape et son avancement ?', 'Supprimer')
    ) {
      if (this.etapeModifiee() === etape.id) {
        this.abandonnerEtape(tiroir);
      }
      this.appliquer(this.api.supprimerEtape(this.id(), etape.id), 'Étape supprimée');
    }
  }

  protected validerEtape(etape: Etape): void {
    this.appliquer(this.api.validerEtape(this.id(), etape.id), 'Étape validée');
  }

  protected planifierReunion(tiroir: HTMLDetailsElement): void {
    this.envoi.lancer(
      this.reunion,
      () => this.api.planifierReunion(this.id(), this.reunion.getRawValue()),
      () => {
        this.reunion.reset();
        tiroir.open = false;
        this.reussi('Réunion planifiée');
      },
    );
  }

  protected async supprimerReunion(reunion: Reunion): Promise<void> {
    if (
      await this.confirmation.demander('Supprimer cette réunion et son compte rendu ?', 'Supprimer')
    ) {
      this.appliquer(this.api.supprimerReunion(this.id(), reunion.id), 'Réunion supprimée');
    }
  }

  protected envoyerRetour(stage: StageDetail): void {
    this.envoi.lancer(
      this.retour,
      () => this.api.envoyerRetour(stage.id, this.retour.getRawValue()),
      () => {
        this.retour.reset({ type: 'OBSERVATION' });
        this.reussi(`Retour envoyé à ${stage.etudiant.nomComplet}`);
      },
    );
  }

  private appliquer(requete: Observable<unknown>, succes: string): void {
    requete.pipe(ignorerErreur()).subscribe(() => this.reussi(succes));
  }

  // Une action peut changer l'avancement ou l'état du stage : on relit toute la fiche
  private reussi(succes: string): void {
    this.messages.succes(succes);
    this.charger();
  }
}
