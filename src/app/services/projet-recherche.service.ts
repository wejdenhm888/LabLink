import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ProjetRecherche } from '../models/projet-recherche.model';
import { API_URL } from '../api.config';

@Injectable({
  providedIn: 'root'
})
export class ProjetRechercheService {

  private apiUrl = API_URL;

  constructor(private http: HttpClient) {}

  getAll(): Observable<ProjetRecherche[]> {
    return this.http.get<ProjetRecherche[]>(`${this.apiUrl}/projets`);
  }

  getById(id: number): Observable<ProjetRecherche> {
    return this.http.get<ProjetRecherche>(`${this.apiUrl}/projets/${id}`);
  }

  getByPartenaire(partenaireId: number): Observable<ProjetRecherche[]> {
    return this.http.get<ProjetRecherche[]>(
      `${this.apiUrl}/partenaires/${partenaireId}/projets`
    );
  }

  // le partenaire est donné dans l'URL, pas dans le projet
  create(partenaireId: number, projet: ProjetRecherche): Observable<ProjetRecherche> {
    return this.http.post<ProjetRecherche>(
      `${this.apiUrl}/partenaires/${partenaireId}/projets`, projet
    );
  }

  update(id: number, projet: ProjetRecherche): Observable<ProjetRecherche> {
    return this.http.put<ProjetRecherche>(`${this.apiUrl}/projets/${id}`, projet);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/projets/${id}`);
  }

  uploadDocument(id: number, fichier: File): Observable<ProjetRecherche> {
    const data = new FormData();
    data.append('file', fichier);
    return this.http.post<ProjetRecherche>(`${this.apiUrl}/projets/${id}/document`, data);
  }

  // responseType 'blob' : on reçoit le fichier brut, pas du JSON
  downloadDocument(id: number): Observable<Blob> {
    return this.http.get(`${this.apiUrl}/projets/${id}/document`, { responseType: 'blob' });
  }

  deleteDocument(id: number): Observable<ProjetRecherche> {
    return this.http.delete<ProjetRecherche>(`${this.apiUrl}/projets/${id}/document`);
  }
}
