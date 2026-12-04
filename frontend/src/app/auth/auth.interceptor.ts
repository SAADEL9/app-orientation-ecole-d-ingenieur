import { inject } from '@angular/core';
import { HttpInterceptorFn } from '@angular/common/http';
import { AuthService } from './auth.service';

/** Attaches the bearer token to /api requests and sends cookies so the httpOnly
 *  refresh token round-trips through the dev proxy to the gateway. */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const token = auth.getToken();
  const isApi = req.url.startsWith('/api');
  let headers = req.headers;
  if (token && isApi) {
    headers = headers.set('Authorization', `Bearer ${token}`);
  }
  return next(req.clone({ headers, withCredentials: isApi }));
};
