import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { ProjetRecherche } from '../../../models/projet-recherche.model';
import { Partenaire } from '../../../models/partenaire.model';
import { ProjetRechercheService } from '../../../services/projet-recherche.service';
import { PartenaireService } from '../../../services/partenaire.service';
import { messageErreur } from '../../../utils/erreur';

@Component({
  selector: 'app-add-projet',
  imports: [CommonModule, FormsModule],
  templateUrl: './add-projet.component.html',
  styleUrl: './add-projet.component.css',
})
export class AddProjetComponent implements OnInit {

  projet: ProjetRecherche = {
    libelle: '',
    financement: 0,
    duree: 12,
    description: ''
  };
  partenaireId: number | null = null;
  partenaires: Partenaire[] = [];
  document: File | null = null;

  errorMessage: string = '';
  successMessage: string = '';
  loading: boolean = false;

  constructor(
    private projetService: ProjetRechercheService,
    private partenaireService: PartenaireService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.partenaireService.getAll().subscribe(data => this.partenaires = data);

    // si on vient de la liste filtrée, le partenaire est déjà choisi
    const id = this.route.snapshot.queryParamMap.get('partenaireId');
    this.partenaireId = id ? Number(id) : null;
  }

  choisirDocument(input: HTMLInputElement): void {
    this.document = input.files?.[0] ?? null;
  }

  saveProjet(): void {
    if (!this.partenaireId) {
      return;
    }
    this.loading = true;
    this.errorMessage = '';

    this.projetService.create(this.partenaireId, this.projet).subscribe({
      next: (cree) => {
        // le document s'envoie une fois le projet créé, car il faut son id
        if (this.document) {
          this.projetService.uploadDocument(cree.id!, this.document).subscribe({
            next: () => this.terminer(),
            error: (err) => {
              this.loading = false;
              this.errorMessage = 'Projet créé, mais le document a été refusé : '
                + messageErreur(err, 'erreur inconnue');
            }
          });
        } else {
          this.terminer();
        }
      },
      error: (err) => {
        this.loading = false;
        this.errorMessage = messageErreur(err, "Erreur lors de l'ajout du projet");
      }
    });
  }

  private terminer(): void {
    this.loading = false;
    this.successMessage = 'Projet ajouté avec succès !';
    setTimeout(() => this.goBack(), 1500);
  }

  goBack(): void {
    this.router.navigate(['/projets'], { queryParams: { partenaireId: this.partenaireId } });
  }
}
