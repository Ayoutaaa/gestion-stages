import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable, signal } from '@angular/core';
import { catchError, map, Observable, of, switchMap, tap } from 'rxjs';

import { Role, Utilisateur } from './modeles';

export const ESPACES: Record<Role, string> = {
  ADMIN: '/admin',
  ENSEIGNANT: '/enseignant',
  ETUDIANT: '/etudiant',
};

/**
 * Qui est connecté ? La session est gardée par Spring Boot dans un cookie que JavaScript ne peut pas lire :
 * aucun mot de passe ni jeton n'est enregistré dans le navigateur par Angular.
 */
@Injectable({ providedIn: 'root' })
export class Session {
  private readonly http = inject(HttpClient);
  private readonly courant = signal<Utilisateur | null>(null);

  readonly utilisateur = this.courant.asReadonly();

  /** L'API répond 204 (null ici) si personne n'est connecté. Cette requête reçoit aussi le jeton anti-CSRF. */
  charger(): Observable<Utilisateur | null> {
    return this.http.get<Utilisateur | null>('/api/moi').pipe(
      catchError(() => of(null)),
      tap((utilisateur) => this.courant.set(utilisateur)),
    );
  }

  connecter(email: string, motDePasse: string): Observable<Utilisateur | null> {
    const identifiants = new HttpParams({ fromObject: { email, motDePasse } });
    return this.http.post('/api/connexion', identifiants).pipe(switchMap(() => this.charger()));
  }

  // Le jeton anti-CSRF change après la déconnexion : charger() récupère le nouveau
  deconnecter(): Observable<void> {
    return this.http.post('/api/deconnexion', null).pipe(
      switchMap(() => this.charger()),
      map(() => undefined),
    );
  }

  /** La session a expiré côté serveur. */
  oublier(): void {
    this.courant.set(null);
  }
}
