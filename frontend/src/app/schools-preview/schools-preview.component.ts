import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { CatalogService } from '../catalog/catalog.service';
import { EcoleResume } from '../catalog/catalog.models';

@Component({
  selector: 'app-schools-preview',
  standalone: true,
  imports: [RouterLink],
  template: `
    <section class="schools container">
      <div class="heading">
        <div>
          <p class="eyebrow">Le catalogue</p>
          <h2>Quelques écoles à découvrir</h2>
          <p class="sub">Un aperçu des établissements référencés. Filtre par ville, statut, filière ou frais dans le catalogue complet.</p>
        </div>
        <a class="btn outline" routerLink="/catalogue/ecoles">Tout le catalogue <span aria-hidden="true">→</span></a>
      </div>

      @if (ecoles().length) {
        <div class="grid">
          @for (school of ecoles(); track school.id) {
            <article class="school">
              <div class="topline">
                <span class="badge" [class.private]="school.statut === 'PRIVE'">{{ school.statut === 'PUBLIC' ? 'Public' : 'Privé' }}</span>
                <span class="city"><span aria-hidden="true">⌖</span> {{ school.ville }}</span>
              </div>
              <h3>{{ school.nom }}</h3>
              <dl class="facts">
                <div><dt>Concours</dt><dd>{{ school.typeConcours || 'Non renseigné' }}</dd></div>
                <div><dt>Frais annuels</dt><dd>{{ formatFees(school.fraisScolaire) }}</dd></div>
              </dl>
              <a class="detail-link" [routerLink]="['/catalogue/ecoles', school.id]">Voir la fiche <span aria-hidden="true">→</span></a>
            </article>
          }
        </div>
      }
    </section>
  `,
  styles: [`
    :host { display: block; background: #fff; border-top: 1px solid var(--line); }
    .schools { padding: 56px 0 80px; }
    .heading { display: flex; align-items: flex-end; justify-content: space-between; gap: 24px; margin-bottom: 30px; }
    .eyebrow { margin: 0 0 8px; color: var(--teal); font-size: 12px; font-weight: 800; letter-spacing: .12em; text-transform: uppercase; }
    h2 { margin: 0 0 10px; font-size: clamp(26px, 3vw, 34px); letter-spacing: -.025em; }
    .sub { margin: 0; color: var(--muted); font-size: 15px; line-height: 1.6; max-width: 560px; }
    .heading .btn { flex-shrink: 0; }
    .grid { display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 20px; }
    .school { position: relative; display: flex; flex-direction: column; min-width: 0; padding: 22px; border: 1px solid var(--line); border-radius: 20px; background: linear-gradient(180deg, #fff, #fbfcff); transition: transform .2s, border-color .2s, box-shadow .2s; }
    .school:hover { transform: translateY(-3px); border-color: rgba(27,127,158,.35); box-shadow: 0 24px 48px -34px rgba(14,31,77,.45); }
    .topline { display: flex; align-items: center; justify-content: space-between; gap: 8px; }
    .badge { display: inline-flex; padding: 6px 10px; border-radius: 999px; background: var(--mint); color: #105744; font-size: 11px; font-weight: 800; }
    .badge.private { background: #fff1df; color: #8a4c08; }
    .city { color: var(--muted); font-size: 13px; }
    .city span { color: var(--teal); font-size: 17px; }
    h3 { margin: 18px 0 16px; font-size: 19px; line-height: 1.35; letter-spacing: -.02em; }
    .facts { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; padding: 13px 14px; margin: 0 0 16px; border: 1px solid var(--line); border-radius: 14px; background: var(--bg); }
    .facts dt { margin-bottom: 5px; color: var(--muted); font-size: 11px; }
    .facts dd { margin: 0; overflow-wrap: anywhere; color: var(--navy); font-size: 13px; font-weight: 700; }
    .detail-link { display: flex; align-items: center; justify-content: space-between; margin-top: auto; color: var(--teal-dark); font-size: 14px; font-weight: 800; }
    .detail-link span { width: 30px; height: 30px; display: grid; place-items: center; border-radius: 50%; background: var(--bg); font-size: 17px; transition: transform .2s, background .2s, color .2s; }
    .detail-link:hover span { background: var(--teal-dark); color: #fff; transform: translateX(3px); }
    @media (max-width: 900px) { .grid { grid-template-columns: repeat(2, minmax(0, 1fr)); } }
    @media (max-width: 700px) {
      .schools { padding: 40px 0 56px; }
      .facts { padding: 12px; }
      .heading { flex-direction: column; align-items: flex-start; }
      .grid { grid-template-columns: 1fr; }
    }
  `],
})
export class SchoolsPreviewComponent {
  private readonly catalog = inject(CatalogService);
  readonly ecoles = signal<EcoleResume[]>([]);

  constructor() {
    this.catalog.ecoles({ size: 3, sort: 'nom,asc' }).subscribe({
      next: (page) => this.ecoles.set(page.content),
      error: () => {},
    });
  }

  formatFees(amount: number | null): string {
    if (amount === null) return 'Non renseignés';
    return new Intl.NumberFormat('fr-MA', { style: 'currency', currency: 'MAD', maximumFractionDigits: 0 }).format(amount);
  }
}
