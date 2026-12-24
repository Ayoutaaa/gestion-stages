import { Component, computed, effect, ElementRef, inject, viewChild } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { NavigationEnd, Router, RouterLink, RouterOutlet } from '@angular/router';
import { filter, map } from 'rxjs';

import { Confirmation } from '../coeur/confirmation';
import { Role } from '../coeur/modeles';
import { ESPACES, Session } from '../coeur/session';
import { Icone, NomIcone } from './icone';

interface Lien {
  adresse: string;
  texte: string;
  icone: NomIcone;
}

const MENUS: Record<Role, Lien[]> = {
  ADMIN: [
    { adresse: '/admin', texte: "Vue d'ensemble", icone: 'accueil' },
    { adresse: '/admin/stages', texte: 'Stages', icone: 'stage' },
    { adresse: '/admin/etudiants', texte: 'Étudiants', icone: 'etudiant' },
    { adresse: '/admin/enseignants', texte: 'Enseignants', icone: 'enseignant' },
    { adresse: '/admin/entreprises', texte: 'Entreprises', icone: 'entreprise' },
  ],
  ENSEIGNANT: [
    { adresse: '/enseignant', texte: 'Mes étudiants', icone: 'etudiant' },
    { adresse: '/enseignant/demandes', texte: 'Demandes', icone: 'demande' },
    { adresse: '/enseignant/reunions', texte: 'Réunions', icone: 'reunion' },
  ],
  ETUDIANT: [
    { adresse: '/etudiant', texte: 'Mon stage', icone: 'stage' },
    { adresse: '/etudiant/encadrement', texte: 'Encadrement', icone: 'enseignant' },
    { adresse: '/etudiant/avancement', texte: 'Avancement', icone: 'avancement' },
    { adresse: '/etudiant/livrables', texte: 'Livrables', icone: 'livrable' },
    { adresse: '/etudiant/retours', texte: 'Retours', icone: 'retour' },
  ],
};

/** Le menu de gauche et la place de la page. Seule la page change quand on navigue : le menu reste en place. */
@Component({
  selector: 'app-gabarit',
  imports: [Icone, RouterLink, RouterOutlet],
  templateUrl: './gabarit.html',
})
export class Gabarit {
  private readonly session = inject(Session);
  private readonly router = inject(Router);
  protected readonly confirmation = inject(Confirmation);
  private readonly fenetre = viewChild.required<ElementRef<HTMLDialogElement>>('fenetre');

  // L'adresse de la page, sans les filtres (?statut=...)
  private readonly adresse = toSignal(
    this.router.events.pipe(
      filter((evenement) => evenement instanceof NavigationEnd),
      map((evenement) => evenement.urlAfterRedirects.split('?')[0]),
    ),
    { initialValue: '' },
  );

  protected readonly moi = this.session.utilisateur;
  protected readonly menu = computed(() => {
    const moi = this.moi();
    return moi ? MENUS[moi.role] : [];
  });

  constructor() {
    effect(() => {
      if (this.confirmation.question()) {
        this.fenetre().nativeElement.showModal();
      }
    });
  }

  /** Le lien de la page ouverte. La fiche d'un stage appartient à « Mes étudiants » pour l'enseignant. */
  protected actuel(lien: Lien): boolean {
    const adresse = this.adresse();
    // L'accueil d'un rôle est aussi le début des autres adresses : il doit correspondre exactement
    const accueil = Object.values(ESPACES).includes(lien.adresse);
    return (
      adresse === lien.adresse ||
      (!accueil && adresse.startsWith(lien.adresse + '/')) ||
      (lien.adresse === '/enseignant' && adresse.startsWith('/enseignant/stages/'))
    );
  }

  // Un simple lien #page rechargerait le site, à cause de <base href="/app/">
  protected allerAuContenu(evenement: Event): void {
    evenement.preventDefault();
    const contenu = document.getElementById('page');
    if (contenu) {
      contenu.tabIndex = -1;
      contenu.focus();
    }
  }

  protected fermer(): void {
    const fenetre = this.fenetre().nativeElement;
    this.confirmation.question()?.repondre(fenetre.returnValue === 'oui');
    fenetre.returnValue = '';
  }

  protected deconnecter(): void {
    this.session.deconnecter().subscribe(() => this.router.navigate(['/connexion']));
  }
}
