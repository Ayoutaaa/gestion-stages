import { Component, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { Envoi } from '../coeur/envoi';
import { ignorerErreur } from '../coeur/erreurs';
import { Messages } from '../coeur/messages';
import { StageDetail } from '../coeur/modeles';
import { Champ } from '../partage/champ';
import { Icone } from '../partage/icone';
import { ListeLivrables } from '../partage/liste-livrables';
import { ZoneMessages } from '../partage/messages';
import { EtudiantApi } from './etudiant-api';
import { SansStage } from './sans-stage';

const { required, maxLength } = Validators;

@Component({
  selector: 'app-livrables',
  imports: [Champ, Icone, ListeLivrables, ReactiveFormsModule, SansStage, ZoneMessages],
  templateUrl: './livrables.html',
})
export class Livrables {
  private readonly api = inject(EtudiantApi);
  private readonly messages = inject(Messages);

  protected readonly envoi = new Envoi();
  protected readonly stage = signal<StageDetail | null | undefined>(undefined);
  protected readonly total = computed(() => {
    const nombre = this.stage()?.livrables.length ?? 0;
    if (nombre === 0) {
      return 'Aucun livrable déposé';
    }
    return nombre === 1 ? '1 livrable déposé' : `${nombre} livrables déposés`;
  });

  protected readonly formulaire = inject(FormBuilder).group({
    titre: ['', [required, maxLength(150)]],
    lien: ['', [required, maxLength(500)]],
    description: ['', maxLength(1000)],
  });

  constructor() {
    this.api
      .monStage()
      .pipe(ignorerErreur())
      .subscribe((stage) => this.stage.set(stage));
  }

  protected deposer(): void {
    this.envoi.lancer(
      this.formulaire,
      () => this.api.deposerLivrable(this.formulaire.getRawValue()),
      (livrable) => {
        this.stage.update(
          (stage) => stage && { ...stage, livrables: [livrable, ...stage.livrables] },
        );
        this.formulaire.reset();
        this.messages.succes('Livrable déposé');
      },
    );
  }
}
