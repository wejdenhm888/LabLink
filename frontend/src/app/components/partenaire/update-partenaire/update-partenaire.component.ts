import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { Partenaire } from '../../../models/partenaire.model';
import { PartenaireService } from '../../../services/partenaire.service';
import { messageErreur } from '../../../utils/erreur';

@Component({
  selector: 'app-update-partenaire',
  imports: [CommonModule, FormsModule],
  templateUrl: './update-partenaire.component.html',
  styleUrl: './update-partenaire.component.css',
})
export class UpdatePartenaireComponent implements OnInit {

  id!: number;
  partenaire: Partenaire | null = null;

  errorMessage: string = '';
  successMessage: string = '';
  loading: boolean = false;
  logoEnCours: boolean = false;

  constructor(
    private route: ActivatedRoute,
    public partenaireService: PartenaireService,
    private router: Router
  ) {}

  ngOnInit(): void {
    // l'id vient de l'adresse : /partenaires/update/3 donne 3
    this.id = Number(this.route.snapshot.paramMap.get('id'));

    this.partenaireService.getById(this.id).subscribe({
      next: (data) => this.partenaire = data,
      error: (err) => this.errorMessage = messageErreur(err, 'Partenaire introuvable')
    });
  }

  updatePartenaire(): void {
    if (!this.partenaire) {
      return;
    }
    this.loading = true;
    this.errorMessage = '';

    this.partenaireService.update(this.id, this.partenaire).subscribe({
      next: () => {
        this.loading = false;
        this.successMessage = 'Partenaire modifié avec succès !';
        setTimeout(() => this.router.navigate(['/partenaires']), 1500);
      },
      error: (err) => {
        this.loading = false;
        this.errorMessage = messageErreur(err, 'Erreur lors de la modification');
      }
    });
  }

  changerLogo(input: HTMLInputElement): void {
    const fichier = input.files?.[0];
    if (!fichier) {
      return;
    }
    this.logoEnCours = true;
    this.errorMessage = '';

    this.partenaireService.uploadLogo(this.id, fichier).subscribe({
      next: (data) => {
        this.logoEnCours = false;
        // on ne met à jour que le logo, pour garder ce qui est en cours de saisie
        if (this.partenaire) {
          this.partenaire.logo = data.logo;
        }
      },
      error: (err) => {
        this.logoEnCours = false;
        this.errorMessage = messageErreur(err, "Erreur lors de l'envoi du logo");
      }
    });
    input.value = '';
  }

  goBack(): void {
    this.router.navigate(['/partenaires']);
  }
}
