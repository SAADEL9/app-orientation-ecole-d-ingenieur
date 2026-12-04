import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { catchError, tap, throwError } from 'rxjs';

export interface User {
  id: string;
  email: string;
  name: string;
  role: string;
}
export interface AuthResponse {
  accessToken: string;
  user: User;
}
export interface GoogleConfig {
  clientId: string;
  enabled: boolean;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly api = '/api/auth';
  private token = '';
  private user: User | null = null;

  get isAuthenticated() {
    return !!this.token;
  }
  get currentUser() {
    return this.user;
  }

  login(email: string, password: string) {
    return this.http
      .post<AuthResponse>(`${this.api}/login`, { email, password }, { withCredentials: true })
      .pipe(tap((r) => this.set(r)));
  }

  register(email: string, password: string, name: string) {
    return this.http
      .post<AuthResponse>(`${this.api}/register`, { email, password, name }, { withCredentials: true })
      .pipe(tap((r) => this.set(r)));
  }

  googleConfig() {
    return this.http.get<GoogleConfig>(`${this.api}/config`);
  }

  googleSignIn(idToken: string) {
    return this.http
      .post<AuthResponse>(`${this.api}/google`, { idToken }, { withCredentials: true })
      .pipe(tap((r) => this.set(r)));
  }

  /** Restore the access token from the httpOnly refresh cookie (called on app init). */
  refresh() {
    return this.http
      .post<AuthResponse>(`${this.api}/refresh`, null, { withCredentials: true })
      .pipe(
        tap((r) => this.set(r)),
        catchError(() => {
          this.clear();
          return throwError(() => new Error('no session'));
        })
      );
  }

  me() {
    return this.http.get<User>(`${this.api}/me`, { withCredentials: true }).pipe(
      tap((u) => {
        this.user = u;
      })
    );
  }

  logout() {
    this.clear();
    return this.http.post(`${this.api}/logout`, null, { withCredentials: true });
  }

  getToken() {
    return this.token;
  }

  private set(r: AuthResponse) {
    this.token = r.accessToken;
    this.user = r.user;
  }

  private clear() {
    this.token = '';
    this.user = null;
  }
}
