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
  selector: 'app-etudiant-formulaire',
  imports: [Champ, DejaInscrits, Icone, ReactiveFormsModule, RouterLink, ZoneMessages],
  template: `
    <header class="titre">
      <h1>{{ id() ? "Modifier l'étudiant" : 'Ajouter un étudiant' }}</h1>
      <p class="sous-titre">L'étudiant se connecte avec cet email et ce mot de passe.</p>
      <div class="bandeau">
        <svg icone="etudiant"></svg>
        <p>{{ id() ? 'Compte étudiant' : 'Nouveau compte étudiant' }}</p>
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
            nom="matricule"
            libelle="Matricule"
            [controle]="formulaire.controls.matricule"
          />
          <app-champ nom="filiere" libelle="Filière" [controle]="formulaire.controls.filiere" />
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
            {{ id() ? 'Enregistrer' : "Ajouter l'étudiant" }}
          </button>
          <a class="bouton secondaire" routerLink="/admin/etudiants">Annuler</a>
        </div>
      </form>
      @if (inscrits().length > 0) {
        <section
          [dejaInscrits]="inscrits()"
          titre="Étudiants déjà inscrits"
          voirTout="Voir tous les étudiants"
          adresse="/admin/etudiants"
          [colonnes]="['Étudiant', 'Matricule', 'Filière', 'Encadrant']"
        ></section>
      }
    </main>
  `,
})
export class EtudiantFormulaire implements OnInit {
  private readonly api = inject(AdminApi);
  private readonly router = inject(Router);
  private readonly messages = inject(Messages);

  /** Absent quand on ajoute un étudiant. */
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
    matricule: ['', [required, maxLength(20)]],
    filiere: ['', maxLength(100)],
    motDePasse: ['', [minLength(8), maxLength(72)]],
  });

  ngOnInit(): void {
    const id = this.id();
    if (id === undefined) {
      this.formulaire.controls.motDePasse.addValidators(required);
      this.formulaire.controls.motDePasse.updateValueAndValidity();
      this.api
        .etudiants()
        .pipe(ignorerErreur())
        .subscribe((liste) =>
          this.inscrits.set(
            liste.map((e) => ({
              id: e.id,
              nom: e.nomComplet,
              details: [e.matricule, e.filiere, e.encadrant ?? 'Pas encore affecté'],
            })),
          ),
        );
      return;
    }
    this.api
      .etudiant(id)
      .pipe(ignorerErreur())
      .subscribe((etudiant) => remplir(this.formulaire, etudiant));
  }

  protected enregistrer(): void {
    this.envoi.lancer(
      this.formulaire,
      () => this.api.enregistrerEtudiant(this.id(), this.formulaire.getRawValue()),
      async () => {
        const succes = this.id() ? 'Modifications enregistrées' : 'Étudiant ajouté';
        await this.router.navigate(['/admin/etudiants']);
        this.messages.succes(succes);
      },
    );
  }
}
