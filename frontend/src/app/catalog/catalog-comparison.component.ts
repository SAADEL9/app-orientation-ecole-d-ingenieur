import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { CatalogKind, EcoleDetail, FiliereDetail } from './catalog.models';
import { CatalogService } from './catalog.service';
import { ComparisonSelectionService } from './comparison-selection.service';

@Component({
  selector: 'app-catalog-comparison',
  standalone: true,
  imports: [RouterLink],
  template: `
    <section class="compare-page container">
      <a class="back-link" [routerLink]="['/catalogue', kind]">← Retour au catalogue</a>
      <header class="page-heading">
        <p class="eyebrow">Masari · Comparateur</p>
        <h1>Comparer {{ kind === 'ecoles' ? 'les écoles' : 'les filières' }}</h1>
        <p>Les critères disponibles sont présentés côte à côte pour faciliter ton choix.</p>
      </header>

      @if (loading()) {
        <div class="state-card" role="status"><span class="loader" aria-hidden="true"></span>Chargement de la comparaison…</div>
      } @else if (error()) {
        <div class="state-card" role="alert">
          <h2>Comparaison impossible</h2>
          <p>{{ error() }}</p>
          <a class="btn primary" [routerLink]="['/catalogue', kind]">Retourner au catalogue</a>
        </div>
      } @else if (kind === 'ecoles') {
        <div class="comparison-grid" [style.--columns]="schools().length">
          @for (school of schools(); track school.id) {
            <article class="comparison-card">
              <div class="card-heading">
                <span class="badge" [class.private]="school.statut === 'PRIVE'">{{ school.statut === 'PUBLIC' ? 'Public' : 'Privé' }}</span>
                <button class="remove" type="button" (click)="remove(school.id)" [attr.aria-label]="'Retirer ' + school.nom">×</button>
              </div>
              <h2>{{ school.nom }}</h2>
              <dl class="facts">
                <div><dt>Ville</dt><dd>{{ school.ville }}</dd></div>
                <div><dt>Type de concours</dt><dd>{{ school.typeConcours || 'Non renseigné' }}</dd></div>
                <div><dt>Frais annuels</dt><dd>{{ formatFees(school.fraisScolaire) }}</dd></div>
                <div><dt>Filières</dt><dd>{{ school.filieres.length }}</dd></div>
              </dl>
              <section class="nested">
                <h3>Filières et formations</h3>
                @if (school.filieres.length) {
                  @for (program of school.filieres; track program.id) {
                    <div class="program"><strong>{{ program.nom }}</strong>
                      @for (formation of program.formations; track formation.id) {
                        <p>{{ formation.nom }} <span>{{ formation.niveau || 'Niveau non renseigné' }}</span></p>
                      }
                    </div>
                  }
                } @else { <p class="muted">Non renseigné</p> }
              </section>
              <a class="detail-link" [routerLink]="['/catalogue/ecoles', school.id]">Voir la fiche complète →</a>
            </article>
          }
        </div>
      } @else {
        <div class="comparison-grid" [style.--columns]="programs().length">
          @for (program of programs(); track program.id) {
            <article class="comparison-card">
              <div class="card-heading">
                <span class="badge">Filière</span>
                <button class="remove" type="button" (click)="remove(program.id)" [attr.aria-label]="'Retirer ' + program.nom">×</button>
              </div>
              <h2>{{ program.nom }}</h2>
              <dl class="facts">
                <div><dt>École</dt><dd>{{ program.ecole.nom }}</dd></div>
                <div><dt>Ville</dt><dd>{{ program.ecole.ville }}</dd></div>
                <div><dt>Statut</dt><dd>{{ program.ecole.statut === 'PUBLIC' ? 'Publique' : 'Privée' }}</dd></div>
                <div><dt>Frais annuels</dt><dd>{{ formatFees(program.ecole.fraisScolaire) }}</dd></div>
              </dl>
              <section class="nested">
                <h3>Formations et critères</h3>
                @if (program.formations.length) {
                  @for (formation of program.formations; track formation.id) {
                    <div class="program"><strong>{{ formation.nom }}</strong>
                      <p>{{ formation.niveau || 'Niveau non renseigné' }}@if (formation.duree) { · {{ formation.duree }} an{{ formation.duree > 1 ? 's' : '' }} }</p>
                      @if (formation.critere?.moyenneMin !== null && formation.critere?.moyenneMin !== undefined) {
                        <p>Moyenne minimale : {{ formation.critere?.moyenneMin }} / 20</p>
                      }
                      @if (formation.critere?.matieresCle?.length) {
                        <p>Matières clés : {{ formation.critere?.matieresCle?.join(', ') }}</p>
                      }
                    </div>
                  }
                } @else { <p class="muted">Non renseigné</p> }
              </section>
              <a class="detail-link" [routerLink]="['/catalogue/filieres', program.id]">Voir la fiche complète →</a>
            </article>
          }
        </div>
      }

      @if (!loading() && !error()) {
        <div class="bottom-actions">
          <a class="btn outline" [routerLink]="['/catalogue', kind]">Ajouter un autre élément</a>
        </div>
      }
    </section>
  `,
  styles: [`
    :host { display:block; color:var(--navy); }
    .compare-page { padding:34px 0 80px; }
    .back-link { display:inline-block; margin-bottom:18px; color:var(--teal-dark); font-size:14px; font-weight:700; }
    .page-heading { margin:0 auto 28px; max-width:760px; text-align:center; }
    .eyebrow { margin:0 0 8px; color:var(--teal); font-size:12px; font-weight:800; letter-spacing:.12em; text-transform:uppercase; }
    .page-heading h1 { margin:0; font-size:clamp(30px,5vw,44px); letter-spacing:-.04em; }
    .page-heading>p:last-child { margin:12px 0 0; color:var(--muted); line-height:1.6; }
    .comparison-grid { display:grid; grid-template-columns:repeat(var(--columns,2),minmax(0,1fr)); align-items:stretch; gap:16px; }
    .comparison-card { display:flex; flex-direction:column; min-width:0; padding:20px; border:1px solid var(--line); border-radius:18px; background:#fff; box-shadow:0 14px 40px rgba(14,31,77,.05); }
    .card-heading { display:flex; justify-content:space-between; align-items:center; }
    .badge { display:inline-flex; padding:6px 11px; border-radius:999px; background:var(--mint); color:#105744; font-size:12px; font-weight:800; }
    .badge.private { background:#fff1df; color:#8a4c08; }
    .remove { width:32px; height:32px; border:1px solid var(--line); border-radius:50%; background:#fff; color:var(--muted); font-size:22px; line-height:1; }
    .comparison-card h2 { margin:16px 0 14px; font-size:20px; line-height:1.3; overflow-wrap:anywhere; }
    .facts { margin:0; }
    .facts div { display:grid; grid-template-columns:minmax(90px,.8fr) 1.2fr; gap:10px; padding:10px 0; border-top:1px solid var(--line); }
    .facts dt { color:var(--muted); font-size:12px; }
    .facts dd { margin:0; overflow-wrap:anywhere; font-size:13px; font-weight:700; }
    .nested { padding-top:14px; margin-top:4px; border-top:1px solid var(--line); }
    .nested h3 { margin:0 0 10px; font-size:14px; }
    .program { padding:10px 0; border-top:1px dashed var(--line); font-size:13px; }
    .program:first-of-type { border-top:0; }
    .program p { margin:6px 0 0; color:var(--muted); line-height:1.5; }
    .program p span { display:block; color:var(--teal-dark); font-size:12px; }
    .muted { color:var(--muted); font-size:13px; }
    .detail-link { margin-top:auto; padding-top:16px; color:var(--teal-dark); font-size:13px; font-weight:800; }
    .bottom-actions { display:flex; justify-content:center; margin-top:24px; }
    .state-card { padding:38px 20px; border:1px solid var(--line); border-radius:18px; background:#fff; text-align:center; color:var(--muted); }
    .state-card h2 { margin:0 0 8px; color:var(--navy); }
    .state-card p { margin:0 auto 18px; max-width:560px; line-height:1.6; }
    .loader { display:inline-block; width:15px; height:15px; margin-right:10px; border:2px solid var(--line); border-top-color:var(--teal); border-radius:50%; vertical-align:-3px; animation:spin .8s linear infinite; }
    @keyframes spin { to { transform:rotate(360deg); } }
    @media(max-width:900px) { .comparison-grid { grid-template-columns:repeat(2,minmax(0,1fr)); } }
    @media(max-width:620px) { .compare-page { padding:26px 0 52px; } .comparison-grid { grid-template-columns:1fr; } }
    @media(prefers-reduced-motion:reduce) { .loader { animation:none; } }
  `],
})
export class CatalogComparisonComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly catalog = inject(CatalogService);
  readonly selection = inject(ComparisonSelectionService);
  readonly kind: CatalogKind = this.route.snapshot.data['kind'] === 'filieres' ? 'filieres' : 'ecoles';
  readonly loading = signal(false);
  readonly error = signal('');
  readonly schools = signal<EcoleDetail[]>([]);
  readonly programs = signal<FiliereDetail[]>([]);

  ngOnInit(): void {
    this.route.queryParamMap.subscribe((params) => this.load(params.get('ids') ?? ''));
  }

  remove(id: number): void {
    const remaining = this.selection.ids(this.kind).filter((selectedId) => selectedId !== id);
    this.selection.set(this.kind, remaining);
    if (remaining.length < 2) {
      this.router.navigate(['/catalogue', this.kind]);
      return;
    }
    this.router.navigate([], { relativeTo: this.route, queryParams: { ids: remaining.join(',') } });
  }

  formatFees(amount: number | null): string {
    if (amount === null) return 'Non renseignés';
    return new Intl.NumberFormat('fr-MA', { style: 'currency', currency: 'MAD', maximumFractionDigits: 0 }).format(amount);
  }

  private load(rawIds: string): void {
    const parsed = rawIds.split(',').map((value) => Number(value));
    const ids = [...new Set(parsed)];
    if (ids.length < 2 || ids.length > 3 || ids.some((id) => !Number.isSafeInteger(id) || id < 1) || ids.length !== parsed.length) {
      this.error.set('Choisis deux ou trois éléments distincts dans le catalogue pour les comparer.');
      this.loading.set(false);
      return;
    }
    this.selection.set(this.kind, ids);
    this.loading.set(true);
    this.error.set('');
    if (this.kind === 'ecoles') {
      this.catalog.comparerEcoles(ids).pipe(finalize(() => this.loading.set(false))).subscribe({
        next: (result) => this.schools.set(result.ecoles),
        error: (error: unknown) => this.handleError(error),
      });
    } else {
      this.catalog.comparerFilieres(ids).pipe(finalize(() => this.loading.set(false))).subscribe({
        next: (result) => this.programs.set(result.filieres),
        error: (error: unknown) => this.handleError(error),
      });
    }
  }

  private handleError(error: unknown): void {
    if (error instanceof HttpErrorResponse && error.status === 404) {
      this.error.set('Un ou plusieurs éléments sélectionnés ne sont plus disponibles. Retourne au catalogue pour refaire ton choix.');
      return;
    }
    if (error instanceof HttpErrorResponse && error.status === 400) {
      this.error.set('La comparaison attend deux ou trois identifiants distincts. Retourne au catalogue et ajuste ta sélection.');
      return;
    }
    this.error.set('Une erreur est survenue pendant la comparaison. Vérifie que le backend catalogue est démarré, puis réessaie.');
  }
}
