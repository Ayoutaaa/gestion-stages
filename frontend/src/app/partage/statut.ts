import { Component, computed, input } from '@angular/core';

import { LIBELLES_DEMANDE, LIBELLES_ETAPE, LIBELLES_STAGE } from '../coeur/libelles';
import { StatutDemande, StatutEtape, StatutStage } from '../coeur/modeles';

/** L'étiquette colorée d'un statut : <app-statut [etape]="etape.statut" /> */
@Component({
  selector: 'app-statut',
  template: '{{ libelle() }}',
  host: { '[class]': 'classes()' },
})
export class Statut {
  readonly stage = input<StatutStage>();
  readonly etape = input<StatutEtape>();
  readonly demande = input<StatutDemande>();

  protected readonly libelle = computed(() => {
    const [stage, etape, demande] = [this.stage(), this.etape(), this.demande()];
    return (
      (stage && LIBELLES_STAGE[stage]) ??
      (etape && LIBELLES_ETAPE[etape]) ??
      (demande && LIBELLES_DEMANDE[demande])
    );
  });

  // stages.css utilise s- pour un stage, e- pour une étape et d- pour une demande
  protected readonly classes = computed(() => {
    const prefixe = this.stage() ? 's' : this.etape() ? 'e' : 'd';
    const valeur = this.stage() ?? this.etape() ?? this.demande() ?? '';
    return `statut ${prefixe}-${valeur.toLowerCase()}`;
  });
}
