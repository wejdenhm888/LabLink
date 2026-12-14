export interface Partenaire {
  id?: number;
  nom: string;
  tel?: string;
  email: string;
  adresse?: string;
  logo?: string;
}

// réponse de l'import CSV
export interface ImportResultat {
  importes: number;
  erreurs: string[];
}
