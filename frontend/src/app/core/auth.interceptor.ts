import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { AuthService } from './auth.service';

/** Odpowiedź 401 (wygasła sesja) – przejście do strony logowania. */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const router = inject(Router);
  const auth = inject(AuthService);
  return next(req).pipe(
    catchError((err: HttpErrorResponse) => {
      if (err.status === 401 && !req.url.startsWith('/api/auth/')) {
        auth.wyczysc();
        router.navigate(['/logowanie'], { queryParams: { powrot: router.url, wygasla: 1 } });
      }
      return throwError(() => err);
    }),
  );
};
