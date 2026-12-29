import { Component, inject } from '@angular/core';
import { Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { fr } from '../../i18n/fr';
import { AuthService } from '../auth.service';

@Component({
  selector: 'app-profile',
  standalone: true,
  template: `
    <section class="account-page container">
      <header class="page-head">
        <h1>{{ text.profile.title }}</h1>
        <p>Informations de votre compte administrateur.</p>
      </header>

      @if (user) {
        <article class="account-card">
          <div class="identity">
            <span class="avatar" aria-hidden="true">{{ initiales }}</span>
            <div class="identity-text">
              <h2>{{ user.name || '—' }}</h2>
              <p>{{ user.email }}</p>
            </div>
            <button class="btn primary" (click)="logout()">Déconnexion</button>
          </div>
        </article>
      } @else {
        <div class="account-card">
          <p role="status">Chargement…</p>
        </div>
      }
    </section>
  `,
  styles: [
    `
      .account-page { max-width: 960px; margin: 32px auto 48px; }
      .page-head { margin-bottom: 22px; }
      h1 { margin: 0 0 8px; font-size: clamp(24px, 3vw, 30px); letter-spacing: -.02em; }
      .page-head p { margin: 0; color: var(--muted); line-height: 1.6; }
      .account-card { background: var(--surface); border: 1px solid var(--line); border-radius: 18px; padding: clamp(20px, 3vw, 28px); box-shadow: 0 18px 40px -34px rgba(14,31,77,.45); }
      .identity { display: flex; align-items: center; gap: 14px; flex-wrap: wrap; }
      .avatar { width: 52px; height: 52px; flex: 0 0 auto; border-radius: 50%; display: grid; place-items: center; background: linear-gradient(135deg, var(--navy), var(--teal)); color: #fff; font-size: 18px; font-weight: 800; letter-spacing: .02em; }
      .identity-text { min-width: 0; flex: 1; }
      .identity h2 { margin: 0; font-size: 19px; letter-spacing: -.01em; }
      .identity p { margin: 3px 0 0; color: var(--muted); font-size: 13px; overflow-wrap: anywhere; }
    `,
  ],
})
export class ProfileComponent {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  readonly text = fr;
  readonly user = this.auth.currentUser;

  get initiales() {
    return (this.user?.name ?? '')
      .split(/\s+/)
      .filter(Boolean)
      .slice(0, 2)
      .map((part) => part[0]!.toUpperCase())
      .join('') || '?';
  }

  async logout() {
    await firstValueFrom(this.auth.logout());
    this.router.navigateByUrl('/login');
  }
}
