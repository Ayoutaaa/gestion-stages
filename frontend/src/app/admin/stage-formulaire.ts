import { Component, computed, inject, input, numberAttribute, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { Envoi, remplir } from '../coeur/envoi';
import { ignorerErreur } from '../coeur/erreurs';
import { Messages } from '../coeur/messages';
import { StageDetail } from '../coeur/modeles';
import { Champ, Choix } from '../partage/champ';
import { Icone } from '../partage/icone';
import { ZoneMessages } from '../partage/messages';
import { AdminApi } from './admin-api';

const { required, maxLength } = Validators;

@Component({
  selector: 'app-stage-formulaire',
  imports: [Champ, Icone, ReactiveFormsModule, RouterLink, ZoneMessages],
  templateUrl: './stage-formulaire.html',
})
export class StageFormulaire implements OnInit {
  private readonly api = inject(AdminApi);
  private readonly router = inject(Router);
  private readonly messages = inject(Messages);

  /** Absent quand on ajoute un stage. */
  readonly id = input(undefined, {
    transform: (id?: string) => (id ? numberAttribute(id) : undefined),
  });

  protected readonly envoi = new Envoi();
  protected readonly stage = signal<StageDetail | null>(null);
  protected readonly etudiants = signal<Choix[] | null>(null);
  protected readonly entreprises = signal<Choix[] | null>(null);
  protected readonly retour = computed(() =>
    this.id() ? `/admin/stages/${this.id()}` : '/admin/stages',
  );

  protected readonly formulaire = inject(FormBuilder).group({
    etudiantId: ['' as string | number, required],
    entrepriseId: ['' as string | number, required],
    sujet: ['', [required, maxLength(200)]],
    description: ['', maxLength(2000)],
    dateDebut: ['', required],
    dateFin: ['', required],
  });

  ngOnInit(): void {
    this.api
      .entreprises()
      .pipe(ignorerErreur())
      .subscribe((liste) => this.entreprises.set(liste.map(({ id, nom }) => ({ id, texte: nom }))));
    const id = this.id();
    if (id === undefined) {
      this.api
        .etudiantsDisponibles()
        .pipe(ignorerErreur())
        .subscribe((liste) =>
          this.etudiants.set(
            liste.map((e) => ({ id: e.id, texte: `${e.nomComplet}, ${e.matricule}` })),
          ),
        );
      return;
    }
    this.api
      .stage(id)
      .pipe(ignorerErreur())
      .subscribe((stage) => {
        this.stage.set(stage);
        // Après la création, l'étudiant ne change plus : il est le seul choix
        this.etudiants.set([
          { id: stage.etudiant.id, texte: `${stage.etudiant.nomComplet}, ${stage.matricule}` },
        ]);
        remplir(this.formulaire, {
          ...stage,
          etudiantId: stage.etudiant.id,
          entrepriseId: stage.entreprise.id,
        });
      });
  }

  protected enregistrer(): void {
    this.envoi.lancer(
      this.formulaire,
      () => this.api.enregistrerStage(this.id(), this.formulaire.getRawValue()),
      async (stage) => {
        await this.router.navigate(['/admin/stages', stage.id]);
        this.messages.succes(this.stage() ? 'Modifications enregistrées' : 'Stage ajouté');
      },
    );
  }
}
