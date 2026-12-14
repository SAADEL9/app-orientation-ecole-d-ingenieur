import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';
import { catchError, map, of } from 'rxjs';

/** Ensures a session exists (restores it from the refresh cookie if needed) before
 *  letting the user reach a protected route. */
export const authGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (auth.isAuthenticated) {
    return true;
  }
  return auth.refresh().pipe(
    map(() => true),
    catchError(() => of(router.createUrlTree(['/login'])))
  );
};

/** Same session restore as authGuard, but only lets ADMIN users through. */
export const adminGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  const allowed = () => auth.isAdmin;

  if (allowed()) {
    return true;
  }
  if (auth.isAuthenticated) {
    return router.createUrlTree(['/']);
  }
  return auth.refresh().pipe(
    map(() => (allowed() ? true : router.createUrlTree(['/']))),
    catchError(() => of(router.createUrlTree(['/login'])))
  );
};
