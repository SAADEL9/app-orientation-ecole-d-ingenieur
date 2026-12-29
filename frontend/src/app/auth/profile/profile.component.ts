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
          </div>
          <dl class="account-grid">
            <div>
              <dt>{{ text.profile.fields.role }}</dt>
              <dd>{{ roleLibelle }}</dd>
            </div>
            <div>
              <dt>{{ text.profile.fields.provider }}</dt>
              <dd>{{ fournisseurLibelle }}</dd>
            </div>
            <div>
              <dt>{{ text.profile.fields.createdAt }}</dt>
              <dd>{{ membreDepuis }}</dd>
            </div>
            <div>
              <dt>{{ text.profile.fields.statut }}</dt>
              <dd class="statut" [class.actif]="user.actif">{{ statutLibelle }}</dd>
            </div>
          </dl>
        </article>
        <div class="actions">
          <button class="btn primary" (click)="logout()">Déconnexion</button>
        </div>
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
      .identity { display: flex; align-items: center; gap: 16px; padding-bottom: 20px; border-bottom: 1px solid var(--line); }
      .avatar { width: 64px; height: 64px; flex: 0 0 auto; border-radius: 50%; display: grid; place-items: center; background: linear-gradient(135deg, var(--navy), var(--teal)); color: #fff; font-size: 22px; font-weight: 800; letter-spacing: .02em; }
      .identity-text { min-width: 0; }
      .identity h2 { margin: 0; font-size: 22px; letter-spacing: -.01em; }
      .identity p { margin: 4px 0 0; color: var(--muted); font-size: 14px; overflow-wrap: anywhere; }
      .account-grid { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 12px; margin: 18px 0 0; }
      .account-grid div { padding: 12px 14px; border-radius: 12px; background: #f7f9fe; border: 1px solid #edf1fb; }
      dt { color: var(--muted); font-size: 11px; font-weight: 700; text-transform: uppercase; letter-spacing: .06em; margin-bottom: 5px; }
      dd { margin: 0; font-size: 15px; font-weight: 600; overflow-wrap: anywhere; }
      .statut { color: #a01818; }
      .statut.actif { color: #136a3e; }
      .actions { margin-top: 18px; display: flex; justify-content: flex-end; }
      @media (max-width: 800px) {
        .account-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); }
      }
      @media (max-width: 460px) {
        .account-grid { grid-template-columns: 1fr; }
        .identity { flex-direction: column; align-items: flex-start; }
      }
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
  get roleLibelle() {
    return this.user?.role === 'ADMIN' ? this.text.profile.roles.admin : this.text.profile.roles.student;
  }
  get fournisseurLibelle() {
    const provider = this.user?.provider?.toUpperCase();
    if (!provider || provider === 'LOCAL') return this.text.profile.providers.local;
    if (provider === 'GOOGLE') return this.text.profile.providers.google;
    return provider;
  }
  get membreDepuis() {
    const iso = this.user?.createdAt;
    if (!iso) return '—';
    const date = new Date(iso);
    if (Number.isNaN(date.getTime())) return '—';
    return date.toLocaleDateString('fr-FR', { day: 'numeric', month: 'long', year: 'numeric', timeZone: 'UTC' });
  }
  get statutLibelle() {
    if (!this.user) return '—';
    return this.user.actif ? this.text.profile.status.actif : this.text.profile.status.inactif;
  }

  async logout() {
    await firstValueFrom(this.auth.logout());
    this.router.navigateByUrl('/login');
  }
}
