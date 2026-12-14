import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, NgForm } from '@angular/forms';
import { UserService } from '../../services/user.service';
import { AuthService } from '../../services/auth.service';
import { messageErreur } from '../../utils/erreur';

@Component({
  selector: 'app-profil',
  imports: [CommonModule, FormsModule],
  templateUrl: './profil.component.html',
  styleUrl: './profil.component.css',
})
export class ProfilComponent {

  errorMessage: string = '';
  successMessage: string = '';
  envoiEnCours: boolean = false;

  motDePasse = { ancien: '', nouveau: '', confirmation: '' };
  mdpErreur: string = '';
  mdpSucces: string = '';
  mdpEnCours: boolean = false;

  // l'utilisateur vient de userService.moi(), déjà chargé par le layout
  constructor(public userService: UserService, public authService: AuthService) {}

  changerPhoto(input: HTMLInputElement): void {
    const fichier = input.files?.[0];
    if (!fichier) {
      return;
    }
    this.envoiEnCours = true;
    this.errorMessage = '';
    this.successMessage = '';

    this.userService.uploadMaPhoto(fichier).subscribe({
      next: () => {
        this.envoiEnCours = false;
        this.successMessage = 'Photo mise à jour !';
      },
      error: (err) => {
        this.envoiEnCours = false;
        this.errorMessage = messageErreur(err, "Erreur lors de l'envoi de la photo");
      }
    });
    input.value = '';
  }

  changerMotDePasse(form: NgForm): void {
    this.mdpErreur = '';
    this.mdpSucces = '';
    // la confirmation n'est vérifiée que côté front : le backend ne reçoit que l'ancien et le nouveau
    if (this.motDePasse.nouveau !== this.motDePasse.confirmation) {
      this.mdpErreur = 'Les deux nouveaux mots de passe ne sont pas identiques';
      return;
    }
    this.mdpEnCours = true;

    this.userService.changerMotDePasse(this.motDePasse.ancien, this.motDePasse.nouveau).subscribe({
      next: () => {
        this.mdpEnCours = false;
        this.mdpSucces = 'Mot de passe modifié !';
        form.resetForm();
      },
      error: (err) => {
        this.mdpEnCours = false;
        this.mdpErreur = messageErreur(err, 'Erreur lors du changement de mot de passe');
      }
    });
  }
}
