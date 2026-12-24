import { HttpErrorResponse } from '@angular/common/http';
import { signal } from '@angular/core';
import { FormGroup } from '@angular/forms';
import { finalize, Observable } from 'rxjs';

import { placerErreurs } from './erreurs';

/** L'envoi d'un formulaire : vérifie la saisie, bloque un double clic, puis place les erreurs de l'API. */
export class Envoi {
  private readonly actif = signal(false);
  readonly enCours = this.actif.asReadonly();

  lancer<T>(
    formulaire: FormGroup,
    requete: () => Observable<T>,
    ensuite: (reponse: T) => void,
  ): void {
    formulaire.markAllAsTouched();
    if (formulaire.invalid || this.actif()) {
      return;
    }
    this.actif.set(true);
    requete()
      .pipe(finalize(() => this.actif.set(false)))
      .subscribe({
        next: ensuite,
        error: (erreur: HttpErrorResponse) => placerErreurs(formulaire, erreur),
      });
  }
}

/** Remplit un formulaire avec un objet de l'API. Une valeur absente laisse le champ vide. */
export function remplir(formulaire: FormGroup, valeurs: object): void {
  const source = valeurs as Record<string, unknown>;
  for (const [nom, controle] of Object.entries(formulaire.controls)) {
    controle.setValue(source[nom] ?? '');
  }
}
