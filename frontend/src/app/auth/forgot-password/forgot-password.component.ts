import { Component, inject } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { AuthService } from '../auth.service';

@Component({
  selector: 'app-forgot-password',
  standalone: true,
  imports: [FormsModule, RouterLink],
  template: `
    <div class="auth-card">
      <h2>Mot de passe oublié</h2>
      @if (sent) {
        <p>Si un compte correspond à cette adresse, un e-mail de réinitialisation a été envoyé.</p>
        <p class="switch"><a routerLink="/login">Retour à la connexion</a></p>
      } @else {
        <p class="hint">Saisissez votre adresse e-mail pour recevoir un lien de réinitialisation.</p>
        <form (ngSubmit)="submit()" #f="ngForm">
          <input name="email" type="email" placeholder="Email" [(ngModel)]="email" required />
          <button class="btn primary" type="submit" [disabled]="f.invalid || loading">Envoyer le lien</button>
          @if (error) {
            <p class="error">{{ error }}</p>
          }
        </form>
        <p class="switch"><a routerLink="/login">Retour à la connexion</a></p>
      }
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
      .hint { font-size: 14px; color: var(--muted); }
      form { display: flex; flex-direction: column; gap: 12px; }
      input { padding: 10px 12px; border: 1px solid var(--line); border-radius: 10px; font: inherit; }
      .error { color: #b00020; font-size: 13px; margin: 6px 0 0; }
      .switch { margin-top: 12px; font-size: 14px; text-align: center; color: var(--muted); }
      .switch a { color: var(--navy); text-decoration: underline; }
    `,
  ],
})
export class ForgotPasswordComponent {
  private readonly auth = inject(AuthService);
  email = '';
  loading = false;
  sent = false;
  error = '';

  async submit() {
    this.loading = true;
    this.error = '';
    try {
      await firstValueFrom(this.auth.forgotPassword(this.email));
      this.sent = true;
    } catch (error) {
      this.error = error instanceof HttpErrorResponse && error.status === 400
        ? 'Adresse e-mail invalide.'
        : 'Serveur inaccessible. Réessayez plus tard.';
    } finally {
      this.loading = false;
    }
  }
}
