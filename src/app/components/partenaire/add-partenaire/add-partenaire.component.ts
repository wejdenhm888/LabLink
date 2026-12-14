import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { Partenaire } from '../../../models/partenaire.model';
import { PartenaireService } from '../../../services/partenaire.service';
import { messageErreur } from '../../../utils/erreur';

@Component({
  selector: 'app-add-partenaire',
  imports: [CommonModule, FormsModule],
  templateUrl: './add-partenaire.component.html',
  styleUrl: './add-partenaire.component.css',
})
export class AddPartenaireComponent {

  partenaire: Partenaire = {
    nom: '',
    email: '',
    tel: '',
    adresse: ''
  };

  errorMessage: string = '';
  successMessage: string = '';
  loading: boolean = false;

  constructor(
    private partenaireService: PartenaireService,
    private router: Router
  ) {}

  savePartenaire(): void {
    this.loading = true;
    this.errorMessage = '';

    this.partenaireService.create(this.partenaire).subscribe({
      next: () => {
        this.loading = false;
        this.successMessage = 'Partenaire ajouté avec succès !';
        setTimeout(() => this.router.navigate(['/partenaires']), 1500);
      },
      error: (err) => {
        this.loading = false;
        this.errorMessage = messageErreur(err, "Erreur lors de l'ajout du partenaire");
      }
    });
  }

  goBack(): void {
    this.router.navigate(['/partenaires']);
  }
}
