import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../auth/auth.service';
import { HeroComponent } from '../hero/hero.component';
import { StepsComponent } from '../steps/steps.component';
import { SchoolsPreviewComponent } from '../schools-preview/schools-preview.component';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [HeroComponent, StepsComponent, SchoolsPreviewComponent, RouterLink],
  template: `
    <app-hero />
    <app-steps />
    <app-schools-preview />

    <section class="closing container">
      <div class="closing-card">
        <div>
          <p class="eyebrow">Passe à l’action</p>
          <h2>Trouve l’école qui te correspond.</h2>
          <p>Réponds à quelques questions et découvre des recommandations adaptées à ton profil.</p>
        </div>
        <div class="actions">
          <a class="btn primary" [routerLink]="ctaLink">
            Commencer maintenant
            <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M5 12h14m-6-6 6 6-6 6" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"/></svg>
          </a>
          <a class="btn ghost-light" routerLink="/catalogue/ecoles">Parcourir le catalogue</a>
        </div>
      </div>
    </section>
  `,
  styles: [`
    .closing { padding-top: 68px; }
    .closing-card {
      position: relative; overflow: hidden;
      display: flex; align-items: center; justify-content: space-between; gap: 32px;
      padding: clamp(32px, 4vw, 48px) clamp(28px, 4vw, 52px);
      border-radius: 28px; color: #fff;
      background:
        radial-gradient(520px 280px at 90% 0%, rgba(101,209,192,.26), transparent 65%),
        linear-gradient(120deg, #0e1f4d, #16406f);
      box-shadow: 0 34px 70px -44px rgba(14,31,77,.65);
    }
    .closing-card::after {
      content: ''; position: absolute; right: -70px; bottom: -110px;
      width: 240px; height: 240px; border-radius: 50%;
      border: 30px solid rgba(255,255,255,.05); pointer-events: none;
    }
    .eyebrow { margin: 0 0 10px; color: #7fe0d1; font-size: 12px; font-weight: 800; letter-spacing: .12em; text-transform: uppercase; }
    h2 { margin: 0 0 10px; font-size: clamp(24px, 3vw, 32px); line-height: 1.15; letter-spacing: -.025em; }
    p { margin: 0; max-width: 480px; color: #c3cfea; font-size: 15px; line-height: 1.6; }
    .actions { position: relative; z-index: 1; display: flex; flex-wrap: wrap; gap: 12px; flex-shrink: 0; }
    .btn.primary { padding: 14px 24px; background: #fff; color: var(--navy); box-shadow: 0 16px 30px -18px rgba(0,0,0,.5); }
    .btn.primary:hover { background: var(--mint); }
    .btn.ghost-light { padding: 14px 22px; border-color: rgba(255,255,255,.35); background: transparent; color: #fff; }
    .btn.ghost-light:hover { background: rgba(255,255,255,.1); }
    @media (max-width: 860px) { .closing-card { flex-direction: column; align-items: flex-start; } }
    @media (max-width: 520px) {
      .closing { padding-top: 48px; }
      .actions { width: 100%; }
      .actions .btn { width: 100%; justify-content: center; }
    }
  `],
})
export class HomeComponent {
  private readonly auth = inject(AuthService);

  /** Admins are sent to their workspace, students to the questionnaire, visitors to sign-up. */
  get ctaLink() {
    if (!this.auth.isAuthenticated) return '/register';
    return this.auth.isAdmin ? '/admin' : '/questionnaire';
  }
}
