import { Component, inject } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { AuthService } from '../auth.service';

@Component({
  selector: 'app-reset-password',
  standalone: true,
  imports: [FormsModule, RouterLink],
  template: `
    <div class="auth-card">
      <h2>Nouveau mot de passe</h2>
      @if (!token) {
        <p class="error">Lien invalide ou expiré.</p>
        <p class="switch"><a routerLink="/forgot-password">Demander un nouveau lien</a></p>
      } @else if (done) {
        <p>Votre mot de passe a été réinitialisé.</p>
        <p class="switch"><a routerLink="/login">Se connecter</a></p>
      } @else {
        <form (ngSubmit)="submit()" #f="ngForm">
          <input name="password" type="password" placeholder="Nouveau mot de passe (8+)" [(ngModel)]="password" required minlength="8" maxlength="72" />
          <button class="btn primary" type="submit" [disabled]="f.invalid || loading">Réinitialiser</button>
          @if (error) {
            <p class="error">{{ error }}</p>
          }
        </form>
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
      form { display: flex; flex-direction: column; gap: 12px; }
      input { padding: 10px 12px; border: 1px solid var(--line); border-radius: 10px; font: inherit; }
      .error { color: #b00020; font-size: 13px; margin: 6px 0 0; }
      .switch { margin-top: 12px; font-size: 14px; text-align: center; color: var(--muted); }
      .switch a { color: var(--navy); text-decoration: underline; }
    `,
  ],
})
export class ResetPasswordComponent {
  private readonly auth = inject(AuthService);
  readonly token = inject(ActivatedRoute).snapshot.queryParamMap.get('token') ?? '';
  password = '';
  loading = false;
  done = false;
  error = '';

  async submit() {
    this.loading = true;
    this.error = '';
    try {
      await firstValueFrom(this.auth.resetPassword(this.token, this.password));
      this.done = true;
    } catch (error) {
      this.error = error instanceof HttpErrorResponse && error.status === 400
        ? 'Lien invalide ou expiré.'
        : 'Serveur inaccessible. Réessayez plus tard.';
    } finally {
      this.loading = false;
    }
  }
}
