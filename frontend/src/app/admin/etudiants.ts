import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

import { Confirmation } from '../coeur/confirmation';
import { ignorerErreur } from '../coeur/erreurs';
import { compter } from '../coeur/libelles';
import { Messages } from '../coeur/messages';
import { EnseignantAdmin, Etudiant } from '../coeur/modeles';
import { Icone } from '../partage/icone';
import { ZoneMessages } from '../partage/messages';
import { AdminApi } from './admin-api';

@Component({
  selector: 'app-etudiants',
  imports: [Icone, RouterLink, ZoneMessages],
  templateUrl: './etudiants.html',
})
export class Etudiants {
  private readonly api = inject(AdminApi);
  private readonly messages = inject(Messages);
  private readonly confirmation = inject(Confirmation);

  private readonly etudiants = signal<Etudiant[] | null>(null);
  protected readonly enseignants = signal<EnseignantAdmin[]>([]);
  protected readonly recherche = signal('');
  /** L'étudiant dont l'encadrant vient d'être changé dans la liste : son bouton « Affecter » apparaît. */
  protected readonly modifie = signal<number | null>(null);

  // La liste se met à jour à chaque lettre, sans nouvelle requête
  protected readonly resultats = computed(() => {
    const texte = this.recherche().trim().toLowerCase();
    return this.etudiants()?.filter((e) =>
      `${e.nomComplet} ${e.matricule}`.toLowerCase().includes(texte),
    );
  });
  protected readonly total = computed(() => compter(this.resultats()?.length ?? 0, 'étudiant'));

  constructor() {
    this.charger();
    this.api
      .enseignants()
      .pipe(ignorerErreur())
      .subscribe((liste) => this.enseignants.set(liste));
  }

  private charger(): void {
    this.api
      .etudiants()
      .pipe(ignorerErreur())
      .subscribe((liste) => this.etudiants.set(liste));
  }

  protected affecter(etudiant: Etudiant, enseignantId: string): void {
    this.api
      .affecterEncadrant(etudiant.id, Number(enseignantId))
      .pipe(ignorerErreur())
      .subscribe((affecte) => {
        this.modifie.set(null);
        this.messages.succes(`${affecte.encadrant} encadre maintenant ${affecte.nomComplet}`);
        this.charger();
      });
  }

  protected async supprimer(etudiant: Etudiant): Promise<void> {
    if (await this.confirmation.demander(`Supprimer ${etudiant.nomComplet} ?`, 'Supprimer')) {
      this.api
        .supprimerEtudiant(etudiant.id)
        .pipe(ignorerErreur())
        .subscribe(() => {
          this.messages.succes('Étudiant supprimé');
          this.charger();
        });
    }
  }
}
