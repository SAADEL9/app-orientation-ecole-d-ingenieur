import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-admin-shell',
  standalone: true,
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  template: `
    <section class="admin-shell container">
      <header class="admin-head">
        <div>
          <p class="eyebrow">Espace administration</p>
          <h1>Administration</h1>
        </div>
        <nav class="admin-tabs" aria-label="Administration">
          <a routerLink="/admin/utilisateurs" routerLinkActive="active">Utilisateurs</a>
          <a routerLink="/admin/catalogue" routerLinkActive="active">Catalogue</a>
          <a routerLink="/admin/statistiques" routerLinkActive="active">Statistiques</a>
        </nav>
      </header>

      @if (catalogueActif) {
        <nav class="admin-subtabs" aria-label="Catalogue">
          <a routerLink="/admin/catalogue/ecoles" routerLinkActive="active">Écoles</a>
          <a routerLink="/admin/catalogue/filieres" routerLinkActive="active">Filières</a>
        </nav>
      }

      <div class="admin-content">
        <router-outlet />
      </div>
    </section>
  `,
  styles: [
    `
      .admin-shell { padding: 32px 0 56px; }
      .admin-head { display: flex; flex-wrap: wrap; align-items: flex-end; justify-content: space-between; gap: 18px; }
      .eyebrow { margin: 0 0 4px; color: var(--teal-dark); font-size: 12px; font-weight: 700; letter-spacing: .08em; text-transform: uppercase; }
      h1 { margin: 0; font-size: 30px; letter-spacing: -.02em; }
      .admin-tabs, .admin-subtabs { display: flex; flex-wrap: wrap; gap: 8px; }
      .admin-tabs a, .admin-subtabs a { padding: 9px 16px; border-radius: 10px; font-weight: 600; font-size: 14px; color: var(--muted); border: 1px solid transparent; }
      .admin-tabs a:hover, .admin-subtabs a:hover { color: var(--navy); background: #fff; border-color: var(--line); }
      .admin-tabs a.active { color: #fff; background: var(--navy); }
      .admin-subtabs { margin-top: 14px; }
      .admin-subtabs a { background: #fff; border-color: var(--line); }
      .admin-subtabs a.active { color: var(--teal-dark); border-color: rgba(27,127,158,.5); background: #eaf7fb; }
      .admin-content { margin-top: 22px; }
    `,
  ],
})
export class AdminShellComponent {
  private readonly router = inject(Router);

  get catalogueActif(): boolean {
    return this.router.url.startsWith('/admin/catalogue');
  }
}
