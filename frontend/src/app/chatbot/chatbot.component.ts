import { Component, signal } from '@angular/core';

@Component({
  selector: 'app-chatbot',
  standalone: true,
  template: `
    <div class="chatbot">
      @if (open()) {
        <section class="panel" aria-label="Coach IA">
          <header>
            <span class="status" aria-hidden="true"></span>
            <strong>Coach IA</strong>
            <span class="soon">Bientôt</span>
            <button class="close" type="button" (click)="open.set(false)" aria-label="Fermer le coach IA">×</button>
          </header>
          <p>Le coach IA arrive bientôt. En attendant, complète ton profil et explore les écoles et filières qui te correspondent.</p>
        </section>
      }
      <button class="fab" type="button" (click)="open.set(!open())"
              [attr.aria-expanded]="open()"
              [attr.aria-label]="open() ? 'Fermer le coach IA' : 'Ouvrir le coach IA'">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
          <path d="M21 11.5a8.4 8.4 0 0 1-9 8.4 9.7 9.7 0 0 1-3.1-.5L4 21l1.6-4.1A8.4 8.4 0 0 1 12 3.1a8.4 8.4 0 0 1 9 8.4Z"/>
          <path d="M8.5 11.5h.01M12 11.5h.01M15.5 11.5h.01"/>
        </svg>
      </button>
    </div>
  `,
  styles: [`
    .chatbot { position: fixed; right: 24px; bottom: 24px; z-index: 40; display: flex; flex-direction: column; align-items: flex-end; gap: 12px; }
    .panel { width: min(310px, calc(100vw - 48px)); padding: 16px 18px; background: #fff; border: 1px solid var(--line); border-radius: 18px; box-shadow: 0 26px 60px -30px rgba(14,31,77,.55); }
    header { display: flex; align-items: center; gap: 8px; }
    header strong { font-size: 15px; }
    .status { width: 8px; height: 8px; border-radius: 50%; background: var(--teal); box-shadow: 0 0 0 4px rgba(27,127,158,.14); }
    .soon { padding: 2px 8px; border-radius: 999px; background: var(--mint); color: var(--teal-dark); font-size: 11px; font-weight: 700; text-transform: uppercase; letter-spacing: .04em; }
    .close { margin-left: auto; width: 28px; height: 28px; border: 0; border-radius: 8px; background: transparent; color: var(--muted); font-size: 20px; line-height: 1; }
    .close:hover { background: rgba(14,31,77,.06); color: var(--navy); }
    p { margin: 10px 0 0; color: var(--muted); font-size: 13.5px; line-height: 1.55; }
    .fab { width: 56px; height: 56px; border: 0; border-radius: 50%; background: linear-gradient(135deg, var(--navy), var(--teal-dark)); color: #fff; display: grid; place-items: center; box-shadow: 0 18px 34px -14px rgba(14,31,77,.6); transition: transform .2s, box-shadow .2s; }
    .fab:hover { transform: translateY(-2px) scale(1.03); box-shadow: 0 22px 40px -14px rgba(14,31,77,.7); }
    .fab svg { width: 26px; height: 26px; }
    @media (max-width: 520px) { .chatbot { right: 16px; bottom: 16px; } }
  `],
})
export class ChatbotComponent {
  readonly open = signal(false);
}
