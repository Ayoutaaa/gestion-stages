import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router, UrlTree } from '@angular/router';

import { gardeConnecte, gardeRole } from './gardes';
import { Utilisateur } from './modeles';
import { Session } from './session';

const LINA: Utilisateur = {
  email: 'lina@exemple.tn',
  nomComplet: 'Lina Ben Ali',
  role: 'ETUDIANT',
};

describe('Session et gardes', () => {
  let session: Session;
  let api: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    session = TestBed.inject(Session);
    api = TestBed.inject(HttpTestingController);
  });

  afterEach(() => api.verify());

  const adresse = (reponse: unknown) => TestBed.inject(Router).serializeUrl(reponse as UrlTree);

  function connecter(): void {
    session.connecter(LINA.email, 'stages2027').subscribe();
    const requete = api.expectOne('/api/connexion');
    expect(requete.request.method).toBe('POST');
    expect(requete.request.body.toString()).toContain('motDePasse=stages2027');
    requete.flush(null);
    api.expectOne('/api/moi').flush(LINA);
  }

  it("retient l'utilisateur après la connexion", () => {
    connecter();
    expect(session.utilisateur()).toEqual(LINA);
  });

  it("n'a pas d'utilisateur quand l'API répond 204", () => {
    session.charger().subscribe();
    api.expectOne('/api/moi').flush(null, { status: 204, statusText: 'No Content' });
    expect(session.utilisateur()).toBeNull();
  });

  it('envoie un visiteur vers la connexion', () => {
    const reponse = TestBed.runInInjectionContext(() => gardeConnecte({} as never, {} as never));
    expect(adresse(reponse)).toBe('/connexion');
  });

  it("ramène un étudiant dans son espace s'il ouvre l'administration", () => {
    connecter();
    const reponse = TestBed.runInInjectionContext(() =>
      gardeRole('ADMIN')({} as never, {} as never),
    );
    expect(adresse(reponse)).toBe('/etudiant');
  });
});
