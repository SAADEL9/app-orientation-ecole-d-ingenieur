import { Component, signal, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../auth/auth.service';
import { fr } from '../i18n/fr';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [RouterLink, RouterLinkActive],
  template: `
    <header class="nav">
      <div class="container bar">
        <a routerLink="/" class="logo" aria-label="Masari – accueil">
          <svg viewBox="0 0 48 40" width="38" height="32" aria-hidden="true">
            <path d="M24 2 3 12l21 10 21-10L24 2Z" fill="#0e1f4d"/>
            <path d="M11 19v9c0 3.5 6 7 13 7s13-3.5 13-7v-9l-13 6-13-6Z" fill="#1b7f9e"/>
            <path d="M42 14v12" stroke="#0e1f4d" stroke-width="2.4" stroke-linecap="round"/>
          </svg>
          <span>Masari</span>
        </a>

        <nav class="links" [class.open]="open()" aria-label="Navigation principale" (click)="open.set(false)">
          <a routerLink="/catalogue/ecoles" routerLinkActive="active">Écoles</a>
          <a routerLink="/catalogue/filieres" routerLinkActive="active">Filières</a>
          <a routerLink="/coach" routerLinkActive="active">Coach IA</a>
          @if (isAuthenticated && !isAdmin) {
            <a routerLink="/questionnaire" routerLinkActive="active">Questionnaire d’orientation</a>
            <a routerLink="/recommandations" routerLinkActive="active">Mes recommandations</a>
          }
          @if (isAdmin) {
            <a routerLink="/admin" routerLinkActive="active">Admin</a>
          }
          <div class="mobile-actions">
            @if (isAuthenticated) {
              <a class="user-chip" [routerLink]="espaceLien" [attr.aria-label]="text.nav.profile" [attr.title]="text.nav.profile">
                <span class="avatar" aria-hidden="true">{{ initials }}</span>
                <span class="user-name">{{ userName }}</span>
              </a>
              <button class="btn ghost small" (click)="logout()">Déconnexion</button>
            } @else {
              <a class="btn ghost small" routerLink="/login">Connexion</a>
              <a class="btn primary small" routerLink="/register">Commencer</a>
            }
          </div>
        </nav>

        <div class="actions">
          @if (isAuthenticated) {
            <a class="user" [routerLink]="espaceLien" [attr.aria-label]="text.nav.profile" [attr.title]="text.nav.profile">
              <span class="avatar" aria-hidden="true">{{ initials }}</span>
              <span class="user-name">{{ userName }}</span>
            </a>
            <button class="btn ghost small" (click)="logout()">Déconnexion</button>
          } @else {
            <a class="login" routerLink="/login">Connexion</a>
            <a class="btn primary small" routerLink="/register">
              Commencer
              <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M5 12h14m-6-6 6 6-6 6" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"/></svg>
            </a>
          }
        </div>

        <button class="burger" type="button" (click)="open.set(!open())"
                [attr.aria-expanded]="open()" aria-label="Ouvrir le menu">
          <span></span><span></span><span></span>
        </button>
      </div>
    </header>
  `,
  styles: [
    `
    .nav {
      position: sticky; top: 0; z-index: 20;
      background: rgba(255,255,255,.82);
      backdrop-filter: saturate(160%) blur(14px);
      border-bottom: 1px solid rgba(227,233,246,.9);
      box-shadow: 0 12px 32px -26px rgba(14,31,77,.5);
    }
    .bar { display: flex; align-items: center; gap: 24px; height: 76px; }
    .logo { display: flex; align-items: center; gap: 10px; font-weight: 800; font-size: 22px; letter-spacing: -.02em; color: var(--navy);
      svg { transition: transform .2s; }
      &:hover svg { transform: translateY(-1px) rotate(-2deg); } }
    .links { display: flex; align-items: center; gap: 4px; margin-left: 16px; font-size: 14px; font-weight: 600;
      > a { padding: 9px 14px; border-radius: 999px; color: var(--muted); transition: color .2s, background .2s; }
      > a:hover { color: var(--navy); background: rgba(27,127,158,.08); }
      > a.active { color: var(--teal-dark); background: var(--mint); } }
    .mobile-actions { display: none; gap: 10px; align-items: center; }
    .actions { margin-left: auto; display: flex; align-items: center; gap: 12px; }
    .login { padding: 9px 14px; border-radius: 999px; font-weight: 600; font-size: 14px; color: var(--navy); transition: background .2s;
      &:hover { background: rgba(14,31,77,.06); } }
    .user { display: inline-flex; align-items: center; gap: 9px; padding: 4px 12px 4px 4px; border: 1px solid var(--line); border-radius: 999px; background: #fff; transition: border-color .2s, box-shadow .2s;
      &:hover { border-color: rgba(27,127,158,.45); box-shadow: 0 10px 20px -16px rgba(14,31,77,.6); } }
    .user-chip { display: inline-flex; align-items: center; gap: 9px; }
    .avatar { width: 32px; height: 32px; border-radius: 50%; display: grid; place-items: center; background: linear-gradient(135deg, var(--navy), var(--teal)); color: #fff; font-size: 12px; font-weight: 800; letter-spacing: .02em; }
    .user-name { font-size: 13px; font-weight: 700; color: var(--navy); max-width: 130px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
    .small { padding: 10px 18px; font-size: 14px; border-radius: 999px; }
    .btn.primary.small { box-shadow: 0 14px 26px -16px rgba(14,31,77,.7); }
    .burger { display: none; margin-left: auto; width: 44px; height: 44px; border: 1px solid var(--line); border-radius: 12px; background: #fff; flex-direction: column; justify-content: center; gap: 5px; padding: 0 11px; transition: border-color .2s;
      span { display: block; height: 2px; border-radius: 2px; background: var(--navy); transition: transform .2s, opacity .2s; }
      &:hover { border-color: rgba(27,127,158,.45); }
      &[aria-expanded="true"] {
        span:nth-child(1) { transform: translateY(7px) rotate(45deg); }
        span:nth-child(2) { opacity: 0; }
        span:nth-child(3) { transform: translateY(-7px) rotate(-45deg); }
      } }

    @media (max-width: 960px) {
      .user-name { display: none; }
      .user { padding: 4px; }
    }
    @media (max-width: 820px) {
      .actions { display: none; }
      .burger { display: flex; }
      .links { display: none; position: absolute; top: 76px; left: 0; right: 0; flex-direction: column; align-items: stretch; gap: 4px; margin: 0; padding: 12px 20px 20px; background: #fff; border-bottom: 1px solid var(--line); box-shadow: 0 24px 40px -20px rgba(14,31,77,.25);
        &.open { display: flex; }
        > a { padding: 12px 14px; border-radius: 12px; font-size: 15px; color: var(--navy); }
        .mobile-actions { display: flex; margin-top: 10px; padding-top: 14px; border-top: 1px solid var(--line); .btn { flex: 1; justify-content: center; } }
        .mobile-actions .user-chip { padding: 4px 12px 4px 4px; border: 1px solid var(--line); border-radius: 999px; background: #fff; }
        .mobile-actions .user-name { display: inline; } }
    }
  `],
})
export class NavbarComponent {
  open = signal(false);
  readonly text = fr;
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  get isAuthenticated() {
    return this.auth.isAuthenticated;
  }
  get isAdmin() {
    return this.auth.isAdmin;
  }
  get userName() {
    return this.auth.currentUser?.name ?? '';
  }
  get initials() {
    return this.userName.split(/\s+/).filter(Boolean).slice(0, 2).map((part) => part[0]!.toUpperCase()).join('');
  }
  /** Student profile for students, account profile for admins. */
  get espaceLien() {
    return this.isAdmin ? '/profile' : '/mon-profil';
  }

  logout() {
    this.auth.logout().subscribe(() => this.router.navigateByUrl('/'));
  }
}
