import { inject } from '@angular/core';
import { CanActivateFn } from '@angular/router';
import { AuthService } from './auth.service';
import { catchError, map, of } from 'rxjs';

/** Ensures a session exists (restores it from the refresh cookie if needed) before
 *  letting the user reach a protected route. */
export const authGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  if (auth.isAuthenticated) {
    return true;
  }
  return auth.refresh().pipe(
    map(() => true),
    catchError(() => of(false))
  );
};
