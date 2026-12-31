import { Component } from '@angular/core';

@Component({
  selector: 'app-steps',
  standalone: true,
  template: `
    <section id="comment" class="steps container">
      <p class="eyebrow">Le parcours</p>
      <h2>Comment ça marche ?</h2>
      <p class="sub">Trois étapes pour trouver l'école qui vous correspond.</p>

      <ol>
        @for (s of steps; track s.title) {
          <li>
            <span class="n">{{ $index + 1 }}</span>
            <span class="ghost" aria-hidden="true">0{{ $index + 1 }}</span>
            <h3>{{ s.title }}</h3>
            <p>{{ s.text }}</p>
          </li>
        }
      </ol>
    </section>
  `,
  styles: [`
    .steps { padding: 56px 0 80px; }
    .eyebrow { margin: 0 0 8px; color: var(--teal); font-size: 12px; font-weight: 800; letter-spacing: .12em; text-transform: uppercase; }
    h2 { margin: 0 0 10px; font-size: clamp(26px, 3vw, 34px); letter-spacing: -.025em; }
    .sub { margin: 0 0 36px; color: var(--muted); font-size: 15px; line-height: 1.6; max-width: 560px; }
    ol { list-style: none; margin: 0; padding: 0; display: grid; grid-template-columns: repeat(3, 1fr); gap: 24px; }
    li { position: relative; overflow: hidden; background: linear-gradient(180deg, #fff, #fbfcff); border: 1px solid var(--line); border-radius: 22px; padding: 28px; transition: transform .2s, box-shadow .2s, border-color .2s; }
    li:hover { transform: translateY(-4px); border-color: rgba(27,127,158,.35); box-shadow: 0 26px 54px -34px rgba(14,31,77,.4); }
    .n { width: 42px; height: 42px; border-radius: 14px; background: linear-gradient(135deg, var(--navy), var(--teal-dark)); color: #fff; display: grid; place-items: center; font-weight: 700; margin-bottom: 20px; box-shadow: 0 10px 20px -12px rgba(14,31,77,.8); }
    .ghost { position: absolute; top: 12px; right: 20px; color: var(--navy); font-size: 60px; font-weight: 800; line-height: 1; letter-spacing: -.04em; opacity: .05; pointer-events: none; transition: opacity .2s; }
    li:hover .ghost { opacity: .09; }
    h3 { margin: 0 0 8px; font-size: 18px; }
    li p { margin: 0; color: var(--muted); line-height: 1.55; font-size: 15px; }
    @media (max-width: 800px) { ol { grid-template-columns: 1fr; } .steps { padding: 40px 0 56px; } }
  `],
})
export class StepsComponent {
  steps = [
    { title: 'Répondez au questionnaire', text: "Niveau d'études, matières fortes, centres d'intérêt, budget et villes : six courtes étapes pour construire votre profil." },
    { title: 'Recevez vos recommandations', text: "Une liste d'écoles et de filières classées par compatibilité, avec les critères qui correspondent à votre profil." },
    { title: 'Posez vos questions au coach IA', text: "Comparez des écoles, comprenez les modes d'admission et préparez vos concours avec un coach disponible à tout moment." },
  ];
}
