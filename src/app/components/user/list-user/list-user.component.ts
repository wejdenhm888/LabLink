import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RoleLibelle, User } from '../../../models/user.model';
import { UserService } from '../../../services/user.service';
import { AuthService } from '../../../services/auth.service';
import { messageErreur } from '../../../utils/erreur';
import { PaginationComponent } from '../../pagination/pagination.component';

@Component({
  selector: 'app-list-user',
  imports: [CommonModule, PaginationComponent],
  templateUrl: './list-user.component.html',
  styleUrl: './list-user.component.css',
})
export class ListUserComponent implements OnInit {

  users: User[] = [];
  page: number = 1;
  readonly taillePage = 5;
  loading: boolean = true;
  errorMessage: string = '';

  constructor(
    public userService: UserService,
    private authService: AuthService
  ) {}

  ngOnInit(): void {
    this.loadUsers();
  }

  loadUsers(): void {
    this.userService.getAll().subscribe({
      next: (data) => {
        this.users = data;
        this.loading = false;
      },
      error: (err) => {
        this.errorMessage = messageErreur(err, 'Erreur lors du chargement des utilisateurs');
        this.loading = false;
      }
    });
  }

  get usersPage(): User[] {
    const debut = (this.page - 1) * this.taillePage;
    return this.users.slice(debut, debut + this.taillePage);
  }

  getRole(user: User): RoleLibelle | undefined {
    return user.roles?.[0]?.libelle;
  }

  // l'admin ne peut pas changer son propre rôle ni se supprimer,
  // sinon il risque de se bloquer lui-même (le backend le refuse aussi)
  isMe(user: User): boolean {
    return user.email === this.authService.getUserEmail();
  }

  changeRole(user: User, role: RoleLibelle): void {
    this.userService.changeRole(user.id!, role).subscribe({
      next: (updated) => {
        user.roles = updated.roles;
      },
      error: (err) => {
        alert(messageErreur(err, 'Erreur lors du changement de rôle'));
      }
    });
  }

  deleteUser(id: number): void {
    if (confirm('Supprimer cet utilisateur ?')) {
      this.userService.delete(id).subscribe({
        next: () => {
          this.users = this.users.filter(u => u.id !== id);
          if (this.page > 1 && this.usersPage.length === 0) {
            this.page--;
          }
        },
        error: (err) => {
          alert(messageErreur(err, 'Erreur lors de la suppression'));
        }
      });
    }
  }
}
