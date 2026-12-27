import { Component, inject } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { AuthService } from '../auth.service';
import { GoogleSignInButtonComponent } from '../google-sign-in-button.component';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [FormsModule, RouterLink, GoogleSignInButtonComponent],
  template: `
    <div class="auth-card">
      <h2>Créer un compte</h2>
      <form (ngSubmit)="submit()" #f="ngForm">
        <input name="name" placeholder="Nom complet" [(ngModel)]="name" required />
        <input name="email" type="email" placeholder="Email" [(ngModel)]="email" required />
        <input name="password" type="password" placeholder="Mot de passe (8+)" [(ngModel)]="password" required minlength="8" maxlength="72" />
        <button class="btn primary" type="submit" [disabled]="f.invalid || loading">S'inscrire</button>
        @if (error) {
          <p class="error">{{ error }}</p>
        }
      </form>
      <div class="divider"><span>ou</span></div>
      <app-google-sign-in-button />
      <p class="switch">Déjà un compte ? <a routerLink="/login">Se connecter</a></p>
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
      .error { color: #b00020; font-size: 13px; margin: 6px 0 0; }
      .divider { display: flex; align-items: center; gap: 12px; margin: 18px 0; color: var(--muted); font-size: 13px; }
      .divider::before, .divider::after { content: ''; flex: 1; height: 1px; background: var(--line); }
      .switch { margin-top: 12px; font-size: 14px; text-align: center; color: var(--muted); }
      .switch a { color: var(--navy); text-decoration: underline; }
    `,
  ],
})
export class RegisterComponent {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  name = '';
  email = '';
  password = '';
  loading = false;
  error = '';

  async submit() {
    this.loading = true;
    this.error = '';
    try {
      await firstValueFrom(this.auth.register(this.email, this.password, this.name));
      this.router.navigateByUrl(this.auth.homeUrl);
    } catch (error) {
      this.error = this.registrationError(error);
    } finally {
      this.loading = false;
    }
  }

  private registrationError(error: unknown) {
    if (error instanceof HttpErrorResponse) {
      if (error.status === 409) return 'Cette adresse e-mail est déjà utilisée. Connectez-vous ou utilisez une autre adresse.';
      if (error.status === 400) return 'Vérifiez les champs : mot de passe de 8 à 72 caractères et adresse e-mail valide.';
      if (error.status === 0 || error.status === 502) return 'Serveur inaccessible. Démarrez PostgreSQL, auth-service et API gateway.';
    }
    return 'Impossible de créer le compte. Vérifiez que les services backend sont démarrés.';
  }
}
