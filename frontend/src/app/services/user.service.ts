import { Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { RoleLibelle, User } from '../models/user.model';
import { API_URL } from '../api.config';

@Injectable({
  providedIn: 'root'
})
export class UserService {

  private apiUrl = `${API_URL}/users`;

  // l'utilisateur connecté, partagé entre la barre du haut et la page profil :
  // quand la photo change sur le profil, la barre du haut se met à jour aussi
  moi = signal<User | null>(null);

  constructor(private http: HttpClient) {}

  getAll(): Observable<User[]> {
    return this.http.get<User[]>(this.apiUrl);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  // le backend attend le rôle dans l'URL : /users/1/role?role=ADMIN
  changeRole(id: number, role: RoleLibelle): Observable<User> {
    return this.http.put<User>(`${this.apiUrl}/${id}/role`, {}, { params: { role } });
  }

  chargerMoi(): Observable<User> {
    return this.http.get<User>(`${this.apiUrl}/me`).pipe(tap(user => this.moi.set(user)));
  }

  uploadMaPhoto(fichier: File): Observable<User> {
    const data = new FormData();
    data.append('file', fichier);
    return this.http.post<User>(`${this.apiUrl}/me/photo`, data).pipe(tap(user => this.moi.set(user)));
  }

  changerMotDePasse(ancien: string, nouveau: string): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/me/password`, { ancien, nouveau });
  }

  // sans photo, on affiche l'avatar par défaut de Velzon
  photoUrl(user: User | null): string {
    if (!user?.photo) {
      return 'assets/images/users/user-dummy-img.jpg';
    }
    return `${this.apiUrl}/${user.id}/photo?v=${user.photo}`;
  }
}
