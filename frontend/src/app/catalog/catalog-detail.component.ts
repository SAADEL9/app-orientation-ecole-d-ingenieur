import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { NgTemplateOutlet } from '@angular/common';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { CatalogKind, EcoleDetail, FiliereDetail } from './catalog.models';
import { CatalogService } from './catalog.service';
import { ComparisonSelectionService } from './comparison-selection.service';

@Component({
  selector: 'app-catalog-detail',
  standalone: true,
  imports: [NgTemplateOutlet, RouterLink],
  template: `
    <section class="detail-page container">
      <nav class="breadcrumb" aria-label="Fil d’Ariane">
        <a routerLink="/catalogue">Catalogue</a>
        <span aria-hidden="true">/</span>
        <a [routerLink]="['/catalogue', kind]">{{ kind === 'ecoles' ? 'Écoles' : 'Filières' }}</a>
        @if (currentName()) {
          <span aria-hidden="true">/</span>
          <span aria-current="page">{{ currentName() }}</span>
        }
      </nav>

      @if (loading()) {
        <div class="state-card" role="status"><span class="loader" aria-hidden="true"></span>Chargement de la fiche…</div>
      } @else if (error()) {
        <div class="state-card" role="alert">
          <h1>{{ notFound() ? 'Fiche introuvable' : 'Impossible de charger cette fiche' }}</h1>
          <p>{{ error() }}</p>
          <div class="state-actions">
            @if (!notFound() && lastId !== null) {
              <button class="btn primary" type="button" (click)="retry()">Réessayer</button>
              <a class="btn outline" [routerLink]="['/catalogue', kind]">Revenir au catalogue</a>
            } @else {
              <a class="btn primary" [routerLink]="['/catalogue', kind]">Revenir au catalogue</a>
            }
          </div>
        </div>
      } @else if (kind === 'ecoles') {
        @if (school(); as item) {
        <header class="detail-header">
          <div class="title-group">
            <p class="eyebrow">Catalogue · École d’ingénieurs</p>
            <div class="title-row"><h1>{{ item.nom }}</h1><span class="badge" [class.private]="item.statut === 'PRIVE'">{{ item.statut === 'PUBLIC' ? 'Public' : 'Privé' }}</span></div>
            <p class="subtitle"><span aria-hidden="true">⌖</span> {{ item.ville }}</p>
          </div>
          <div class="header-actions">
            <button class="btn outline" type="button" (click)="toggleCompare(item.id)"
              [disabled]="!selection.contains('ecoles', item.id) && selection.isFull('ecoles')">
              {{ selection.contains('ecoles', item.id) ? 'Retirer de la comparaison' : 'Ajouter à la comparaison' }}
            </button>
            @if (selection.ids('ecoles').length >= 2) {
              <button class="btn primary" type="button" (click)="openComparison('ecoles')">Comparer ({{ selection.ids('ecoles').length }})</button>
            }
          </div>
        </header>

        <div class="summary-grid">
          <article class="summary-card"><span>Ville</span><strong>{{ item.ville }}</strong></article>
          <article class="summary-card"><span>Type de concours</span><strong>{{ item.typeConcours || 'Non renseigné' }}</strong></article>
          <article class="summary-card"><span>Frais annuels</span><strong>{{ formatFees(item.fraisScolaire) }}</strong></article>
          <article class="summary-card"><span>Filières</span><strong>{{ item.filieres.length }}</strong></article>
        </div>

        <section class="content-section" aria-labelledby="programs-title">
          <div class="section-heading"><div><p class="eyebrow">Formations</p><h2 id="programs-title">Filières et parcours</h2></div></div>
          @if (!item.filieres.length) {
            <div class="state-card compact">Aucune filière n’est renseignée pour cet établissement.</div>
          } @else {
            <div class="program-groups">
              @for (program of item.filieres; track program.id) {
                <article class="program-group">
                  <h3><a [routerLink]="['/catalogue/filieres', program.id]">{{ program.nom }}</a></h3>
                  @if (!program.formations.length) {
                    <p class="muted">Aucune formation détaillée n’est renseignée.</p>
                  } @else {
                    <div class="formation-grid">
                      @for (formation of program.formations; track formation.id) {
                        <ng-container *ngTemplateOutlet="formationTemplate; context: { $implicit: formation }"></ng-container>
                      }
                    </div>
                  }
                </article>
              }
            </div>
          }
        </section>
        }
      } @else if (kind === 'filieres') {
        @if (program(); as item) {
        <header class="detail-header">
          <div class="title-group">
            <p class="eyebrow">Catalogue · Filière</p>
            <h1>{{ item.nom }}</h1>
            <p class="subtitle">Proposée par <a [routerLink]="['/catalogue/ecoles', item.ecole.id]">{{ item.ecole.nom }}</a> · {{ item.ecole.ville }}</p>
          </div>
          <div class="header-actions">
            <a class="btn outline" [routerLink]="['/catalogue/ecoles', item.ecole.id]">Voir l’école</a>
            <button class="btn outline" type="button" (click)="toggleCompare(item.id)"
              [disabled]="!selection.contains('filieres', item.id) && selection.isFull('filieres')">
              {{ selection.contains('filieres', item.id) ? 'Retirer de la comparaison' : 'Ajouter à la comparaison' }}
            </button>
            @if (selection.ids('filieres').length >= 2) {
              <button class="btn primary" type="button" (click)="openComparison('filieres')">Comparer ({{ selection.ids('filieres').length }})</button>
            }
          </div>
        </header>

        <div class="parent-school">
          <span class="badge" [class.private]="item.ecole.statut === 'PRIVE'">{{ item.ecole.statut === 'PUBLIC' ? 'École publique' : 'École privée' }}</span>
          <strong>{{ item.ecole.nom }}</strong><span>{{ item.ecole.ville }}</span>
          <span>Frais annuels : {{ formatFees(item.ecole.fraisScolaire) }}</span>
        </div>

        <section class="content-section" aria-labelledby="formations-title">
          <div class="section-heading"><div><p class="eyebrow">Parcours disponibles</p><h2 id="formations-title">Formations</h2></div></div>
          @if (!item.formations.length) {
            <div class="state-card compact">Aucune formation détaillée n’est renseignée pour cette filière.</div>
          } @else {
            <div class="formation-grid">
              @for (formation of item.formations; track formation.id) {
                <ng-container *ngTemplateOutlet="formationTemplate; context: { $implicit: formation }"></ng-container>
              }
            </div>
          }
        </section>
        }
      }

      <ng-template #formationTemplate let-formation>
        <article class="formation-card">
          <div class="formation-heading">
            <div><h4>{{ formation.nom }}</h4><p>{{ formation.niveau || 'Niveau non renseigné' }}@if (formation.duree) { · {{ formation.duree }} an{{ formation.duree > 1 ? 's' : '' }} }</p></div>
          </div>
          @if (formation.description) { <p class="description">{{ formation.description }}</p> }
          @if (formation.critere; as criteria) {
            <div class="criteria">
              @if (criteria.moyenneMin !== null) { <p><span>Moyenne minimale</span><strong>{{ criteria.moyenneMin }} / 20</strong></p> }
              @if (criteria.matieresCle.length) {
                <div><span>Matières clés</span><ul>@for (subject of criteria.matieresCle; track subject) { <li>{{ subject }}</li> }</ul></div>
              }
            </div>
          }
        </article>
      </ng-template>
    </section>
  `,
  styles: [`
    :host { display:block; color:var(--navy); }
    .detail-page { padding:34px 0 80px; }
    .breadcrumb { display:flex; flex-wrap:wrap; align-items:center; gap:8px; margin-bottom:22px; color:var(--muted); font-size:13px; }
    .breadcrumb a { color:var(--teal-dark); font-weight:700; }
    .breadcrumb a:hover { text-decoration:underline; text-underline-offset:3px; }
    .breadcrumb [aria-current="page"] { overflow:hidden; max-width:48ch; color:var(--navy); font-weight:700; text-overflow:ellipsis; white-space:nowrap; }
    .state-actions { display:flex; flex-wrap:wrap; justify-content:center; gap:10px; }
    .detail-header { display:flex; align-items:flex-end; justify-content:space-between; gap:24px; padding:28px; border:1px solid var(--line); border-radius:22px; background:radial-gradient(500px 220px at 90% 0,rgba(27,127,158,.1),transparent 70%),#fff; box-shadow:0 16px 48px rgba(14,31,77,.06); }
    .eyebrow { margin:0 0 8px; color:var(--teal); font-size:12px; font-weight:800; letter-spacing:.12em; text-transform:uppercase; }
    h1 { margin:0; font-size:clamp(30px,5vw,44px); line-height:1.12; letter-spacing:-.04em; }
    .title-row { display:flex; align-items:center; flex-wrap:wrap; gap:12px; }
    .subtitle { margin:12px 0 0; color:var(--muted); line-height:1.6; }
    .subtitle span { color:var(--teal); }
    .subtitle a { color:var(--teal-dark); font-weight:700; text-decoration:underline; text-underline-offset:3px; }
    .badge { display:inline-flex; width:max-content; padding:6px 11px; border-radius:999px; background:var(--mint); color:#105744; font-size:12px; font-weight:800; }
    .badge.private { background:#fff1df; color:#8a4c08; }
    .header-actions { display:flex; flex-wrap:wrap; justify-content:flex-end; gap:9px; }
    .header-actions .btn { padding:10px 13px; font-size:13px; }
    .summary-grid { display:grid; grid-template-columns:repeat(4,minmax(0,1fr)); gap:14px; margin-top:18px; }
    .summary-card { display:flex; flex-direction:column; gap:9px; padding:18px; border:1px solid var(--line); border-radius:15px; background:#fff; }
    .summary-card span { color:var(--muted); font-size:12px; }
    .summary-card strong { overflow-wrap:anywhere; font-size:15px; }
    .content-section { margin-top:42px; }
    .section-heading { display:flex; align-items:end; justify-content:space-between; gap:18px; margin-bottom:18px; }
    .section-heading h2 { margin:0; font-size:clamp(24px,3vw,30px); letter-spacing:-.03em; }
    .program-groups { display:grid; gap:18px; }
    .program-group { padding:22px; border:1px solid var(--line); border-radius:18px; background:linear-gradient(180deg,#fff,#fbfcff); }
    .program-group h3 { margin:0 0 16px; font-size:20px; }
    .formation-grid { display:grid; grid-template-columns:repeat(2,minmax(0,1fr)); gap:14px; }
    .formation-card { padding:18px; border:1px solid var(--line); border-radius:14px; background:#fff; }
    .formation-card h4 { margin:0; font-size:16px; }
    .formation-heading p { margin:6px 0 0; color:var(--teal-dark); font-size:13px; font-weight:700; }
    .description { color:var(--muted); font-size:14px; line-height:1.65; white-space:pre-line; }
    .criteria { padding-top:12px; margin-top:14px; border-top:1px solid var(--line); }
    .criteria p { display:flex; justify-content:space-between; gap:12px; margin:0 0 10px; font-size:13px; }
    .criteria span { color:var(--muted); }
    .criteria ul { display:flex; flex-wrap:wrap; gap:7px; padding:0; margin:9px 0 0; list-style:none; }
    .criteria li { padding:5px 9px; border-radius:999px; background:#eef4fb; color:var(--navy); font-size:12px; }
    .parent-school { display:flex; align-items:center; flex-wrap:wrap; gap:12px; padding:16px 18px; margin-top:16px; border:1px solid var(--line); border-radius:14px; background:#fff; color:var(--muted); font-size:13px; }
    .parent-school strong { color:var(--navy); }
    .muted { color:var(--muted); }
    .state-card { padding:38px 20px; border:1px solid var(--line); border-radius:18px; background:#fff; text-align:center; color:var(--muted); }
    .state-card h1 { margin-bottom:10px; color:var(--navy); font-size:28px; }
    .state-card p { margin:0 auto 18px; max-width:560px; line-height:1.6; }
    .state-card.compact { padding:20px; text-align:left; }
    .loader { display:inline-block; width:15px; height:15px; margin-right:10px; border:2px solid var(--line); border-top-color:var(--teal); border-radius:50%; vertical-align:-3px; animation:spin .8s linear infinite; }
    @keyframes spin { to { transform:rotate(360deg); } }
    @media(max-width:850px) { .detail-header { align-items:flex-start; flex-direction:column; } .header-actions { justify-content:flex-start; } .summary-grid { grid-template-columns:repeat(2,minmax(0,1fr)); } }
    @media(max-width:600px) { .detail-page { padding:26px 0 52px; } .detail-header { padding:20px; border-radius:17px; } .header-actions { width:100%; } .header-actions .btn { flex:1; justify-content:center; } .summary-grid,.formation-grid { grid-template-columns:1fr; } .program-group { padding:16px; } .parent-school { align-items:flex-start; flex-direction:column; gap:8px; } }
    @media(prefers-reduced-motion:reduce) { .loader { animation:none; } }
  `],
})
export class CatalogDetailComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly catalog = inject(CatalogService);
  readonly selection = inject(ComparisonSelectionService);
  readonly kind: CatalogKind = this.route.snapshot.data['kind'] === 'filieres' ? 'filieres' : 'ecoles';
  readonly loading = signal(true);
  readonly error = signal('');
  readonly notFound = signal(false);
  readonly school = signal<EcoleDetail | null>(null);
  readonly program = signal<FiliereDetail | null>(null);
  readonly currentName = computed(() => (this.kind === 'ecoles' ? this.school()?.nom : this.program()?.nom) ?? '');
  lastId: number | null = null;

  ngOnInit(): void {
    this.route.paramMap.subscribe((params) => {
      const id = Number(params.get('id'));
      if (!Number.isSafeInteger(id) || id < 1) {
        this.lastId = null;
        this.loading.set(false);
        this.notFound.set(true);
        this.error.set('L’identifiant demandé est invalide.');
        return;
      }
      this.load(id);
    });
  }

  retry(): void {
    if (this.lastId !== null) this.load(this.lastId);
  }

  toggleCompare(id: number): void {
    this.selection.toggle(this.kind, id);
  }

  openComparison(kind: CatalogKind): void {
    const ids = this.selection.ids(kind);
    if (ids.length >= 2) this.router.navigate(['/catalogue/comparer', kind], { queryParams: { ids: ids.join(',') } });
  }

  formatFees(amount: number | null): string {
    if (amount === null) return 'Non renseignés';
    return new Intl.NumberFormat('fr-MA', { style: 'currency', currency: 'MAD', maximumFractionDigits: 0 }).format(amount);
  }

  private load(id: number): void {
    this.lastId = id;
    this.loading.set(true);
    this.error.set('');
    this.notFound.set(false);
    if (this.kind === 'ecoles') {
      this.catalog.ecole(id).pipe(finalize(() => this.loading.set(false))).subscribe({
        next: (result) => this.school.set(result),
        error: (error: unknown) => this.handleError(error),
      });
    } else {
      this.catalog.filiere(id).pipe(finalize(() => this.loading.set(false))).subscribe({
        next: (result) => this.program.set(result),
        error: (error: unknown) => this.handleError(error),
      });
    }
  }

  private handleError(error: unknown): void {
    if (error instanceof HttpErrorResponse && error.status === 404) {
      this.notFound.set(true);
      this.error.set('Cette fiche n’existe pas ou n’est plus disponible.');
      return;
    }
    this.error.set('Une erreur est survenue pendant le chargement. Vérifie que le backend catalogue est démarré, puis réessaie.');
  }
}
