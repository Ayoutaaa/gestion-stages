import { Component, inject, input, numberAttribute, OnInit, signal } from '@angular/core';
import { Title } from '@angular/platform-browser';
import { Router, RouterLink } from '@angular/router';
import { Observable } from 'rxjs';

import { Confirmation } from '../coeur/confirmation';
import { ignorerErreur } from '../coeur/erreurs';
import { Messages } from '../coeur/messages';
import { StageDetail, StatutStage } from '../coeur/modeles';
import { Cycle } from '../partage/cycle';
import { InfosStage } from '../partage/infos-stage';
import { ListeEtapes } from '../partage/liste-etapes';
import { ListeLivrables } from '../partage/liste-livrables';
import { ListeObservations } from '../partage/liste-observations';
import { ZoneMessages } from '../partage/messages';
import { Progression } from '../partage/progression';
import { AdminApi } from './admin-api';

@Component({
  selector: 'app-stage-fiche',
  imports: [
    Cycle,
    InfosStage,
    ListeEtapes,
    ListeLivrables,
    ListeObservations,
    Progression,
    RouterLink,
    ZoneMessages,
  ],
  templateUrl: './stage-fiche.html',
})
export class StageFiche implements OnInit {
  private readonly api = inject(AdminApi);
  private readonly router = inject(Router);
  private readonly messages = inject(Messages);
  private readonly titre = inject(Title);
  private readonly confirmation = inject(Confirmation);

  readonly id = input.required({ transform: numberAttribute });
  protected readonly stage = signal<StageDetail | null>(null);

  ngOnInit(): void {
    this.api
      .stage(this.id())
      .pipe(ignorerErreur())
      .subscribe((stage) => {
        this.stage.set(stage);
        this.titre.setTitle(`${stage.etudiant.nomComplet} - Gestion des stages`);
      });
  }

  protected changer(statut: StatutStage): void {
    this.appliquer(this.api.changerStatut(this.id(), statut), 'Statut du stage changé');
  }

  protected planifier(date: string): void {
    this.appliquer(this.api.planifierSoutenance(this.id(), date), 'Soutenance planifiée');
  }

  protected async annuler(): Promise<void> {
    const question =
      'Annuler ce stage ? Si vous le réactivez, il repartira de son premier état, mais ses étapes seront conservées.';
    if (await this.confirmation.demander(question, 'Annuler le stage')) {
      this.changer('ANNULE');
    }
  }

  protected async supprimer(stage: StageDetail): Promise<void> {
    const question =
      `Supprimer le stage de ${stage.etudiant.nomComplet} ? ` +
      'Ses étapes, réunions, retours et livrables seront effacés aussi.';
    if (await this.confirmation.demander(question, 'Supprimer le stage')) {
      this.api
        .supprimerStage(stage.id)
        .pipe(ignorerErreur())
        .subscribe(async () => {
          await this.router.navigate(['/admin/stages']);
          this.messages.succes('Stage supprimé');
        });
    }
  }

  // L'API répond avec la fiche à jour : il suffit de la remplacer, sans recharger la page
  private appliquer(requete: Observable<StageDetail>, succes: string): void {
    requete.pipe(ignorerErreur()).subscribe((stage) => {
      this.stage.set(stage);
      this.messages.succes(succes);
    });
  }
}
