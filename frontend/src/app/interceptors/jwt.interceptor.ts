import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { AuthService } from '../services/auth.service';
import { API_URL } from '../api.config';

export const jwtInterceptor: HttpInterceptorFn = (request, next) => {
  const authService = inject(AuthService);
  const token = authService.getToken();

  // on n'envoie le token qu'à notre API
  if (token && request.url.startsWith(API_URL)) {
    request = request.clone({
      setHeaders: {
        Authorization: `Bearer ${token}`
      }
    });
  }

  return next(request).pipe(
    catchError((error: HttpErrorResponse) => {
      // 401 : la session n'est plus valide, on déconnecte (sauf au login, où 401 veut dire mauvais mot de passe)
      if (error.status === 401 && !request.url.includes('/auth/')) {
        authService.logout();
      }
      return throwError(() => error);
    })
  );
};
