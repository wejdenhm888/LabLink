import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ImportResultat, Partenaire } from '../models/partenaire.model';
import { API_URL } from '../api.config';

@Injectable({
  providedIn: 'root'
})
export class PartenaireService {

  private apiUrl = `${API_URL}/partenaires`;

  constructor(private http: HttpClient) {}

  getAll(): Observable<Partenaire[]> {
    return this.http.get<Partenaire[]>(this.apiUrl);
  }

  getById(id: number): Observable<Partenaire> {
    return this.http.get<Partenaire>(`${this.apiUrl}/${id}`);
  }

  create(partenaire: Partenaire): Observable<Partenaire> {
    return this.http.post<Partenaire>(this.apiUrl, partenaire);
  }

  update(id: number, partenaire: Partenaire): Observable<Partenaire> {
    return this.http.put<Partenaire>(`${this.apiUrl}/${id}`, partenaire);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  // un fichier s'envoie dans un FormData, pas en JSON
  uploadLogo(id: number, fichier: File): Observable<Partenaire> {
    const data = new FormData();
    data.append('file', fichier);
    return this.http.post<Partenaire>(`${this.apiUrl}/${id}/logo`, data);
  }

  // ?v=... oblige le navigateur à recharger l'image quand le logo change
  logoUrl(partenaire: Partenaire): string {
    return `${this.apiUrl}/${partenaire.id}/logo?v=${partenaire.logo}`;
  }

  importCsv(fichier: File): Observable<ImportResultat> {
    const data = new FormData();
    data.append('file', fichier);
    return this.http.post<ImportResultat>(`${this.apiUrl}/import`, data);
  }
}
