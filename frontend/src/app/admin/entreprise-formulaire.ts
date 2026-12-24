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

const { required, email, maxLength } = Validators;

@Component({
  selector: 'app-entreprise-formulaire',
  imports: [Champ, DejaInscrits, Icone, ReactiveFormsModule, RouterLink, ZoneMessages],
  template: `
    <header class="titre">
      <h1>{{ id() ? "Modifier l'entreprise" : 'Ajouter une entreprise' }}</h1>
      <p class="sous-titre">Elle pourra ensuite accueillir des stages.</p>
      <div class="bandeau">
        <svg icone="entreprise"></svg>
        <p>{{ id() ? "Entreprise d'accueil" : "Nouvelle entreprise d'accueil" }}</p>
      </div>
    </header>
    <app-messages />

    <main id="page" class="etroit">
      <form class="bloc formulaire" [formGroup]="formulaire" (ngSubmit)="enregistrer()">
        <div class="grille">
          <app-champ nom="nom" libelle="Nom" [controle]="formulaire.controls.nom" />
          <app-champ nom="secteur" libelle="Secteur" [controle]="formulaire.controls.secteur" />
          <app-champ nom="adresse" libelle="Adresse" [controle]="formulaire.controls.adresse" />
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
        </div>
        <div class="actions">
          <button class="bouton" [disabled]="envoi.enCours()">
            {{ id() ? 'Enregistrer' : "Ajouter l'entreprise" }}
          </button>
          <a class="bouton secondaire" routerLink="/admin/entreprises">Annuler</a>
        </div>
      </form>
      @if (inscrits().length > 0) {
        <section
          [dejaInscrits]="inscrits()"
          titre="Entreprises déjà inscrites"
          voirTout="Voir toutes les entreprises"
          adresse="/admin/entreprises"
          [colonnes]="['Entreprise', 'Secteur', 'Adresse', 'Email']"
        ></section>
      }
    </main>
  `,
})
export class EntrepriseFormulaire implements OnInit {
  private readonly api = inject(AdminApi);
  private readonly router = inject(Router);
  private readonly messages = inject(Messages);

  /** Absent quand on ajoute une entreprise. */
  readonly id = input(undefined, {
    transform: (id?: string) => (id ? numberAttribute(id) : undefined),
  });

  protected readonly envoi = new Envoi();
  protected readonly inscrits = signal<Inscrit[]>([]);
  protected readonly formulaire = inject(FormBuilder).group({
    nom: ['', [required, maxLength(100)]],
    secteur: ['', maxLength(100)],
    adresse: ['', maxLength(255)],
    email: ['', [email, maxLength(100)]],
    telephone: ['', maxLength(20)],
  });

  ngOnInit(): void {
    const id = this.id();
    if (id === undefined) {
      this.api
        .entreprises()
        .pipe(ignorerErreur())
        .subscribe((liste) =>
          this.inscrits.set(
            liste.map((e) => ({ id: e.id, nom: e.nom, details: [e.secteur, e.adresse, e.email] })),
          ),
        );
      return;
    }
    this.api
      .entreprise(id)
      .pipe(ignorerErreur())
      .subscribe((entreprise) => remplir(this.formulaire, entreprise));
  }

  protected enregistrer(): void {
    this.envoi.lancer(
      this.formulaire,
      () => this.api.enregistrerEntreprise(this.id(), this.formulaire.getRawValue()),
      async () => {
        const succes = this.id() ? 'Modifications enregistrées' : 'Entreprise ajoutée';
        await this.router.navigate(['/admin/entreprises']);
        this.messages.succes(succes);
      },
    );
  }
}
