import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { ImportResultat, Partenaire } from '../../../models/partenaire.model';
import { PartenaireService } from '../../../services/partenaire.service';
import { AuthService } from '../../../services/auth.service';
import { messageErreur, telechargerFichier } from '../../../utils/erreur';
import { PaginationComponent } from '../../pagination/pagination.component';

@Component({
  selector: 'app-list-partenaire',
  imports: [CommonModule, FormsModule, RouterLink, PaginationComponent],
  templateUrl: './list-partenaire.component.html',
  styleUrl: './list-partenaire.component.css',
})
export class ListPartenaireComponent implements OnInit {

  partenaires: Partenaire[] = [];
  recherche: string = '';
  page: number = 1;
  readonly taillePage = 5;
  loading: boolean = true;
  errorMessage: string = '';

  importEnCours: boolean = false;
  resultatImport: ImportResultat | null = null;

  constructor(
    public partenaireService: PartenaireService,
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadPartenaires();
  }

  loadPartenaires(): void {
    this.partenaireService.getAll().subscribe({
      next: (data) => {
        this.partenaires = data;
        this.loading = false;
      },
      error: (err) => {
        this.errorMessage = messageErreur(err, 'Erreur lors du chargement des partenaires');
        this.loading = false;
      }
    });
  }

  // la liste affichée suit ce qu'on tape dans la barre de recherche
  get partenairesFiltres(): Partenaire[] {
    const texte = this.recherche.toLowerCase().trim();
    return this.partenaires.filter(p =>
      p.nom.toLowerCase().includes(texte) || p.email.toLowerCase().includes(texte)
    );
  }

  // seulement les partenaires de la page en cours (5 par page)
  get partenairesPage(): Partenaire[] {
    const debut = (this.page - 1) * this.taillePage;
    return this.partenairesFiltres.slice(debut, debut + this.taillePage);
  }

  isAdmin(): boolean {
    return this.authService.isAdmin();
  }

  deletePartenaire(id: number): void {
    if (confirm('Supprimer ce partenaire et tous ses projets ?')) {
      this.partenaireService.delete(id).subscribe({
        next: () => {
          // on l'enlève de la liste sans tout recharger
          this.partenaires = this.partenaires.filter(p => p.id !== id);
          // si la page est devenue vide, on revient à la précédente
          if (this.page > 1 && this.partenairesPage.length === 0) {
            this.page--;
          }
        },
        error: (err) => {
          alert(messageErreur(err, 'Erreur lors de la suppression'));
        }
      });
    }
  }

  goToUpdate(id: number): void {
    this.router.navigate(['/partenaires/update', id]);
  }

  importer(input: HTMLInputElement): void {
    const fichier = input.files?.[0];
    if (!fichier) {
      return;
    }
    this.importEnCours = true;
    this.resultatImport = null;

    this.partenaireService.importCsv(fichier).subscribe({
      next: (resultat) => {
        this.importEnCours = false;
        this.resultatImport = resultat;
        this.loadPartenaires();
      },
      error: (err) => {
        this.importEnCours = false;
        alert(messageErreur(err, "Erreur lors de l'import"));
      }
    });
    // permet de choisir à nouveau le même fichier
    input.value = '';
  }

  // fichier d'exemple à remplir dans Excel
  telechargerModele(): void {
    const contenu = 'nom;tel;email;adresse\nISET Sfax;74123456;contact@iset.tn;Route Matar, Sfax\n';
    // ﻿ : indique à Excel que le fichier est en UTF-8 (sinon les accents s'affichent mal)
    telechargerFichier(new Blob(['﻿' + contenu], { type: 'text/csv' }), 'modele-partenaires.csv');
  }
}
