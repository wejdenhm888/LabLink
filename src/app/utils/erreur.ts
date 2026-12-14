import { HttpErrorResponse } from '@angular/common/http';

// Transforme une erreur du backend en message lisible pour l'utilisateur
export function messageErreur(err: HttpErrorResponse, parDefaut: string): string {
  if (err.status === 0) {
    return 'Serveur injoignable, vérifiez que le backend est démarré';
  }
  // certaines routes renvoient juste un texte, ex. "Cet email est déjà utilisé"
  if (typeof err.error === 'string' && err.error) {
    return err.error;
  }
  // erreurs de validation : { erreurs: { email: "Email invalide", ... } }
  if (err.error?.erreurs) {
    return Object.values(err.error.erreurs).join(', ');
  }
  if (err.error?.message) {
    return err.error.message;
  }
  return parDefaut;
}

// lance le téléchargement d'un fichier reçu du backend
export function telechargerFichier(contenu: Blob, nomFichier: string): void {
  const url = URL.createObjectURL(contenu);
  const lien = document.createElement('a');
  lien.href = url;
  lien.download = nomFichier;
  lien.click();
  URL.revokeObjectURL(url);
}
