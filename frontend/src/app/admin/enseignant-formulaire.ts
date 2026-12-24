import { Component, inject, input, numberAttribute, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { Envoi, remplir } from '../coeur/envoi';
import { ignorerErreur } from '../coeur/erreurs';
import { Messages } from '../coeur/messages';
import { Champ } from '../partage/champ';
import { Icone } from '../partage/icone';
import { ZoneMessages } from '../partage/messages';
import { AdminApi } from './admin-api';
import { DejaInscrits, Inscrit } from './deja-inscrits';

const { required, email, minLength, maxLength } = Validators;

@Component({
  selector: 'app-enseignant-formulaire',
  imports: [Champ, DejaInscrits, Icone, ReactiveFormsModule, RouterLink, ZoneMessages],
  template: `
    <header class="titre">
      <h1>{{ id() ? "Modifier l'enseignant" : 'Ajouter un enseignant' }}</h1>
      <p class="sous-titre">L'enseignant se connecte avec cet email et ce mot de passe.</p>
      <div class="bandeau">
        <svg icone="enseignant"></svg>
        <p>{{ id() ? 'Compte enseignant' : 'Nouveau compte enseignant' }}</p>
      </div>
    </header>
    <app-messages />

    <main id="page" class="etroit">
      <form class="bloc formulaire" [formGroup]="formulaire" (ngSubmit)="enregistrer()">
        <div class="grille">
          <app-champ nom="prenom" libelle="Prénom" [controle]="formulaire.controls.prenom" />
          <app-champ nom="nom" libelle="Nom" [controle]="formulaire.controls.nom" />
          <app-champ
            nom="email"
            libelle="Email"
            type="email"
            [controle]="formulaire.controls.email"
          />
          <app-champ
            nom="telephone"
            libelle="Téléphone"
            type="tel"
            [controle]="formulaire.controls.telephone"
          />
          <app-champ
            nom="specialite"
            libelle="Spécialité"
            [controle]="formulaire.controls.specialite"
          />
          <app-champ
            nom="motDePasse"
            libelle="Mot de passe"
            type="password"
            [aide]="
              id()
                ? 'Laissez vide pour garder le mot de passe actuel'
                : 'Au moins 8 caractères, à transmettre à la personne'
            "
            [controle]="formulaire.controls.motDePasse"
          />
        </div>
        <div class="actions">
          <button class="bouton" [disabled]="envoi.enCours()">
            {{ id() ? 'Enregistrer' : "Ajouter l'enseignant" }}
          </button>
          <a class="bouton secondaire" routerLink="/admin/enseignants">Annuler</a>
        </div>
      </form>
      @if (inscrits().length > 0) {
        <section
          [dejaInscrits]="inscrits()"
          titre="Enseignants déjà inscrits"
          voirTout="Voir tous les enseignants"
          adresse="/admin/enseignants"
          [colonnes]="['Enseignant', 'Spécialité', 'Email', 'Étudiants suivis']"
        ></section>
      }
    </main>
  `,
})
export class EnseignantFormulaire implements OnInit {
  private readonly api = inject(AdminApi);
  private readonly router = inject(Router);
  private readonly messages = inject(Messages);

  /** Absent quand on ajoute un enseignant. */
  readonly id = input(undefined, {
    transform: (id?: string) => (id ? numberAttribute(id) : undefined),
  });

  protected readonly envoi = new Envoi();
  protected readonly inscrits = signal<Inscrit[]>([]);
  protected readonly formulaire = inject(FormBuilder).group({
    prenom: ['', [required, maxLength(50)]],
    nom: ['', [required, maxLength(50)]],
    email: ['', [required, email, maxLength(100)]],
    telephone: ['', maxLength(20)],
    specialite: ['', maxLength(100)],
    motDePasse: ['', [minLength(8), maxLength(72)]],
  });

  ngOnInit(): void {
    const id = this.id();
    if (id === undefined) {
      this.formulaire.controls.motDePasse.addValidators(required);
      this.formulaire.controls.motDePasse.updateValueAndValidity();
      this.api
        .enseignants()
        .pipe(ignorerErreur())
        .subscribe((liste) =>
          this.inscrits.set(
            liste.map((e) => ({
              id: e.id,
              nom: e.nomComplet,
              details: [e.specialite, e.email, e.etudiantsSuivis.join(', ') || 'Aucun'],
            })),
          ),
        );
      return;
    }
    this.api
      .enseignant(id)
      .pipe(ignorerErreur())
      .subscribe((enseignant) => remplir(this.formulaire, enseignant));
  }

  protected enregistrer(): void {
    this.envoi.lancer(
      this.formulaire,
      () => this.api.enregistrerEnseignant(this.id(), this.formulaire.getRawValue()),
      async () => {
        const succes = this.id() ? 'Modifications enregistrées' : 'Enseignant ajouté';
        await this.router.navigate(['/admin/enseignants']);
        this.messages.succes(succes);
      },
    );
  }
}
