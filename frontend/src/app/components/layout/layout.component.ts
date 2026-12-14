import { Component, OnInit } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { NavbarComponent } from '../navbar/navbar.component';
import { SidebarComponent } from '../sidebar/sidebar.component';
import { UserService } from '../../services/user.service';

// Cadre commun à toutes les pages après connexion : menu à gauche, barre en haut,
// et la page demandée au milieu (router-outlet)
@Component({
  selector: 'app-layout',
  imports: [RouterOutlet, NavbarComponent, SidebarComponent],
  templateUrl: './layout.component.html',
  styleUrl: './layout.component.css',
})
export class LayoutComponent implements OnInit {

  annee = new Date().getFullYear();

  constructor(private userService: UserService) {}

  ngOnInit(): void {
    // nom et photo de l'utilisateur pour la barre du haut
    this.userService.chargerMoi().subscribe();
  }
}
