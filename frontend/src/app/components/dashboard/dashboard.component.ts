import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { PartenaireService } from '../../services/partenaire.service';
import { ProjetRechercheService } from '../../services/projet-recherche.service';
import { UserService } from '../../services/user.service';
import { ProjetRecherche } from '../../models/projet-recherche.model';
import { messageErreur } from '../../utils/erreur';

@Component({
  selector: 'app-dashboard',
  imports: [CommonModule, RouterLink],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.css',
})
export class DashboardComponent implements OnInit {

  nbPartenaires = 0;
  nbProjets = 0;
  financementTotal = 0;
  derniersProjets: ProjetRecherche[] = [];
  financementParPartenaire: { nom: string; total: number; nbProjets: number; largeur: number }[] = [];
  loading = true;
  errorMessage = '';

  constructor(
    private partenaireService: PartenaireService,
    private projetService: ProjetRechercheService,
    public userService: UserService
  ) {}

  ngOnInit(): void {
    // forkJoin attend que les deux requêtes soient terminées
    forkJoin({
      partenaires: this.partenaireService.getAll(),
      projets: this.projetService.getAll()
    }).subscribe({
      next: ({ partenaires, projets }) => {
        this.nbPartenaires = partenaires.length;
        this.nbProjets = projets.length;
        this.financementTotal = projets.reduce((total, p) => total + (p.financement ?? 0), 0);
        // les 5 projets les plus récents (id le plus grand)
        this.derniersProjets = [...projets].sort((a, b) => (b.id ?? 0) - (a.id ?? 0)).slice(0, 5);
        this.financementParPartenaire = this.calculerGraphique(projets);
        this.loading = false;
      },
      error: (err) => {
        this.errorMessage = messageErreur(err, 'Erreur lors du chargement du tableau de bord');
        this.loading = false;
      }
    });
  }

  // additionne le financement des projets de chaque partenaire, du plus grand au plus petit
  private calculerGraphique(projets: ProjetRecherche[]) {
    const parNom = new Map<string, { total: number; nbProjets: number }>();
    for (const p of projets) {
      const nom = p.partenaire?.nom ?? 'Sans partenaire';
      const ligne = parNom.get(nom) ?? { total: 0, nbProjets: 0 };
      ligne.total += p.financement ?? 0;
      ligne.nbProjets++;
      parNom.set(nom, ligne);
    }

    let lignes = [...parNom.entries()]
      .map(([nom, v]) => ({ nom, ...v }))
      .sort((a, b) => b.total - a.total);

    // au-delà de 8 barres le graphique devient illisible : le reste est regroupé dans "Autres"
    if (lignes.length > 8) {
      const autres = lignes.slice(7);
      lignes = [...lignes.slice(0, 7), {
        nom: `Autres (${autres.length})`,
        total: autres.reduce((s, l) => s + l.total, 0),
        nbProjets: autres.reduce((s, l) => s + l.nbProjets, 0)
      }];
    }

    // la plus grande barre prend toute la largeur, les autres sont proportionnelles
    const max = Math.max(...lignes.map(l => l.total), 1);
    return lignes.map(l => ({ ...l, largeur: (l.total / max) * 100 }));
  }
}
