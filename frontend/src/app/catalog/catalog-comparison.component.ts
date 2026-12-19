import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { CatalogKind, EcoleDetail, FiliereDetail } from './catalog.models';
import { CatalogService } from './catalog.service';
import { ComparisonSelectionService } from './comparison-selection.service';

interface CritereComparaison {
  source: string;
  moyenneMin: number | null;
  matieresCle: string[];
}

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
          <div class="state-actions">
            @if (retryable()) {
              <button class="btn primary" type="button" (click)="retry()">Réessayer</button>
            }
            <a class="btn" [class.primary]="!retryable()" [class.outline]="retryable()" [routerLink]="['/catalogue', kind]">Retourner au catalogue</a>
          </div>
        </div>
      } @else if (kind === 'ecoles') {
        <div class="table-wrapper">
          <table class="comparison-table">
            <caption class="sr-only">Comparaison de {{ schools().length }} écoles d’ingénieurs</caption>
            <thead>
              <tr>
                <th scope="col" class="criteria-col">Critère</th>
                @for (school of schools(); track school.id) {
                  <th scope="col">
                    <div class="entity-head">
                      <div class="entity-top">
                        <span class="badge" [class.private]="school.statut === 'PRIVE'">{{ school.statut === 'PUBLIC' ? 'Public' : 'Privé' }}</span>
                        <button class="remove" type="button" (click)="remove(school.id)" [attr.aria-label]="'Retirer ' + school.nom">×</button>
                      </div>
                      <span class="entity-name">{{ school.nom }}</span>
                    </div>
                  </th>
                }
              </tr>
            </thead>
            <tbody>
              <tr>
                <th scope="row">Ville</th>
                @for (school of schools(); track school.id) { <td>{{ school.ville }}</td> }
              </tr>
              <tr>
                <th scope="row">Type de concours</th>
                @for (school of schools(); track school.id) { <td>{{ school.typeConcours || 'Non renseigné' }}</td> }
              </tr>
              <tr>
                <th scope="row">Frais annuels</th>
                @for (school of schools(); track school.id) { <td>{{ formatFees(school.fraisScolaire) }}</td> }
              </tr>
              <tr>
                <th scope="row">Nombre de filières</th>
                @for (school of schools(); track school.id) { <td>{{ school.filieres.length }}</td> }
              </tr>
              <tr>
                <th scope="row">Filières et formations</th>
                @for (school of schools(); track school.id) {
                  <td>
                    @if (school.filieres.length) {
                      <ul class="compact-list">
                        @for (program of school.filieres; track program.id) {
                          <li>
                            <strong>{{ program.nom }}</strong>
                            @if (program.formations.length) {
                              <ul>
                                @for (formation of program.formations; track formation.id) {
                                  <li>{{ formation.nom }} <span>{{ formation.niveau || 'Niveau non renseigné' }}</span></li>
                                }
                              </ul>
                            }
                          </li>
                        }
                      </ul>
                    } @else {
                      <span class="muted">Non renseigné</span>
                    }
                  </td>
                }
              </tr>
              <tr>
                <th scope="row">Critères d’admission</th>
                @for (school of schools(); track school.id) {
                  <td>
                    @if (ecoleCriteria(school).length) {
                      <ul class="compact-list">
                        @for (criteria of ecoleCriteria(school); track $index) {
                          <li>
                            <strong>{{ criteria.source }}</strong>
                            @if (criteria.moyenneMin !== null) { <span>Moyenne minimale : {{ criteria.moyenneMin }} / 20</span> }
                            @if (criteria.matieresCle.length) { <span>Matières clés : {{ criteria.matieresCle.join(', ') }}</span> }
                          </li>
                        }
                      </ul>
                    } @else {
                      <span class="muted">Non renseigné</span>
                    }
                  </td>
                }
              </tr>
              <tr>
                <th scope="row">Fiche complète</th>
                @for (school of schools(); track school.id) {
                  <td><a class="detail-link" [routerLink]="['/catalogue/ecoles', school.id]">Voir la fiche →</a></td>
                }
              </tr>
            </tbody>
          </table>
        </div>

        <div class="comparison-cards">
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
              <section class="nested">
                <h3>Critères d’admission</h3>
                @if (ecoleCriteria(school).length) {
                  @for (criteria of ecoleCriteria(school); track $index) {
                    <div class="program"><strong>{{ criteria.source }}</strong>
                      @if (criteria.moyenneMin !== null) { <p>Moyenne minimale : {{ criteria.moyenneMin }} / 20</p> }
                      @if (criteria.matieresCle.length) { <p>Matières clés : {{ criteria.matieresCle.join(', ') }}</p> }
                    </div>
                  }
                } @else { <p class="muted">Non renseigné</p> }
              </section>
              <a class="detail-link" [routerLink]="['/catalogue/ecoles', school.id]">Voir la fiche complète →</a>
            </article>
          }
        </div>
      } @else {
        <div class="table-wrapper">
          <table class="comparison-table">
            <caption class="sr-only">Comparaison de {{ programs().length }} filières</caption>
            <thead>
              <tr>
                <th scope="col" class="criteria-col">Critère</th>
                @for (program of programs(); track program.id) {
                  <th scope="col">
                    <div class="entity-head">
                      <div class="entity-top">
                        <span class="badge">Filière</span>
                        <button class="remove" type="button" (click)="remove(program.id)" [attr.aria-label]="'Retirer ' + program.nom">×</button>
                      </div>
                      <span class="entity-name">{{ program.nom }}</span>
                    </div>
                  </th>
                }
              </tr>
            </thead>
            <tbody>
              <tr>
                <th scope="row">École</th>
                @for (program of programs(); track program.id) { <td>{{ program.ecole.nom }}</td> }
              </tr>
              <tr>
                <th scope="row">Ville</th>
                @for (program of programs(); track program.id) { <td>{{ program.ecole.ville }}</td> }
              </tr>
              <tr>
                <th scope="row">Statut</th>
                @for (program of programs(); track program.id) { <td>{{ program.ecole.statut === 'PUBLIC' ? 'Publique' : 'Privée' }}</td> }
              </tr>
              <tr>
                <th scope="row">Frais annuels</th>
                @for (program of programs(); track program.id) { <td>{{ formatFees(program.ecole.fraisScolaire) }}</td> }
              </tr>
              <tr>
                <th scope="row">Formations</th>
                @for (program of programs(); track program.id) {
                  <td>
                    @if (program.formations.length) {
                      <ul class="compact-list">
                        @for (formation of program.formations; track formation.id) {
                          <li>
                            <strong>{{ formation.nom }}</strong>
                            <span>{{ formation.niveau || 'Niveau non renseigné' }}@if (formation.duree) { · {{ formation.duree }} an{{ formation.duree > 1 ? 's' : '' }} }</span>
                          </li>
                        }
                      </ul>
                    } @else {
                      <span class="muted">Non renseigné</span>
                    }
                  </td>
                }
              </tr>
              <tr>
                <th scope="row">Critères d’admission</th>
                @for (program of programs(); track program.id) {
                  <td>
                    @if (filiereCriteria(program).length) {
                      <ul class="compact-list">
                        @for (criteria of filiereCriteria(program); track $index) {
                          <li>
                            <strong>{{ criteria.source }}</strong>
                            @if (criteria.moyenneMin !== null) { <span>Moyenne minimale : {{ criteria.moyenneMin }} / 20</span> }
                            @if (criteria.matieresCle.length) { <span>Matières clés : {{ criteria.matieresCle.join(', ') }}</span> }
                          </li>
                        }
                      </ul>
                    } @else {
                      <span class="muted">Non renseigné</span>
                    }
                  </td>
                }
              </tr>
              <tr>
                <th scope="row">Fiche complète</th>
                @for (program of programs(); track program.id) {
                  <td><a class="detail-link" [routerLink]="['/catalogue/filieres', program.id]">Voir la fiche →</a></td>
                }
              </tr>
            </tbody>
          </table>
        </div>

        <div class="comparison-cards">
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
                <h3>Formations</h3>
                @if (program.formations.length) {
                  @for (formation of program.formations; track formation.id) {
                    <div class="program"><strong>{{ formation.nom }}</strong>
                      <p>{{ formation.niveau || 'Niveau non renseigné' }}@if (formation.duree) { · {{ formation.duree }} an{{ formation.duree > 1 ? 's' : '' }} }</p>
                    </div>
                  }
                } @else { <p class="muted">Non renseigné</p> }
              </section>
              <section class="nested">
                <h3>Critères d’admission</h3>
                @if (filiereCriteria(program).length) {
                  @for (criteria of filiereCriteria(program); track $index) {
                    <div class="program"><strong>{{ criteria.source }}</strong>
                      @if (criteria.moyenneMin !== null) { <p>Moyenne minimale : {{ criteria.moyenneMin }} / 20</p> }
                      @if (criteria.matieresCle.length) { <p>Matières clés : {{ criteria.matieresCle.join(', ') }}</p> }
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
    .sr-only { position:absolute; width:1px; height:1px; padding:0; margin:-1px; overflow:hidden; clip:rect(0,0,0,0); white-space:nowrap; border:0; }
    .table-wrapper { overflow-x:auto; border:1px solid var(--line); border-radius:18px; background:#fff; box-shadow:0 14px 40px rgba(14,31,77,.05); }
    .comparison-table { width:100%; min-width:640px; border-collapse:collapse; font-size:13px; text-align:left; }
    .comparison-table th,.comparison-table td { padding:14px 16px; border-bottom:1px solid var(--line); vertical-align:top; }
    .comparison-table thead th { background:#f6f9ff; font-weight:700; }
    .comparison-table tbody th[scope="row"] { width:180px; background:#fbfcff; color:var(--muted); font-weight:600; }
    .comparison-table tbody tr:last-child th,.comparison-table tbody tr:last-child td { border-bottom:0; }
    .criteria-col { width:180px; color:var(--muted); }
    .entity-head { display:flex; flex-direction:column; gap:8px; }
    .entity-top { display:flex; align-items:center; justify-content:space-between; gap:8px; }
    .entity-name { font-size:16px; line-height:1.3; letter-spacing:-.01em; }
    .badge { display:inline-flex; width:max-content; padding:6px 11px; border-radius:999px; background:var(--mint); color:#105744; font-size:12px; font-weight:800; }
    .badge.private { background:#fff1df; color:#8a4c08; }
    .remove { width:30px; height:30px; border:1px solid var(--line); border-radius:50%; background:#fff; color:var(--muted); font-size:20px; line-height:1; }
    .remove:hover { border-color:rgba(27,127,158,.45); color:var(--teal-dark); }
    .compact-list { display:grid; gap:8px; padding:0; margin:0; list-style:none; }
    .compact-list ul { display:grid; gap:4px; padding:0 0 0 12px; margin:4px 0 0; list-style:none; }
    .compact-list li span { display:block; color:var(--muted); font-size:12px; }
    .compact-list>li { padding:0; }
    .compact-list>li+li { padding-top:8px; border-top:1px dashed var(--line); }
    .muted { color:var(--muted); font-size:13px; }
    .detail-link { color:var(--teal-dark); font-size:13px; font-weight:800; }
    .comparison-cards { display:none; grid-template-columns:repeat(auto-fit,minmax(260px,1fr)); gap:16px; }
    .comparison-card { display:flex; flex-direction:column; min-width:0; padding:20px; border:1px solid var(--line); border-radius:18px; background:#fff; box-shadow:0 14px 40px rgba(14,31,77,.05); }
    .card-heading { display:flex; justify-content:space-between; align-items:center; }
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
    .comparison-card .detail-link { margin-top:auto; padding-top:16px; }
    .bottom-actions { display:flex; justify-content:center; margin-top:24px; }
    .state-actions { display:flex; flex-wrap:wrap; justify-content:center; gap:10px; }
    .state-card { padding:38px 20px; border:1px solid var(--line); border-radius:18px; background:#fff; text-align:center; color:var(--muted); }
    .state-card h2 { margin:0 0 8px; color:var(--navy); }
    .state-card p { margin:0 auto 18px; max-width:560px; line-height:1.6; }
    .loader { display:inline-block; width:15px; height:15px; margin-right:10px; border:2px solid var(--line); border-top-color:var(--teal); border-radius:50%; vertical-align:-3px; animation:spin .8s linear infinite; }
    @keyframes spin { to { transform:rotate(360deg); } }
    @media(max-width:760px) {
      .compare-page { padding:26px 0 52px; }
      .table-wrapper { display:none; }
      .comparison-cards { display:grid; grid-template-columns:1fr; }
    }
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
  readonly retryable = signal(false);
  readonly schools = signal<EcoleDetail[]>([]);
  readonly programs = signal<FiliereDetail[]>([]);
  private currentIds: number[] = [];

  ngOnInit(): void {
    this.route.queryParamMap.subscribe((params) => this.load(params.get('ids') ?? ''));
  }

  retry(): void {
    if (this.retryable() && this.currentIds.length) this.load(this.currentIds.join(','));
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

  ecoleCriteria(school: EcoleDetail): CritereComparaison[] {
    return school.filieres.flatMap((filiere) =>
      filiere.formations
        .filter((formation) => this.hasCriteria(formation))
        .map((formation) => ({
          source: `${filiere.nom} · ${formation.nom}`,
          moyenneMin: formation.critere?.moyenneMin ?? null,
          matieresCle: formation.critere?.matieresCle ?? [],
        })),
    );
  }

  filiereCriteria(program: FiliereDetail): CritereComparaison[] {
    return program.formations
      .filter((formation) => this.hasCriteria(formation))
      .map((formation) => ({
        source: formation.nom,
        moyenneMin: formation.critere?.moyenneMin ?? null,
        matieresCle: formation.critere?.matieresCle ?? [],
      }));
  }

  formatFees(amount: number | null): string {
    if (amount === null) return 'Non renseignés';
    return new Intl.NumberFormat('fr-MA', { style: 'currency', currency: 'MAD', maximumFractionDigits: 0 }).format(amount);
  }

  private hasCriteria(formation: { critere: { moyenneMin: number | null; matieresCle: string[] } | null }): boolean {
    if (!formation.critere) return false;
    return formation.critere.moyenneMin !== null || formation.critere.matieresCle.length > 0;
  }

  private load(rawIds: string): void {
    const parsed = rawIds.split(',').map((value) => Number(value));
    const ids = [...new Set(parsed)];
    if (ids.length < 2 || ids.length > 3 || ids.some((id) => !Number.isSafeInteger(id) || id < 1) || ids.length !== parsed.length) {
      this.retryable.set(false);
      this.error.set('Choisis deux ou trois éléments distincts dans le catalogue pour les comparer.');
      this.loading.set(false);
      return;
    }
    this.currentIds = ids;
    this.retryable.set(false);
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
      this.retryable.set(false);
      this.error.set('Un ou plusieurs éléments sélectionnés ne sont plus disponibles. Retourne au catalogue pour refaire ton choix.');
      return;
    }
    if (error instanceof HttpErrorResponse && error.status === 400) {
      this.retryable.set(false);
      this.error.set('La comparaison attend deux ou trois identifiants distincts. Retourne au catalogue et ajuste ta sélection.');
      return;
    }
    this.retryable.set(true);
    this.error.set('Une erreur est survenue pendant la comparaison. Vérifie que le backend catalogue est démarré, puis réessaie.');
  }
}
