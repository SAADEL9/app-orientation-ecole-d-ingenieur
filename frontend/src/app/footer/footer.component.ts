import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-footer',
  standalone: true,
  imports: [RouterLink],
  template: `
    <footer class="site-footer">
      <div class="container footer-grid">
        <section class="identity">
          <a class="brand" routerLink="/" aria-label="Masari — accueil">
            <svg viewBox="0 0 48 40" aria-hidden="true">
              <path d="M24 2 3 12l21 10 21-10L24 2Z" fill="currentColor"/>
              <path d="M11 19v9c0 3.5 6 7 13 7s13-3.5 13-7v-9l-13 6-13-6Z" fill="#65d1c0"/>
            </svg>
            <span>Masari</span>
          </a>
          <p>Construis ton parcours vers une école d’ingénieurs au Maroc.</p>
        </section>
        <nav class="footer-links" aria-label="Liens de pied de page">
          <h2>Explorer</h2>
          <a routerLink="/catalogue/ecoles">Écoles d’ingénieurs</a>
          <a routerLink="/catalogue/filieres">Filières</a>
          <a routerLink="/" fragment="comment">Comment ça marche ?</a>
        </nav>
        <section class="notice">
          <h2>
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><circle cx="12" cy="12" r="9"/><path d="M12 11v5m0-8h.01"/></svg>
            À savoir
          </h2>
          <p>Masari est une aide à la décision, pas une source officielle. Vérifie les dates, les frais et les conditions auprès des établissements.</p>
        </section>
      </div>
      <div class="footer-rule"></div>
      <div class="container footer-bottom">
        <span>© {{ year }} Masari</span>
        <a class="top-link" routerLink="/">Retour à l’accueil <span aria-hidden="true">↑</span></a>
      </div>
    </footer>
  `,
  styles: [`
    .site-footer {
      position: relative; overflow: hidden; margin-top: 56px; color: #fff;
      background:
        radial-gradient(720px 320px at 86% -10%, rgba(27,127,158,.32), transparent 70%),
        linear-gradient(180deg, #102457 0%, #0b1a41 100%);
    }
    .site-footer::before { content: ''; position: absolute; inset: 0 0 auto; height: 2px; background: linear-gradient(90deg, var(--teal), var(--mint), transparent); opacity: .85; }
    .footer-grid { display: grid; grid-template-columns: 1.4fr .7fr 1.1fr; align-items: start; gap: clamp(32px, 5vw, 72px); padding-block: 56px 44px; }
    .brand { display: inline-flex; align-items: center; gap: 11px; color: #fff; font-size: 25px; font-weight: 800; letter-spacing: -.02em; }
    .brand svg { width: 40px; height: 34px; }
    .identity p { max-width: 300px; margin: 16px 0 0; color: #b9c6e6; font-size: 14px; line-height: 1.7; }
    h2 { display: flex; align-items: center; gap: 8px; margin: 2px 0 16px; color: #8fb4d9; font-size: 12px; font-weight: 800; letter-spacing: .1em; text-transform: uppercase; }
    .footer-links { display: flex; flex-direction: column; align-items: flex-start; gap: 11px; }
    .footer-links h2 { margin-bottom: 5px; }
    .footer-links a { color: #cbd5ee; font-size: 14px; transition: color .15s ease, transform .15s ease; }
    .footer-links a:hover { color: var(--mint); transform: translateX(3px); }
    .notice { padding: 22px 24px; border: 1px solid rgba(255,255,255,.14); border-radius: 18px; background: rgba(255,255,255,.06); }
    .notice h2 { color: var(--mint); margin-bottom: 10px; }
    .notice h2 svg { width: 16px; height: 16px; }
    .notice p { margin: 0; color: #c3cfea; font-size: 13px; line-height: 1.7; }
    .footer-rule { height: 1px; background: rgba(255,255,255,.14); }
    .footer-bottom { display: flex; align-items: center; justify-content: space-between; gap: 12px; flex-wrap: wrap; padding-block: 16px; padding-right: 76px; color: #9fb0d4; font-size: 12.5px; }
    .top-link { display: inline-flex; align-items: center; gap: 7px; padding: 7px 13px; border: 1px solid rgba(255,255,255,.16); border-radius: 999px; background: rgba(255,255,255,.04); color: #cbd5ee; transition: color .15s ease, background .15s ease, border-color .15s ease; }
    .top-link span { color: var(--mint); font-size: 14px; transition: transform .2s ease; }
    .top-link:hover { color: #fff; border-color: rgba(101,209,192,.55); background: rgba(101,209,192,.1); }
    .top-link:hover span { transform: translateY(-2px); }
    @media (max-width: 820px) {
      .footer-grid { grid-template-columns: 1fr 1fr; gap: 32px 24px; padding-block: 44px 36px; }
      .identity { grid-column: 1/-1; }
    }
    @media (max-width: 560px) {
      .footer-grid { grid-template-columns: 1fr; }
      .identity { grid-column: auto; }
      .notice { padding: 18px 20px; }
    }
  `],
})
export class FooterComponent {
  readonly year = new Date().getFullYear();
}
