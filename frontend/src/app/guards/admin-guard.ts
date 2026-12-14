import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

export const adminGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);

  // le rôle reste dans localStorage même si le token a expiré, donc on vérifie les deux
  if (!authService.isLoggedIn()) {
    return router.createUrlTree(['/login']);
  }
  if (authService.isAdmin()) {
    return true;
  }
  return router.createUrlTree(['/dashboard']);
};
