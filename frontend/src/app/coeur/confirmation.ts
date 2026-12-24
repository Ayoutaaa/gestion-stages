import { Injectable, signal } from '@angular/core';

export interface Question {
  texte: string;
  action: string;
  repondre: (oui: boolean) => void;
}

/** Demande une confirmation avant une suppression. La fenêtre est dans le gabarit. */
@Injectable({ providedIn: 'root' })
export class Confirmation {
  private readonly posee = signal<Question | null>(null);
  readonly question = this.posee.asReadonly();

  demander(texte: string, action: string): Promise<boolean> {
    return new Promise((resoudre) => {
      this.posee.set({
        texte,
        action,
        repondre: (oui) => {
          this.posee.set(null);
          resoudre(oui);
        },
      });
    });
  }
}
