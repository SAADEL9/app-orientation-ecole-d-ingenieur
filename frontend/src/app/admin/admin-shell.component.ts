import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-admin-shell',
  standalone: true,
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  template: `
    <section class="admin-layout">
      <aside class="admin-side">
        <div class="brand">
          <span class="brand-mark" aria-hidden="true">M</span>
          <div>
            <p class="eyebrow">Masari</p>
            <h1>Administration</h1>
          </div>
        </div>

        <nav class="admin-nav" aria-label="Administration">
          <p class="nav-label">Pilotage</p>
          <a class="nav-link" routerLink="/admin/statistiques" routerLinkActive="active">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
              <path d="M3 3v18h18" /><path d="m7 15 4-4 3 3 5-7" />
            </svg>
            Statistiques
          </a>

          <p class="nav-label">Gestion</p>
          <a class="nav-link" routerLink="/admin/utilisateurs" routerLinkActive="active">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
              <path d="M16 20v-1.5a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4V20" /><circle cx="9" cy="7" r="3.2" />
              <path d="M22 20v-1.5a4 4 0 0 0-3-3.87" /><path d="M16.5 4.1a3.2 3.2 0 0 1 0 5.8" />
            </svg>
            Utilisateurs
          </a>
          <a class="nav-link" routerLink="/admin/catalogue" routerLinkActive="active">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
              <path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20" />
              <path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2Z" />
            </svg>
            Catalogue
          </a>
          @if (catalogueActif) {
            <nav class="admin-subtabs" aria-label="Catalogue">
              <a routerLink="/admin/catalogue/ecoles" routerLinkActive="active">Écoles</a>
              <a routerLink="/admin/catalogue/filieres" routerLinkActive="active">Filières</a>
            </nav>
          }

          <p class="nav-label">Contenus</p>
          <a class="nav-link" routerLink="/admin/documents" routerLinkActive="active">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
              <path d="M12 16V4" /><path d="m7 9 5-5 5 5" /><path d="M4 16v3a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2v-3" />
            </svg>
            Documents RAG
          </a>
        </nav>

        <a class="side-retour" routerLink="/">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
            <path d="M19 12H5" /><path d="m12 19-7-7 7-7" />
          </svg>
          Retour au site
        </a>
      </aside>

      <div class="admin-main">
        <header class="admin-top">
          <div>
            <p class="eyebrow">Espace administration</p>
            <p class="admin-crumb">Administration <span aria-hidden="true">/</span> {{ titrePage }}</p>
          </div>
          <span class="admin-badge">Accès administrateur</span>
        </header>

        <div class="admin-content">
          <router-outlet />
        </div>
      </div>
    </section>
  `,
  styles: [
    `
      :host { display: block; }
      .admin-layout { display: grid; grid-template-columns: 264px minmax(0, 1fr); min-height: 100vh; background: var(--bg); }
      .admin-side {
        position: sticky; top: 0; height: 100vh; overflow-y: auto; display: flex; flex-direction: column; gap: 16px;
        padding: 24px 16px 18px; color: #fff;
        background: linear-gradient(180deg, #0e1f4d 0%, #12285c 100%);
        box-shadow: 12px 0 40px -32px rgba(14, 31, 77, .8);
      }
      .brand { display: flex; align-items: center; gap: 10px; padding: 0 8px 16px; border-bottom: 1px solid rgba(255, 255, 255, .1); }
      .brand-mark {
        width: 38px; height: 38px; border-radius: 11px; display: grid; place-items: center; flex: none;
        background: linear-gradient(135deg, #1b7f9e, #38b2c9); color: #fff; font-weight: 800; font-size: 18px;
      }
      .eyebrow { margin: 0 0 2px; color: #7fd3e8; font-size: 10.5px; font-weight: 700; letter-spacing: .1em; text-transform: uppercase; }
      h1 { margin: 0; font-size: 18px; letter-spacing: -.01em; color: #fff; }
      .admin-nav { display: flex; flex-direction: column; gap: 2px; }
      .nav-label { margin: 12px 10px 6px; color: rgba(255, 255, 255, .42); font-size: 10.5px; font-weight: 700; letter-spacing: .12em; text-transform: uppercase; }
      .nav-link {
        display: flex; align-items: center; gap: 10px; padding: 10px 11px; border-radius: 10px;
        color: rgba(255, 255, 255, .74); font-size: 13.5px; font-weight: 600; transition: background .2s, color .2s;
      }
      .nav-link svg { width: 18px; height: 18px; flex: none; opacity: .82; }
      .nav-link:hover { color: #fff; background: rgba(255, 255, 255, .07); }
      .nav-link.active { color: #fff; background: rgba(27, 127, 158, .45); box-shadow: inset 2px 0 0 #65d0e8; }
      .nav-link.active svg { opacity: 1; }
      .admin-subtabs {
        display: flex; flex-direction: column; gap: 2px; margin: 2px 0 4px 20px; padding-left: 10px;
        border-left: 1px solid rgba(255, 255, 255, .16);
      }
      .admin-subtabs a { padding: 7px 10px; border-radius: 8px; font-size: 12.5px; font-weight: 600; color: rgba(255, 255, 255, .62); transition: background .2s, color .2s; }
      .admin-subtabs a:hover { color: #fff; }
      .admin-subtabs a.active { color: #fff; background: rgba(255, 255, 255, .1); }
      .side-retour {
        margin-top: auto; display: flex; align-items: center; gap: 8px; padding: 12px 10px 4px;
        border-top: 1px solid rgba(255, 255, 255, .1); color: rgba(255, 255, 255, .62); font-size: 12.5px; font-weight: 600;
      }
      .side-retour svg { width: 15px; height: 15px; }
      .side-retour:hover { color: #fff; }
      .admin-main { min-width: 0; padding: 24px 32px 48px; }
      .admin-top {
        display: flex; flex-wrap: wrap; align-items: center; justify-content: space-between; gap: 12px;
        max-width: 1180px; margin: 0 auto 18px; padding: 14px 20px; background: var(--surface); border: 1px solid var(--line);
        border-radius: 14px; box-shadow: 0 1px 2px rgba(14, 31, 77, .04);
      }
      .admin-top .eyebrow { color: var(--teal-dark); }
      .admin-crumb { margin: 0; font-size: 15px; font-weight: 700; color: var(--navy); }
      .admin-crumb span { margin: 0 4px; color: var(--muted); }
      .admin-badge {
        padding: 5px 11px; border-radius: 999px; background: #e6f4ee; color: #136a52;
        font-size: 11.5px; font-weight: 700; white-space: nowrap;
      }
      .admin-content { max-width: 1180px; margin: 0 auto; }
      @media (max-width: 900px) {
        .admin-layout { grid-template-columns: 1fr; }
        .admin-side { position: static; height: auto; padding: 14px; gap: 10px; }
        .brand { padding-bottom: 10px; }
        .admin-nav { flex-direction: row; flex-wrap: wrap; align-items: center; gap: 4px; }
        .nav-label { display: none; }
        .nav-link { padding: 8px 12px; }
        .admin-subtabs { flex-direction: row; margin: 0; padding-left: 4px; border-left: 0; }
        .side-retour { margin-top: 0; padding: 8px 10px 0; }
        .admin-main { padding: 16px; }
      }
    `,
  ],
})
export class AdminShellComponent {
  private readonly router = inject(Router);

  get catalogueActif(): boolean {
    return this.router.url.startsWith('/admin/catalogue');
  }

  get titrePage(): string {
    const url = this.router.url;
    if (url.startsWith('/admin/utilisateurs')) {
      return 'Utilisateurs';
    }
    if (url.startsWith('/admin/catalogue/ecoles')) {
      return 'Catalogue · Écoles';
    }
    if (url.startsWith('/admin/catalogue/filieres')) {
      return 'Catalogue · Filières';
    }
    if (url.startsWith('/admin/catalogue')) {
      return 'Catalogue';
    }
    if (url.startsWith('/admin/documents')) {
      return 'Documents RAG';
    }
    if (url.startsWith('/admin/statistiques')) {
      return 'Statistiques';
    }
    return 'Administration';
  }
}
