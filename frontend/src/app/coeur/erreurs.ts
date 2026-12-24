import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { FormGroup } from '@angular/forms';
import { Router } from '@angular/router';
import { catchError, EMPTY, MonoTypeOperatorFunction, throwError } from 'rxjs';

import { Messages } from './messages';
import { Session } from './session';

/** Les erreurs de saisie envoyées par l'API : un message par champ. */
function erreursDeSaisie(erreur: HttpErrorResponse): Record<string, string> | undefined {
  return erreur.status === 400 ? erreur.error?.erreurs : undefined;
}

function texte(erreur: HttpErrorResponse): string {
  if (erreur.status === 0 || erreur.status >= 500) {
    return 'Le serveur ne répond pas correctement. Réessayez dans un instant.';
  }
  if (erreur.status === 403) {
    return "Vous n'avez pas le droit de faire cette action.";
  }
  // « detail » contient le message écrit par les services Java
  return erreur.error?.detail ?? 'Une erreur est survenue.';
}

/** Toutes les réponses de l'API passent ici : une page n'a pas à gérer elle-même les erreurs courantes. */
export const intercepteurErreurs: HttpInterceptorFn = (requete, suivant) => {
  const session = inject(Session);
  const messages = inject(Messages);
  const router = inject(Router);
  return suivant(requete).pipe(
    catchError((erreur: HttpErrorResponse) => {
      if (erreur.status === 401) {
        // Sur la page de connexion, 401 veut dire « mauvais mot de passe » : la page l'affiche elle-même
        if (!requete.url.endsWith('/connexion')) {
          session.oublier();
          router
            .navigate(['/connexion'])
            .then(() => messages.erreur('Votre session est terminée. Reconnectez-vous.'));
        }
      } else if (!erreursDeSaisie(erreur)) {
        messages.erreur(texte(erreur));
      }
      return throwError(() => erreur);
    }),
  );
};

/** Pour une page qui n'a rien de plus à faire : l'intercepteur a déjà affiché l'erreur. */
export function ignorerErreur<T>(): MonoTypeOperatorFunction<T> {
  return catchError(() => EMPTY);
}

/** Place chaque message de l'API sous son champ. */
export function placerErreurs(formulaire: FormGroup, erreur: HttpErrorResponse): void {
  for (const [champ, message] of Object.entries(erreursDeSaisie(erreur) ?? {})) {
    formulaire.get(champ)?.setErrors({ serveur: message });
  }
}
