import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';

// Composant réutilisable : <app-pagination [total]="..." [taille]="5" [page]="page" (pageChange)="page = $event">
// Il ne découpe pas la liste lui-même, il affiche les boutons et dit au parent quelle page afficher.
@Component({
  selector: 'app-pagination',
  imports: [CommonModule],
  templateUrl: './pagination.component.html',
  styleUrl: './pagination.component.css',
})
export class PaginationComponent {

  // @Input : valeurs données par la page parente
  @Input() total = 0;
  @Input() taille = 5;
  @Input() page = 1;

  // @Output : prévient la page parente quand on clique sur une autre page
  @Output() pageChange = new EventEmitter<number>();

  get nbPages(): number {
    return Math.max(1, Math.ceil(this.total / this.taille));
  }

  get pages(): number[] {
    return Array.from({ length: this.nbPages }, (_, i) => i + 1);
  }

  get debut(): number {
    return this.total === 0 ? 0 : (this.page - 1) * this.taille + 1;
  }

  get fin(): number {
    return Math.min(this.page * this.taille, this.total);
  }

  aller(page: number): void {
    if (page >= 1 && page <= this.nbPages && page !== this.page) {
      this.pageChange.emit(page);
    }
  }
}
