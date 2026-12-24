import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

import { Confirmation } from '../coeur/confirmation';
import { ignorerErreur } from '../coeur/erreurs';
import { compter } from '../coeur/libelles';
import { Messages } from '../coeur/messages';
import { EnseignantAdmin } from '../coeur/modeles';
import { Icone } from '../partage/icone';
import { ZoneMessages } from '../partage/messages';
import { AdminApi } from './admin-api';

@Component({
  selector: 'app-enseignants',
  imports: [Icone, RouterLink, ZoneMessages],
  templateUrl: './enseignants.html',
})
export class Enseignants {
  private readonly api = inject(AdminApi);
  private readonly messages = inject(Messages);
  private readonly confirmation = inject(Confirmation);

  private readonly enseignants = signal<EnseignantAdmin[] | null>(null);
  protected readonly recherche = signal('');
  protected readonly resultats = computed(() => {
    const texte = this.recherche().trim().toLowerCase();
    return this.enseignants()?.filter((e) =>
      `${e.nomComplet} ${e.specialite ?? ''}`.toLowerCase().includes(texte),
    );
  });
  protected readonly total = computed(() => compter(this.resultats()?.length ?? 0, 'enseignant'));

  constructor() {
    this.charger();
  }

  private charger(): void {
    this.api
      .enseignants()
      .pipe(ignorerErreur())
      .subscribe((liste) => this.enseignants.set(liste));
  }

  protected async supprimer(enseignant: EnseignantAdmin): Promise<void> {
    if (await this.confirmation.demander(`Supprimer ${enseignant.nomComplet} ?`, 'Supprimer')) {
      this.api
        .supprimerEnseignant(enseignant.id)
        .pipe(ignorerErreur())
        .subscribe(() => {
          this.messages.succes('Enseignant supprimé');
          this.charger();
        });
    }
  }
}
