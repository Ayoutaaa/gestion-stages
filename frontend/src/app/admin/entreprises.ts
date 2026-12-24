import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

import { Confirmation } from '../coeur/confirmation';
import { ignorerErreur } from '../coeur/erreurs';
import { compter } from '../coeur/libelles';
import { Messages } from '../coeur/messages';
import { Entreprise } from '../coeur/modeles';
import { Icone } from '../partage/icone';
import { ZoneMessages } from '../partage/messages';
import { AdminApi } from './admin-api';

@Component({
  selector: 'app-entreprises',
  imports: [Icone, RouterLink, ZoneMessages],
  templateUrl: './entreprises.html',
})
export class Entreprises {
  private readonly api = inject(AdminApi);
  private readonly messages = inject(Messages);
  private readonly confirmation = inject(Confirmation);

  private readonly entreprises = signal<Entreprise[] | null>(null);
  protected readonly recherche = signal('');
  protected readonly resultats = computed(() => {
    const texte = this.recherche().trim().toLowerCase();
    return this.entreprises()?.filter((e) =>
      `${e.nom} ${e.secteur ?? ''}`.toLowerCase().includes(texte),
    );
  });
  protected readonly total = computed(() =>
    compter(this.resultats()?.length ?? 0, 'entreprise', 'entreprises', 'Aucune'),
  );

  constructor() {
    this.charger();
  }

  private charger(): void {
    this.api
      .entreprises()
      .pipe(ignorerErreur())
      .subscribe((liste) => this.entreprises.set(liste));
  }

  protected async supprimer(entreprise: Entreprise): Promise<void> {
    if (await this.confirmation.demander(`Supprimer ${entreprise.nom} ?`, 'Supprimer')) {
      this.api
        .supprimerEntreprise(entreprise.id)
        .pipe(ignorerErreur())
        .subscribe(() => {
          this.messages.succes('Entreprise supprimée');
          this.charger();
        });
    }
  }
}
