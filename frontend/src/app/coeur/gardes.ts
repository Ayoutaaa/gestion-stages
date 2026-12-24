import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

import { Role } from './modeles';
import { ESPACES, Session } from './session';

// Les gardes évitent d'ouvrir une page inutile. La vraie protection reste dans Spring Security.

export const gardeConnecte: CanActivateFn = () =>
  inject(Session).utilisateur() ? true : inject(Router).createUrlTree(['/connexion']);

export const versMonEspace: CanActivateFn = () => {
  const utilisateur = inject(Session).utilisateur();
  return inject(Router).createUrlTree([utilisateur ? ESPACES[utilisateur.role] : '/connexion']);
};

export const gardeVisiteur: CanActivateFn = (route, etat) =>
  inject(Session).utilisateur() ? versMonEspace(route, etat) : true;

export function gardeRole(role: Role): CanActivateFn {
  return (route, etat) =>
    inject(Session).utilisateur()?.role === role ? true : versMonEspace(route, etat);
}
