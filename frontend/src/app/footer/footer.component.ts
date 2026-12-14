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
          <a routerLink="/" fragment="ecoles">Écoles d’ingénieurs</a>
          <a routerLink="/" fragment="filieres">Filières</a>
          <a routerLink="/" fragment="comment">Comment ça marche ?</a>
        </nav>
        <section class="notice">
          <h2>À savoir</h2>
          <p>Masari est une aide à la décision, pas une source officielle. Vérifie les dates, les frais et les conditions auprès des établissements.</p>
        </section>
      </div>
      <div class="footer-rule"></div>
      <div class="container footer-bottom">
        <span>© {{ year }} Masari</span>
        <a routerLink="/">Retour à l’accueil <span aria-hidden="true">↑</span></a>
      </div>
    </footer>
  `,
  styles: [`
    .site-footer { margin-top: 56px; padding-top: 8px; background: #0e1f4d; color: #fff; }
    .footer-grid { display: grid; grid-template-columns: 1.3fr .8fr 1.2fr; gap: clamp(28px, 6vw, 84px); padding-block: 48px; }
    .brand { display: inline-flex; align-items: center; gap: 10px; color: #fff; font-size: 23px; font-weight: 800; letter-spacing: -.02em; }
    .brand svg { width: 38px; height: 32px; }
    .identity p,.notice p { max-width: 330px; margin: 14px 0 0; color: #cbd5ee; font-size: 13px; line-height: 1.7; }
    h2 { margin: 3px 0 16px; color: #fff; font-size: 14px; }
    .footer-links { display: flex; flex-direction: column; align-items: flex-start; gap: 11px; }
    .footer-links a,.footer-bottom a { color: #cbd5ee; font-size: 13px; transition: color .15s ease; }
    .footer-links a:hover,.footer-bottom a:hover { color: #65d1c0; }
    .notice { padding-left: 22px; border-left: 2px solid #65d1c0; }
    .notice p { margin-top: 0; }
    .footer-rule { height: 1px; background: rgba(255,255,255,.16); }
    .footer-bottom { display: flex; justify-content: space-between; gap: 12px; flex-wrap: wrap; padding-block: 17px; padding-right: 76px; color: #aebbd9; font-size: 12px; }
    .footer-bottom a span { margin-left: 5px; color: #65d1c0; }
    @media (max-width: 700px) { .footer-grid { grid-template-columns: 1fr 1fr; gap: 30px 22px; padding-block: 36px; } .identity { grid-column: 1/-1; } .notice { padding-left: 14px; } }
    @media (max-width: 420px) { .footer-grid { grid-template-columns: 1fr; } .identity { grid-column: auto; } }
  `],
})
export class FooterComponent {
  readonly year = new Date().getFullYear();
}
