import { Partenaire } from './partenaire.model';

export interface ProjetRecherche {
  id?: number;
  libelle: string;
  financement?: number;
  duree?: number;
  description?: string;
  partenaire?: Partenaire;
  document?: string;      // nom du fichier sur le serveur
  documentNom?: string;   // nom d'origine, affiché et utilisé au téléchargement
}
