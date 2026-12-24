import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { FormControl, FormGroup } from '@angular/forms';
import { provideRouter, Router } from '@angular/router';

import { Envoi } from './envoi';
import { intercepteurErreurs } from './erreurs';
import { Messages } from './messages';

describe("Les erreurs de l'API", () => {
  let http: HttpClient;
  let api: HttpTestingController;
  let messages: Messages;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([intercepteurErreurs])),
        provideHttpClientTesting(),
        provideRouter([{ path: 'connexion', children: [] }]),
      ],
    });
    http = TestBed.inject(HttpClient);
    api = TestBed.inject(HttpTestingController);
    messages = TestBed.inject(Messages);
  });

  it('affiche le message de la règle métier', () => {
    http.post('/api/etudiant/demandes', {}).subscribe({ error: () => undefined });
    api
      .expectOne('/api/etudiant/demandes')
      .flush({ detail: 'Vous avez déjà un encadrant' }, { status: 409, statusText: 'Conflict' });
    expect(messages.courant()).toEqual({ type: 'erreur', texte: 'Vous avez déjà un encadrant' });
  });

  it('revient à la connexion quand la session est terminée', async () => {
    http.get('/api/etudiant/stage').subscribe({ error: () => undefined });
    api.expectOne('/api/etudiant/stage').flush(null, { status: 401, statusText: 'Unauthorized' });
    await vi.waitFor(() => expect(messages.courant()?.texte).toContain('session est terminée'));
    expect(TestBed.inject(Router).url).toBe('/connexion');
  });

  it('place les erreurs de saisie sous les bons champs, sans message général', () => {
    const formulaire = new FormGroup({ nom: new FormControl('x'), email: new FormControl('') });
    const envoi = new Envoi();
    envoi.lancer(
      formulaire,
      () => http.post('/api/admin/entreprises', {}),
      () => undefined,
    );
    expect(envoi.enCours()).toBe(true);
    api
      .expectOne('/api/admin/entreprises')
      .flush({ erreurs: { nom: 'Nom trop court' } }, { status: 400, statusText: 'Bad Request' });
    expect(formulaire.controls.nom.errors).toEqual({ serveur: 'Nom trop court' });
    expect(messages.courant()).toBeNull();
    expect(envoi.enCours()).toBe(false);
  });
});
