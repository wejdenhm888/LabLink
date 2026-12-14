import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { ProjetRecherche } from '../../../models/projet-recherche.model';
import { Partenaire } from '../../../models/partenaire.model';
import { ProjetRechercheService } from '../../../services/projet-recherche.service';
import { PartenaireService } from '../../../services/partenaire.service';
import { AuthService } from '../../../services/auth.service';
import { messageErreur, telechargerFichier } from '../../../utils/erreur';
import { PaginationComponent } from '../../pagination/pagination.component';

@Component({
  selector: 'app-list-projet',
  imports: [CommonModule, FormsModule, RouterLink, PaginationComponent],
  templateUrl: './list-projet.component.html',
  styleUrl: './list-projet.component.css',
})
export class ListProjetComponent implements OnInit {

  projets: ProjetRecherche[] = [];
  partenaires: Partenaire[] = [];
  partenaireId: number | null = null;   // filtre BF8, null = tous les projets
  page: number = 1;
  readonly taillePage = 5;
  loading: boolean = true;
  errorMessage: string = '';

  constructor(
    private projetService: ProjetRechercheService,
    private partenaireService: PartenaireService,
    private authService: AuthService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.partenaireService.getAll().subscribe(data => this.partenaires = data);

    // le filtre est dans l'adresse : /projets?partenaireId=3
    // (c'est ce qu'envoie le bouton "Projets" de la liste des partenaires)
    this.route.queryParamMap.subscribe(params => {
      const id = params.get('partenaireId');
      this.partenaireId = id ? Number(id) : null;
      this.loadProjets();
    });
  }

  // seulement les projets de la page en cours (5 par page)
  get projetsPage(): ProjetRecherche[] {
    const debut = (this.page - 1) * this.taillePage;
    return this.projets.slice(debut, debut + this.taillePage);
  }

  loadProjets(): void {
    this.loading = true;
    this.errorMessage = '';
    this.page = 1;
    const requete = this.partenaireId
      ? this.projetService.getByPartenaire(this.partenaireId)
      : this.projetService.getAll();

    requete.subscribe({
      next: (data) => {
        this.projets = data;
        this.loading = false;
      },
      error: (err) => {
        this.errorMessage = messageErreur(err, 'Erreur lors du chargement des projets');
        this.loading = false;
      }
    });
  }

  // on change l'adresse, et queryParamMap recharge la liste tout seul
  filtrer(): void {
    this.router.navigate(['/projets'], {
      queryParams: { partenaireId: this.partenaireId }
    });
  }

  isAdmin(): boolean {
    return this.authService.isAdmin();
  }

  deleteProjet(id: number): void {
    if (confirm('Supprimer ce projet ?')) {
      this.projetService.delete(id).subscribe({
        next: () => {
          this.projets = this.projets.filter(p => p.id !== id);
          if (this.page > 1 && this.projetsPage.length === 0) {
            this.page--;
          }
        },
        error: (err) => alert(messageErreur(err, 'Erreur lors de la suppression'))
      });
    }
  }

  envoyerDocument(projet: ProjetRecherche, input: HTMLInputElement): void {
    const fichier = input.files?.[0];
    if (!fichier) {
      return;
    }
    this.projetService.uploadDocument(projet.id!, fichier).subscribe({
      next: (data) => {
        projet.document = data.document;
        projet.documentNom = data.documentNom;
      },
      error: (err) => alert(messageErreur(err, "Erreur lors de l'envoi du document"))
    });
    input.value = '';
  }

  telechargerDocument(projet: ProjetRecherche): void {
    this.projetService.downloadDocument(projet.id!).subscribe({
      next: (fichier) => telechargerFichier(fichier, projet.documentNom ?? 'document'),
      error: () => alert('Erreur lors du téléchargement')
    });
  }

  supprimerDocument(projet: ProjetRecherche): void {
    if (confirm('Supprimer le document de ce projet ?')) {
      this.projetService.deleteDocument(projet.id!).subscribe({
        next: () => {
          projet.document = undefined;
          projet.documentNom = undefined;
        },
        error: (err) => alert(messageErreur(err, 'Erreur lors de la suppression du document'))
      });
    }
  }
}
