import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import {
  Enseignant,
  EnseignantAdmin,
  Entreprise,
  Etudiant,
  EtudiantSansStage,
  Stage,
  StageDetail,
  StatutStage,
  TableauDeBord,
} from '../coeur/modeles';

const API = '/api/admin';

/** Tous les appels HTTP de l'administrateur. GET lit, POST crée, PUT modifie, DELETE supprime. */
@Injectable({ providedIn: 'root' })
export class AdminApi {
  private readonly http = inject(HttpClient);

  tableauDeBord(): Observable<TableauDeBord> {
    return this.http.get<TableauDeBord>(`${API}/tableau-de-bord`);
  }

  // ----- Entreprises -----

  entreprises(): Observable<Entreprise[]> {
    return this.http.get<Entreprise[]>(`${API}/entreprises`);
  }

  entreprise(id: number): Observable<Entreprise> {
    return this.http.get<Entreprise>(`${API}/entreprises/${id}`);
  }

  // Avec un identifiant, l'entreprise est modifiée ; sans identifiant, elle est créée
  enregistrerEntreprise(id: number | undefined, saisie: object): Observable<Entreprise> {
    return this.enregistrer<Entreprise>('entreprises', id, saisie);
  }

  supprimerEntreprise(id: number): Observable<void> {
    return this.http.delete<void>(`${API}/entreprises/${id}`);
  }

  // ----- Enseignants -----

  enseignants(): Observable<EnseignantAdmin[]> {
    return this.http.get<EnseignantAdmin[]>(`${API}/enseignants`);
  }

  enseignant(id: number): Observable<Enseignant> {
    return this.http.get<Enseignant>(`${API}/enseignants/${id}`);
  }

  enregistrerEnseignant(id: number | undefined, saisie: object): Observable<Enseignant> {
    return this.enregistrer<Enseignant>('enseignants', id, saisie);
  }

  supprimerEnseignant(id: number): Observable<void> {
    return this.http.delete<void>(`${API}/enseignants/${id}`);
  }

  // ----- Étudiants -----

  etudiants(): Observable<Etudiant[]> {
    return this.http.get<Etudiant[]>(`${API}/etudiants`);
  }

  etudiant(id: number): Observable<Etudiant> {
    return this.http.get<Etudiant>(`${API}/etudiants/${id}`);
  }

  enregistrerEtudiant(id: number | undefined, saisie: object): Observable<Etudiant> {
    return this.enregistrer<Etudiant>('etudiants', id, saisie);
  }

  affecterEncadrant(etudiantId: number, enseignantId: number): Observable<Etudiant> {
    return this.http.put<Etudiant>(`${API}/etudiants/${etudiantId}/encadrant`, { enseignantId });
  }

  supprimerEtudiant(id: number): Observable<void> {
    return this.http.delete<void>(`${API}/etudiants/${id}`);
  }

  // ----- Stages -----

  stages(): Observable<Stage[]> {
    return this.http.get<Stage[]>(`${API}/stages`);
  }

  stage(id: number): Observable<StageDetail> {
    return this.http.get<StageDetail>(`${API}/stages/${id}`);
  }

  /** Les étudiants qui n'ont pas encore de stage. */
  etudiantsDisponibles(): Observable<EtudiantSansStage[]> {
    return this.http.get<EtudiantSansStage[]>(`${API}/stages/etudiants-disponibles`);
  }

  enregistrerStage(id: number | undefined, saisie: object): Observable<StageDetail> {
    return this.enregistrer<StageDetail>('stages', id, saisie);
  }

  changerStatut(id: number, statut: StatutStage): Observable<StageDetail> {
    return this.http.put<StageDetail>(`${API}/stages/${id}/statut`, { statut });
  }

  planifierSoutenance(id: number, date: string): Observable<StageDetail> {
    return this.http.put<StageDetail>(`${API}/stages/${id}/soutenance`, { date });
  }

  supprimerStage(id: number): Observable<void> {
    return this.http.delete<void>(`${API}/stages/${id}`);
  }

  private enregistrer<T>(ressource: string, id: number | undefined, saisie: object): Observable<T> {
    return id === undefined
      ? this.http.post<T>(`${API}/${ressource}`, saisie)
      : this.http.put<T>(`${API}/${ressource}/${id}`, saisie);
  }
}
