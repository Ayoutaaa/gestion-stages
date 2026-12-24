import { Component, inject, input, numberAttribute, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { Envoi, remplir } from '../coeur/envoi';
import { ignorerErreur } from '../coeur/erreurs';
import { Messages } from '../coeur/messages';
import { Champ } from '../partage/champ';
import { Icone } from '../partage/icone';
import { ZoneMessages } from '../partage/messages';
import { EnseignantApi } from './enseignant-api';

const { required, maxLength } = Validators;

@Component({
  selector: 'app-reunion-formulaire',
  imports: [Champ, Icone, ReactiveFormsModule, RouterLink, ZoneMessages],
  template: `
    <header class="titre">
      <h1>Réunion de suivi</h1>
      <p class="sous-titre">{{ etudiant() ? 'Avec ' + etudiant() : '' }}</p>
      <div class="bandeau">
        <svg icone="reunion"></svg>
        <p>Date, lieu et compte rendu</p>
      </div>
    </header>
    <app-messages />

    <main id="page" class="etroit">
      @if (etudiant()) {
        <form class="bloc formulaire" [formGroup]="formulaire" (ngSubmit)="enregistrer()">
          <div class="grille">
            <app-champ
              nom="dateHeure"
              libelle="Date et heure"
              type="datetime-local"
              [controle]="formulaire.controls.dateHeure"
            />
            <app-champ nom="lieu" libelle="Salle ou lien" [controle]="formulaire.controls.lieu" />
            <div class="toute-largeur">
              <app-champ
                nom="ordreDuJour"
                libelle="Ordre du jour"
                [controle]="formulaire.controls.ordreDuJour"
              />
              <app-champ
                nom="compteRendu"
                libelle="Compte rendu"
                type="textarea"
                aide="À remplir après la réunion. L'étudiant peut le lire."
                [controle]="formulaire.controls.compteRendu"
              />
            </div>
          </div>
          <div class="actions">
            <button class="bouton" [disabled]="envoi.enCours()">Enregistrer la réunion</button>
            <a class="bouton secondaire" [routerLink]="['/enseignant/stages', id()]">Annuler</a>
          </div>
        </form>
      }
    </main>
  `,
})
export class ReunionFormulaire implements OnInit {
  private readonly api = inject(EnseignantApi);
  private readonly router = inject(Router);
  private readonly messages = inject(Messages);

  readonly id = input.required({ transform: numberAttribute });
  readonly reunionId = input.required({ transform: numberAttribute });

  protected readonly envoi = new Envoi();
  protected readonly etudiant = signal('');
  protected readonly formulaire = inject(FormBuilder).group({
    dateHeure: ['', required],
    lieu: ['', maxLength(255)],
    ordreDuJour: ['', maxLength(500)],
    compteRendu: ['', maxLength(2000)],
  });

  ngOnInit(): void {
    this.api
      .stage(this.id())
      .pipe(ignorerErreur())
      .subscribe((stage) => {
        const reunion = stage.reunions.find(({ id }) => id === this.reunionId());
        if (!reunion) {
          this.messages.erreur("Cette réunion n'existe plus.");
          return;
        }
        // Le champ de date attend « yyyy-MM-ddTHH:mm », sans les secondes
        remplir(this.formulaire, { ...reunion, dateHeure: reunion.dateHeure.slice(0, 16) });
        this.etudiant.set(stage.etudiant.nomComplet);
      });
  }

  protected enregistrer(): void {
    this.envoi.lancer(
      this.formulaire,
      () => this.api.modifierReunion(this.id(), this.reunionId(), this.formulaire.getRawValue()),
      async () => {
        await this.router.navigate(['/enseignant/stages', this.id()]);
        this.messages.succes('Réunion enregistrée');
      },
    );
  }
}
