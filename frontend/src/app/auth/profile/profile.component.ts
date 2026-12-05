import { Component, inject } from '@angular/core';
import { Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { AuthService } from '../auth.service';

@Component({
  selector: 'app-profile',
  standalone: true,
  template: `
    <div class="auth-card">
      <h2>Profil</h2>
      @if (user) {
        <p>{{ user.name }} ({{ user.email }})</p>
        <p>Rôle : {{ user.role === 'ADMIN' ? 'Administrateur' : 'Étudiant' }}</p>
      } @else {
        <p>Chargement…</p>
      }
      <button class="btn primary" (click)="logout()">Déconnexion</button>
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
    `,
  ],
})
export class ProfileComponent {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  readonly user = this.auth.currentUser;

  async logout() {
    await firstValueFrom(this.auth.logout());
    this.router.navigateByUrl('/login');
  }
}
