import { Routes } from '@angular/router';

import { LoginComponent } from './components/login/login.component';
import { RegisterComponent } from './components/register/register.component';
import { LayoutComponent } from './components/layout/layout.component';
import { DashboardComponent } from './components/dashboard/dashboard.component';
import { ListPartenaireComponent } from './components/partenaire/list-partenaire/list-partenaire.component';
import { AddPartenaireComponent } from './components/partenaire/add-partenaire/add-partenaire.component';
import { UpdatePartenaireComponent } from './components/partenaire/update-partenaire/update-partenaire.component';
import { ListProjetComponent } from './components/projet/list-projet/list-projet.component';
import { AddProjetComponent } from './components/projet/add-projet/add-projet.component';
import { UpdateProjetComponent } from './components/projet/update-projet/update-projet.component';
import { ListUserComponent } from './components/user/list-user/list-user.component';
import { ProfilComponent } from './components/profil/profil.component';

import { authGuard } from './guards/auth-guard';
import { adminGuard } from './guards/admin-guard';

export const routes: Routes = [
  // Routes publiques, sans le menu
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },

  // Toutes les pages "children" s'affichent dans le LayoutComponent (menu + barre du haut).
  // authGuard est mis une seule fois ici et protège toutes ces pages.
  {
    path: '',
    component: LayoutComponent,
    canActivate: [authGuard],
    children: [
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
      { path: 'dashboard', component: DashboardComponent },

      { path: 'partenaires', component: ListPartenaireComponent },
      { path: 'partenaires/add', component: AddPartenaireComponent },
      { path: 'partenaires/update/:id', component: UpdatePartenaireComponent, canActivate: [adminGuard] },

      { path: 'projets', component: ListProjetComponent },
      { path: 'projets/add', component: AddProjetComponent },
      { path: 'projets/update/:id', component: UpdateProjetComponent, canActivate: [adminGuard] },

      { path: 'profil', component: ProfilComponent },

      // Admin seulement
      { path: 'users', component: ListUserComponent, canActivate: [adminGuard] },
    ]
  },

  // adresse inconnue
  { path: '**', redirectTo: 'dashboard' }
];
