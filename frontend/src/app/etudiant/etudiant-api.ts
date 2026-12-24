import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { DemandeEnvoyee, Encadrement, Etape, Livrable, StageDetail } from '../coeur/modeles';

const API = '/api/etudiant';

/** Tous les appels HTTP de l'étudiant. Aucun identifiant d'étudiant : le serveur le connaît par la session. */
@Injectable({ providedIn: 'root' })
export class EtudiantApi {
  private readonly http = inject(HttpClient);

  /** Donne null quand aucun stage n'est encore enregistré (réponse 204, sans contenu). */
  monStage(): Observable<StageDetail | null> {
    return this.http.get<StageDetail | null>(`${API}/stage`);
  }

  declarerAvancement(etapeId: number, pourcentage: number): Observable<Etape> {
    return this.http.put<Etape>(`${API}/etapes/${etapeId}/avancement`, { pourcentage });
  }

  deposerLivrable(saisie: object): Observable<Livrable> {
    return this.http.post<Livrable>(`${API}/livrables`, saisie);
  }

  // ----- Encadrement -----

  encadrement(): Observable<Encadrement> {
    return this.http.get<Encadrement>(`${API}/encadrement`);
  }

  envoyerDemande(saisie: object): Observable<DemandeEnvoyee> {
    return this.http.post<DemandeEnvoyee>(`${API}/demandes`, saisie);
  }

  annulerDemande(id: number): Observable<void> {
    return this.http.post<void>(`${API}/demandes/${id}/annuler`, null);
  }
}
