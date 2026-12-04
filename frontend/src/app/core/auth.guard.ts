import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';

/** Wpuszcza tylko zalogowanych; pozostałych kieruje na stronę logowania z adresem powrotu. */
export const zalogowanyGuard: CanActivateFn = async (_route, state) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  const stan = await auth.zaladowany();
  return stan.uzytkownik ? true : router.createUrlTree(['/logowanie'], { queryParams: { powrot: state.url } });
};
