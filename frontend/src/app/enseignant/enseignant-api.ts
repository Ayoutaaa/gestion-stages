import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import {
  DemandeRecue,
  EspaceEnseignant,
  Etape,
  Observation,
  RendezVous,
  Reunion,
  StageDetail,
  StatutStage,
} from '../coeur/modeles';

const API = '/api/enseignant';

/** Tous les appels HTTP de l'enseignant. Le serveur vérifie que chaque stage est bien suivi par lui. */
@Injectable({ providedIn: 'root' })
export class EnseignantApi {
  private readonly http = inject(HttpClient);

  accueil(): Observable<EspaceEnseignant> {
    return this.http.get<EspaceEnseignant>(API);
  }

  reunions(): Observable<RendezVous[]> {
    return this.http.get<RendezVous[]>(`${API}/reunions`);
  }

  // ----- Demandes d'encadrement -----

  demandes(): Observable<DemandeRecue[]> {
    return this.http.get<DemandeRecue[]>(`${API}/demandes`);
  }

  accepter(demandeId: number): Observable<void> {
    return this.http.post<void>(`${API}/demandes/${demandeId}/accepter`, null);
  }

  refuser(demandeId: number, motif: string): Observable<void> {
    return this.http.post<void>(`${API}/demandes/${demandeId}/refuser`, { motif });
  }

  // ----- Un stage -----

  stage(id: number): Observable<StageDetail> {
    return this.http.get<StageDetail>(`${API}/stages/${id}`);
  }

  changerStatut(id: number, statut: StatutStage): Observable<StageDetail> {
    return this.http.put<StageDetail>(`${API}/stages/${id}/statut`, { statut });
  }

  planifierSoutenance(id: number, date: string): Observable<StageDetail> {
    return this.http.put<StageDetail>(`${API}/stages/${id}/soutenance`, { date });
  }

  rejeter(id: number, motif: string): Observable<void> {
    return this.http.post<void>(`${API}/stages/${id}/rejeter`, { motif });
  }

  ajouterEtape(stageId: number, saisie: object): Observable<Etape> {
    return this.http.post<Etape>(`${API}/stages/${stageId}/etapes`, saisie);
  }

  validerEtape(stageId: number, etapeId: number): Observable<Etape> {
    return this.http.post<Etape>(`${API}/stages/${stageId}/etapes/${etapeId}/valider`, null);
  }

  modifierEtape(stageId: number, etapeId: number, saisie: object): Observable<Etape> {
    return this.http.put<Etape>(`${API}/stages/${stageId}/etapes/${etapeId}`, saisie);
  }

  supprimerEtape(stageId: number, etapeId: number): Observable<void> {
    return this.http.delete<void>(`${API}/stages/${stageId}/etapes/${etapeId}`);
  }

  envoyerRetour(stageId: number, saisie: object): Observable<Observation> {
    return this.http.post<Observation>(`${API}/stages/${stageId}/observations`, saisie);
  }

  // ----- Réunions d'un stage -----

  planifierReunion(stageId: number, saisie: object): Observable<Reunion> {
    return this.http.post<Reunion>(`${API}/stages/${stageId}/reunions`, saisie);
  }

  modifierReunion(stageId: number, reunionId: number, saisie: object): Observable<Reunion> {
    return this.http.put<Reunion>(`${API}/stages/${stageId}/reunions/${reunionId}`, saisie);
  }

  supprimerReunion(stageId: number, reunionId: number): Observable<void> {
    return this.http.delete<void>(`${API}/stages/${stageId}/reunions/${reunionId}`);
  }
}
