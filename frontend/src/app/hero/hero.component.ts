import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../auth/auth.service';
import { StatsComponent } from '../stats/stats.component';

@Component({
  selector: 'app-hero',
  standalone: true,
  imports: [StatsComponent, RouterLink],
  template: `
    <section class="hero container">
      <div class="copy">
        <p class="kicker"><span class="dot" aria-hidden="true"></span> Orientation post-bac · Maroc</p>
        <h1>
          Ton avenir<br>d'ingénieur<br>commence par<br>
          <span>le bon choix.</span>
        </h1>
        <p class="lead">
          Découvrez les écoles, trouvez votre voie et bénéficiez d'un accompagnement intelligent.
        </p>

        <div class="cta">
          <a class="btn primary" [routerLink]="ctaLink">
            Commencer maintenant
            <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M5 12h14m-6-6 6 6-6 6" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"/></svg>
          </a>
          <a class="secondary" routerLink="/catalogue/ecoles">
            <span class="badge" aria-hidden="true">
              <svg viewBox="0 0 24 24"><path d="M5 12h14m-6-6 6 6-6 6" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/></svg>
            </span>
            Explorer les écoles
          </a>
        </div>

        <app-stats />
      </div>

      <div class="visual">
        <img src="assets/hero.jpeg" alt="Étudiant souriant, sac à dos sur les épaules, devant la mosquée Hassan II" width="1152" height="864" fetchpriority="high">
      </div>
    </section>
  `,
  styles: [`
    :host {
      display: block; position: relative; overflow: hidden;
      background:
        radial-gradient(900px 480px at 84% 4%, rgba(27,127,158,.14), transparent 62%),
        radial-gradient(700px 420px at 4% 96%, rgba(14,31,77,.07), transparent 62%),
        linear-gradient(180deg, #f8faff 0%, var(--bg) 100%);
    }
    .hero { display: grid; grid-template-columns: minmax(0,1fr) minmax(0,1.14fr); align-items: center; gap: 28px; min-height: calc(100vh - 76px); min-height: calc(100svh - 76px); padding: clamp(10px,2vh,24px) 0 clamp(16px,2.8vh,32px); }
    .kicker { display: inline-flex; align-items: center; gap: 8px; margin: 0 0 clamp(10px,1.6vh,18px); padding: 7px 13px; border: 1px solid var(--line); border-radius: 999px; background: rgba(255,255,255,.85); color: var(--navy); font-size: 12.5px; font-weight: 700; letter-spacing: .02em; box-shadow: 0 10px 24px -18px rgba(14,31,77,.5); }
    .dot { width: 7px; height: 7px; border-radius: 50%; background: var(--teal); box-shadow: 0 0 0 4px rgba(27,127,158,.13); }
    h1 { margin: 0 0 clamp(12px,1.8vh,22px); font-size: clamp(34px,min(5vw,6.8vh),64px); line-height: 1.04; letter-spacing: -.035em; font-weight: 800;
      span { color: var(--teal); } }
    .lead { margin: 0 0 clamp(14px,2.2vh,28px); color: var(--muted); font-size: 17px; line-height: 1.6; max-width: 440px; }
    .cta { display: flex; align-items: center; gap: 22px; flex-wrap: wrap; margin-bottom: clamp(16px,2.6vh,34px); }
    .cta .btn.primary { padding: 14px 26px; box-shadow: 0 18px 36px -20px rgba(14,31,77,.65); }
    .secondary { display: inline-flex; align-items: center; gap: 12px; font-weight: 600; font-size: 15px; color: var(--navy);
      &:hover .badge { background: var(--navy); color: #fff; } }
    .badge { width: 44px; height: 44px; border-radius: 50%; border: 1.5px solid var(--navy); display: grid; place-items: center; transition: background .2s, color .2s;
      svg { width: 18px; height: 18px; } }
    .visual { position: relative; align-self: start; margin-right: -40px; border-radius: 30px; padding: 10px; background: linear-gradient(135deg, rgba(255,255,255,.92), rgba(217,243,236,.92)); box-shadow: 0 40px 80px -42px rgba(14,31,77,.5);
      img { width: 100%; height: auto; border-radius: 22px; } }

    @media (max-width: 1300px) {
      .visual { margin-right: 0; }
    }
    @media (max-width: 900px) {
      .hero { grid-template-columns: 1fr; min-height: auto; padding-top: 14px; }
      .visual { order: -1; align-self: auto; margin: 0 0 8px; img { object-fit: cover; object-position: top; max-height: 380px; } }
      .lead { max-width: none; }
      .kicker { margin-top: 4px; }
    }
    @media (max-width: 520px) {
      .cta { gap: 14px; }
      .cta .btn.primary { width: 100%; justify-content: center; }
      .secondary { margin: 0 auto; }
    }
  `],
})
export class HeroComponent {
  private readonly auth = inject(AuthService);

  get isAuthenticated() {
    return this.auth.isAuthenticated;
  }
  /** Admins are sent to their workspace, students to the questionnaire, visitors to sign-up. */
  get ctaLink() {
    if (!this.isAuthenticated) return '/register';
    return this.auth.isAdmin ? '/admin' : '/questionnaire';
  }
}
