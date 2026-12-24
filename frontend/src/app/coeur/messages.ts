import { inject, Injectable, signal } from '@angular/core';
import { NavigationStart, Router } from '@angular/router';

export interface Message {
  type: 'succes' | 'erreur';
  texte: string;
}

/** Le message affiché en haut de la page. Il disparaît quand on change de page. */
@Injectable({ providedIn: 'root' })
export class Messages {
  private readonly affiche = signal<Message | null>(null);
  readonly courant = this.affiche.asReadonly();

  constructor() {
    inject(Router).events.subscribe((evenement) => {
      if (evenement instanceof NavigationStart) {
        this.effacer();
      }
    });
  }

  succes(texte: string): void {
    this.affiche.set({ type: 'succes', texte });
  }

  erreur(texte: string): void {
    this.affiche.set({ type: 'erreur', texte });
  }

  effacer(): void {
    this.affiche.set(null);
  }
}
