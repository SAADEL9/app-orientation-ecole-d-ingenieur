import { Component, inject } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { AuthService } from '../auth.service';
import { GoogleSignInButtonComponent } from '../google-sign-in-button.component';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule, RouterLink, GoogleSignInButtonComponent],
  template: `
    <div class="auth-card">
      <h2>Connexion</h2>
      <form (ngSubmit)="submit()" #f="ngForm">
        <input name="email" type="email" placeholder="Email" [(ngModel)]="email" required />
        <input name="password" type="password" placeholder="Mot de passe" [(ngModel)]="password" required />
        <button class="btn primary" type="submit" [disabled]="f.invalid || loading">Se connecter</button>
        <a class="forgot" routerLink="/forgot-password">Mot de passe oublié ?</a>
        @if (error) {
          <p class="error">{{ error }}</p>
        }
      </form>
      <div class="divider"><span>ou</span></div>
      <app-google-sign-in-button />
      <p class="switch">Pas de compte ? <a routerLink="/register">S'inscrire</a></p>
    </div>
  `,
  styles: [
    `
      .auth-card {
        max-width: 400px;
        margin: 40px auto;
        padding: 24px;
        border: 1px solid var(--line);
        border-radius: var(--radius);
        background: var(--surface);
      }
      h2 { margin-top: 0; }
      form { display: flex; flex-direction: column; gap: 12px; }
      input { padding: 10px 12px; border: 1px solid var(--line); border-radius: 10px; font: inherit; }
      .forgot { font-size: 13px; color: var(--navy); text-decoration: underline; align-self: flex-end; }
      .error { color: #b00020; font-size: 13px; margin: 6px 0 0; }
      .divider { display: flex; align-items: center; gap: 12px; margin: 18px 0; color: var(--muted); font-size: 13px; }
      .divider::before, .divider::after { content: ''; flex: 1; height: 1px; background: var(--line); }
      .switch { margin-top: 12px; font-size: 14px; text-align: center; color: var(--muted); }
      .switch a { color: var(--navy); text-decoration: underline; }
    `,
  ],
})
export class LoginComponent {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  email = '';
  password = '';
  loading = false;
  error = '';

  async submit() {
    this.loading = true;
    this.error = '';
    try {
      await firstValueFrom(this.auth.login(this.email, this.password));
      this.router.navigateByUrl(this.auth.homeUrl);
    } catch (error) {
      this.error = error instanceof HttpErrorResponse && (error.status === 0 || error.status === 502)
        ? 'Serveur inaccessible. Démarrez PostgreSQL, auth-service et API gateway.'
        : 'Identifiants invalides';
    } finally {
      this.loading = false;
    }
  }
}
