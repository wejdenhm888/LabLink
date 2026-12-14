import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { UserService } from '../../services/user.service';

// Barre du haut : bouton du menu, et à droite la photo de l'utilisateur avec son menu
@Component({
  selector: 'app-navbar',
  imports: [CommonModule, RouterLink],
  templateUrl: './navbar.component.html',
  styleUrl: './navbar.component.css',
})
export class NavbarComponent {

  // public : le HTML les utilise directement
  constructor(public authService: AuthService, public userService: UserService) {}

  // Velzon : sur grand écran on réduit le menu, sur mobile on l'ouvre par-dessus la page
  toggleMenu(): void {
    if (window.innerWidth <= 767) {
      document.body.classList.toggle('vertical-sidebar-enable');
    } else {
      const html = document.documentElement;
      const taille = html.getAttribute('data-sidebar-size') === 'lg' ? 'sm' : 'lg';
      html.setAttribute('data-sidebar-size', taille);
    }
  }

  logout(): void {
    this.userService.moi.set(null);
    this.authService.logout();
  }
}
