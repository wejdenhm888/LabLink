export type RoleLibelle = 'ADMIN' | 'COLLABORATEUR';

export interface Role {
  id: number;
  libelle: RoleLibelle;
}

// pas de password : l'API ne le renvoie jamais
export interface User {
  id?: number;
  prenom: string;
  nom: string;
  email: string;
  tel?: string;
  photo?: string;
  roles?: Role[];
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  prenom: string;
  nom: string;
  email: string;
  password: string;
  tel: string;
}

export interface AuthResponse {
  token: string;
  email: string;
  role: RoleLibelle;
}
