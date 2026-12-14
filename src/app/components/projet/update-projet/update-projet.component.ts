import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { ProjetRecherche } from '../../../models/projet-recherche.model';
import { ProjetRechercheService } from '../../../services/projet-recherche.service';
import { messageErreur, telechargerFichier } from '../../../utils/erreur';

@Component({
  selector: 'app-update-projet',
  imports: [CommonModule, FormsModule],
  templateUrl: './update-projet.component.html',
  styleUrl: './update-projet.component.css',
})
export class UpdateProjetComponent implements OnInit {

  id!: number;
  projet: ProjetRecherche | null = null;

  errorMessage: string = '';
  successMessage: string = '';
  loading: boolean = false;
  documentEnCours: boolean = false;

  constructor(
    private route: ActivatedRoute,
    private projetService: ProjetRechercheService,
    private router: Router
  ) {}

  ngOnInit(): void {
    // l'id vient de l'adresse : /projets/update/3 donne 3
    this.id = Number(this.route.snapshot.paramMap.get('id'));

    this.projetService.getById(this.id).subscribe({
      next: (data) => this.projet = data,
      error: (err) => this.errorMessage = messageErreur(err, 'Projet introuvable')
    });
  }

  updateProjet(): void {
    if (!this.projet) {
      return;
    }
    this.loading = true;
    this.errorMessage = '';

    this.projetService.update(this.id, this.projet).subscribe({
      next: () => {
        this.loading = false;
        this.successMessage = 'Projet modifié avec succès !';
        setTimeout(() => this.goBack(), 1500);
      },
      error: (err) => {
        this.loading = false;
        this.errorMessage = messageErreur(err, 'Erreur lors de la modification');
      }
    });
  }

  envoyerDocument(input: HTMLInputElement): void {
    const fichier = input.files?.[0];
    if (!fichier || !this.projet) {
      return;
    }
    this.documentEnCours = true;
    this.projetService.uploadDocument(this.id, fichier).subscribe({
      next: (data) => {
        this.documentEnCours = false;
        this.projet!.document = data.document;
        this.projet!.documentNom = data.documentNom;
      },
      error: (err) => {
        this.documentEnCours = false;
        this.errorMessage = messageErreur(err, "Erreur lors de l'envoi du document");
      }
    });
    input.value = '';
  }

  telechargerDocument(): void {
    this.projetService.downloadDocument(this.id).subscribe({
      next: (fichier) => telechargerFichier(fichier, this.projet?.documentNom ?? 'document'),
      error: () => this.errorMessage = 'Erreur lors du téléchargement'
    });
  }

  supprimerDocument(): void {
    if (!confirm('Supprimer le document de ce projet ?')) {
      return;
    }
    this.projetService.deleteDocument(this.id).subscribe({
      next: () => {
        this.projet!.document = undefined;
        this.projet!.documentNom = undefined;
      },
      error: (err) => this.errorMessage = messageErreur(err, 'Erreur lors de la suppression du document')
    });
  }

  goBack(): void {
    this.router.navigate(['/projets']);
  }
}
