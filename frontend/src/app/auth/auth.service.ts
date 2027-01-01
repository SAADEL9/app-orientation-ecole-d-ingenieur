import { inject, Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { catchError, tap, throwError } from 'rxjs';
import { Page } from '../admin/admin.models';

export type Role = 'STUDENT' | 'ADMIN';

export interface User {
  id: string;
  email: string;
  name: string;
  role: Role;
  actif: boolean;
  provider?: string | null;
  createdAt?: string | null;
}

export interface UtilisateursQuery {
  recherche?: string;
  role?: Role | '';
  page?: number;
  size?: number;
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
  private utilisateur: User | null = null;

  get isAuthenticated() {
    return !!this.token;
  }
  get currentUser() {
    return this.utilisateur;
  }
  get isAdmin() {
    return this.utilisateur?.role === 'ADMIN';
  }
  get isStudent() {
    return this.utilisateur?.role === 'STUDENT';
  }
  /** Landing page after authentication: admins go straight to their workspace. */
  get homeUrl() {
    return this.isAdmin ? '/admin' : '/';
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
        this.utilisateur = u;
      })
    );
  }

  forgotPassword(email: string) {
    return this.http.post<{ message: string }>(`${this.api}/forgot-password`, { email });
  }

  resetPassword(token: string, newPassword: string) {
    return this.http.post<{ message: string }>(`${this.api}/reset-password`, { token, newPassword });
  }

  users(params: UtilisateursQuery = {}) {
    let query = new HttpParams()
      .set('page', String(params.page ?? 0))
      .set('size', String(params.size ?? 20));
    const recherche = params.recherche?.trim();
    if (recherche) {
      query = query.set('recherche', recherche);
    }
    if (params.role) {
      query = query.set('role', params.role);
    }
    return this.http.get<Page<User>>(`${this.api}/users`, { params: query, withCredentials: true });
  }

  user(id: string) {
    return this.http.get<User>(`${this.api}/users/${id}`, { withCredentials: true });
  }

  setRole(id: string, role: User['role']) {
    return this.http.patch<User>(`${this.api}/users/${id}/role`, { role }, { withCredentials: true });
  }

  setStatut(id: string, actif: boolean) {
    return this.http.patch<User>(`${this.api}/users/${id}/statut`, { actif }, { withCredentials: true });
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
    this.utilisateur = r.user;
  }

  private clear() {
    this.token = '';
    this.utilisateur = null;
  }
}
