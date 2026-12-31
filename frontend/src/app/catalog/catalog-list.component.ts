import { Component, OnInit, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { CatalogService } from './catalog.service';
import { ComparisonSelectionService } from './comparison-selection.service';
import { CatalogFilters, CatalogKind, EcoleResume, FiliereResume, PageResult, StatutEcole } from './catalog.models';

@Component({
  selector: 'app-catalog-list',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  template: `
    <section class="catalog-page container">
      <header class="page-heading">
        <div class="heading-copy">
          <h1>{{ kind === 'ecoles' ? 'Écoles d’ingénieurs' : 'Filières' }}</h1>
        </div>
        <nav class="catalog-tabs" aria-label="Type de catalogue">
          <a routerLink="/catalogue/ecoles" queryParamsHandling="preserve"
            [class.active]="kind === 'ecoles'" [attr.aria-current]="kind === 'ecoles' ? 'page' : null">Écoles</a>
          <a routerLink="/catalogue/filieres" queryParamsHandling="preserve"
            [class.active]="kind === 'filieres'" [attr.aria-current]="kind === 'filieres' ? 'page' : null">Filières</a>
        </nav>
      </header>

      <form class="filter-panel" [formGroup]="filtersForm" (ngSubmit)="applyFilters()">
        <div class="search-row" role="search">
          <label class="search-box">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
              <circle cx="11" cy="11" r="7" /><path d="m20 20-3.2-3.2" />
            </svg>
            <input
              formControlName="nom"
              type="search"
              autocomplete="off"
              [attr.aria-label]="kind === 'ecoles' ? 'Rechercher une école' : 'Rechercher une filière'"
              [placeholder]="kind === 'ecoles' ? 'Rechercher une école…' : 'Rechercher une filière…'"
            />
          </label>
          <button class="btn primary search-submit" type="submit">Rechercher</button>
        </div>

        <div class="filter-bar">
          <button
            type="button"
            class="filter-toggle"
            (click)="basculerFiltres()"
            [attr.aria-expanded]="filtresOuverts()"
            aria-controls="catalog-filters"
          >
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
              <path d="M3 5h18l-7 8v5l-4 2v-7L3 5Z" />
            </svg>
            {{ filtresOuverts() ? 'Masquer les filtres' : 'Filtres' }}
            @if (nombreFiltresActifs > 0) {
              <span class="filter-count">{{ nombreFiltresActifs }}</span>
            }
          </button>
          @if (nombreFiltresActifs > 0) {
            <span class="filter-active" aria-live="polite">
              {{ nombreFiltresActifs }} filtre{{ nombreFiltresActifs > 1 ? 's' : '' }} actif{{ nombreFiltresActifs > 1 ? 's' : '' }}
            </span>
          }
        </div>

        @if (filtresOuverts()) {
        <div class="filter-body" id="catalog-filters">
        <div class="filter-heading">
          <div><h2>Affiner la recherche</h2><p>Les critères sélectionnés sont combinés.</p></div>
          <button class="text-button" type="button" (click)="clearFilters()">Effacer les filtres</button>
        </div>
        <div class="filter-grid">
          <label class="field">
            <span>Statut</span>
            <select formControlName="statut">
              <option value="">Tous</option>
              <option value="PUBLIC">Public</option>
              <option value="PRIVE">Privé</option>
            </select>
          </label>
          <label class="field">
            <span>Ville</span>
            <input formControlName="ville" type="text" placeholder="Ex. Rabat" autocomplete="address-level2">
          </label>
          <label class="field">
            <span>Filière</span>
            <input formControlName="filiere" type="text" placeholder="Ex. Informatique">
          </label>
          <label class="field">
            <span>Frais maximum (DH/an)</span>
            <input formControlName="fraisMax" type="number" min="0" step="1000" inputmode="numeric" placeholder="Sans limite">
          </label>
          <label class="field">
            <span>Niveau de formation</span>
            <input formControlName="niveau" type="text" placeholder="Ex. Cycle ingénieur">
          </label>
          <label class="field">
            <span>Trier par</span>
            <select formControlName="sort">
              @if (kind === 'ecoles') {
                <option value="nom,asc">Nom (A à Z)</option>
                <option value="nom,desc">Nom (Z à A)</option>
                <option value="ville,asc">Ville (A à Z)</option>
                <option value="fraisScolaire,asc">Frais (croissants)</option>
                <option value="fraisScolaire,desc">Frais (décroissants)</option>
              } @else {
                <option value="nom,asc">Nom (A à Z)</option>
                <option value="nom,desc">Nom (Z à A)</option>
              }
            </select>
          </label>
        </div>
        <div class="filter-actions">
          <p>Recherche publique · aucun compte requis</p>
          <button class="btn primary" type="submit">Afficher les résultats</button>
        </div>
        </div>
        }
      </form>

      <section class="results" aria-labelledby="results-title">
        <div class="results-heading">
          <div>
            <h2 id="results-title">Résultats</h2>
            @if (!loading()) { <p class="result-count" aria-live="polite">{{ totalElements }} résultat{{ totalElements === 1 ? '' : 's' }}</p> }
          </div>
          @if (selection.ids(kind).length > 0) {
            <div class="compare-action">
              <span aria-live="polite">{{ selection.ids(kind).length }}/3 sélectionné{{ selection.ids(kind).length > 1 ? 's' : '' }}</span>
              @if (selection.isFull(kind)) { <span class="limit-hint">Limite de 3 atteinte</span> }
              @if (selection.ids(kind).length >= 2) {
                <button class="btn primary" type="button" (click)="compare()">Comparer</button>
              }
            </div>
          }
        </div>

        @if (loading()) {
          <div class="state-card" role="status"><span class="loader" aria-hidden="true"></span>Chargement du catalogue…</div>
        } @else if (error()) {
          <div class="state-card error-state" role="alert">
            <h3>Le catalogue est momentanément indisponible</h3>
            <p>{{ error() }}</p>
            <button class="btn outline" type="button" (click)="reload()">Réessayer</button>
          </div>
        } @else if (kind === 'ecoles' && schools().length === 0 || kind === 'filieres' && programs().length === 0) {
          <div class="state-card">
            <h3>Aucun résultat pour ces critères</h3>
            <p>Modifie ou efface les filtres pour afficher d’autres établissements et formations.</p>
            <button class="btn outline" type="button" (click)="clearFilters()">Effacer les filtres</button>
          </div>
        } @else if (kind === 'ecoles') {
          <div class="card-grid">
            @for (school of schools(); track school.id) {
              <article class="catalog-card">
                <div class="card-topline">
                  <span class="badge" [class.private]="school.statut === 'PRIVE'">{{ school.statut === 'PUBLIC' ? 'Public' : 'Privé' }}</span>
                  <button class="select-button" type="button"
                    [class.selected]="selection.contains('ecoles', school.id)"
                    [disabled]="!selection.contains('ecoles', school.id) && selection.isFull('ecoles')"
                    (click)="toggleSelection('ecoles', school.id)"
                    [attr.aria-label]="(selection.contains('ecoles', school.id) ? 'Retirer ' : 'Ajouter ') + school.nom + (selection.contains('ecoles', school.id) ? ' de' : ' à') + ' la comparaison'"
                    [attr.aria-pressed]="selection.contains('ecoles', school.id)">
                    {{ selection.contains('ecoles', school.id) ? 'Sélectionnée ✓' : 'Comparer +' }}
                  </button>
                </div>
                <h3>{{ school.nom }}</h3>
                <p class="location"><span aria-hidden="true">⌖</span> {{ school.ville }}</p>
                <dl class="facts">
                  <div><dt>Concours</dt><dd>{{ school.typeConcours || 'Non renseigné' }}</dd></div>
                  <div><dt>Frais annuels</dt><dd>{{ formatFees(school.fraisScolaire) }}</dd></div>
                </dl>
                <a class="detail-link" [routerLink]="['/catalogue/ecoles', school.id]">Voir la fiche <span aria-hidden="true">→</span></a>
              </article>
            }
          </div>
        } @else {
          <div class="card-grid">
            @for (program of programs(); track program.id) {
              <article class="catalog-card">
                <div class="card-topline">
                  <span class="badge">Filière</span>
                  <button class="select-button" type="button"
                    [class.selected]="selection.contains('filieres', program.id)"
                    [disabled]="!selection.contains('filieres', program.id) && selection.isFull('filieres')"
                    (click)="toggleSelection('filieres', program.id)"
                    [attr.aria-label]="(selection.contains('filieres', program.id) ? 'Retirer ' : 'Ajouter ') + program.nom + (selection.contains('filieres', program.id) ? ' de' : ' à') + ' la comparaison'"
                    [attr.aria-pressed]="selection.contains('filieres', program.id)">
                    {{ selection.contains('filieres', program.id) ? 'Sélectionnée ✓' : 'Comparer +' }}
                  </button>
                </div>
                <h3>{{ program.nom }}</h3>
                <p class="school-name">{{ program.ecole.nom }}</p>
                <p class="location"><span aria-hidden="true">⌖</span> {{ program.ecole.ville }}</p>
                <dl class="facts">
                  <div><dt>École</dt><dd>{{ program.ecole.statut === 'PUBLIC' ? 'Publique' : 'Privée' }}</dd></div>
                  <div><dt>Frais annuels</dt><dd>{{ formatFees(program.ecole.fraisScolaire) }}</dd></div>
                </dl>
                <a class="detail-link" [routerLink]="['/catalogue/filieres', program.id]">Voir la fiche <span aria-hidden="true">→</span></a>
              </article>
            }
          </div>
        }

        @if (!loading() && !error() && totalElements > 0) {
          <nav class="pagination" aria-label="Pagination des résultats">
            <div class="pager">
              <button class="btn outline" type="button" (click)="goToPage(pageNumber - 1)" [disabled]="pageNumber === 0">Précédent</button>
              <span>Page {{ pageNumber + 1 }} sur {{ totalPages || 1 }}</span>
              <button class="btn outline" type="button" (click)="goToPage(pageNumber + 1)" [disabled]="pageNumber + 1 >= totalPages">Suivant</button>
            </div>
            <label class="page-size">
              <span>Résultats par page</span>
              <select [value]="pageSize" (change)="changePageSize($event)">
                @for (size of pageSizes; track size) {
                  <option [value]="size">{{ size }}</option>
                }
              </select>
            </label>
          </nav>
        }
      </section>
    </section>
  `,
  styles: [`
    :host { display:block; color:var(--navy); }
    .catalog-page { padding:36px 0 72px; }
    .page-heading { display:flex; flex-wrap:wrap; align-items:flex-end; justify-content:space-between; gap:16px 24px; margin:0 0 22px; }
    .heading-copy { max-width:620px; }
    h1 { margin:0; font-size:clamp(24px,3vw,30px); letter-spacing:-.02em; }
    .page-heading p { margin:8px 0 0; color:var(--muted); line-height:1.6; }
    .catalog-tabs { display:inline-flex; padding:4px; border:1px solid var(--line); border-radius:999px; background:#fff; box-shadow:0 10px 26px -22px rgba(14,31,77,.45); }
    .catalog-tabs a { padding:8px 20px; border-radius:999px; color:var(--muted); font-size:13.5px; font-weight:700; transition:background .2s, color .2s; }
    .catalog-tabs a:hover { color:var(--navy); }
    .catalog-tabs a.active { background:var(--navy); color:#fff; }
    .filter-panel { border:1px solid var(--line); border-radius:20px; background:linear-gradient(180deg,#fff,#fbfcff); box-shadow:0 16px 48px -36px rgba(14,31,77,.5); }
    .search-row { display:flex; flex-wrap:wrap; gap:10px; padding:18px 20px 0; }
    .search-box { flex:1 1 240px; display:flex; align-items:center; gap:9px; min-height:46px; padding:0 15px; border:1px solid #dbe3f2; border-radius:999px; background:#fff; transition:border-color .2s, box-shadow .2s; }
    .search-box:focus-within { border-color:var(--teal); box-shadow:0 0 0 3px rgba(27,127,158,.13); }
    .search-box svg { width:18px; height:18px; flex:none; color:var(--muted); }
    .search-box input { flex:1; min-width:0; padding:12px 0; border:0; outline:none; background:transparent; color:var(--navy); font:inherit; font-size:14px; font-weight:500; }
    .search-box input::placeholder { color:#93a0b8; font-weight:400; }
    .search-submit { padding:11px 22px; border-radius:999px; font-size:14px; justify-content:center; }
    .filter-bar { display:flex; flex-wrap:wrap; align-items:center; gap:10px 12px; padding:12px 20px 16px; }
    .filter-toggle { display:inline-flex; align-items:center; gap:8px; padding:9px 16px; border:1px solid var(--line); border-radius:999px; background:#fff; color:var(--navy); font:inherit; font-size:13.5px; font-weight:700; transition:border-color .2s, background .2s, color .2s; }
    .filter-toggle svg { width:16px; height:16px; }
    .filter-toggle:hover { border-color:rgba(27,127,158,.45); }
    .filter-toggle[aria-expanded="true"] { border-color:rgba(27,127,158,.55); background:#eaf7fb; color:var(--teal-dark); }
    .filter-count { min-width:20px; height:20px; padding:0 6px; display:grid; place-items:center; border-radius:999px; background:var(--navy); color:#fff; font-size:11px; font-weight:800; }
    .filter-active { color:var(--muted); font-size:12.5px; font-weight:600; }
    .filter-body { padding:0 24px 20px; border-top:1px solid var(--line); }
    .filter-body .filter-heading { padding-top:16px; }
    .filter-heading,.results-heading { display:flex; align-items:center; justify-content:space-between; gap:16px; }
    h2 { margin:0; font-size:19px; letter-spacing:-.01em; }
    .filter-heading p,.results-heading p { margin:4px 0 0; color:var(--muted); font-size:13px; }
    .text-button { padding:7px 12px; border:0; border-radius:999px; background:transparent; color:var(--teal-dark); font:inherit; font-size:12.5px; font-weight:700; transition:background .2s; }
    .text-button:hover { background:var(--mint); }
    .filter-grid { display:grid; grid-template-columns:repeat(3,minmax(0,1fr)); gap:14px; margin-top:16px; }
    .field { display:flex; flex-direction:column; gap:6px; color:var(--navy); font-size:12.5px; font-weight:700; }
    .field input,.field select { width:100%; min-height:42px; padding:9px 12px; border:1px solid #dbe3f2; border-radius:10px; outline:none; background:#fff; color:var(--navy); font:inherit; font-size:13.5px; font-weight:500; transition:border-color .2s, box-shadow .2s; }
    .field input::placeholder { color:#93a0b8; font-weight:400; }
    .field input:hover,.field select:hover { border-color:#b9c6dd; }
    .field input:focus,.field select:focus { border-color:var(--teal); box-shadow:0 0 0 3px rgba(27,127,158,.13); }
    .filter-actions { display:flex; align-items:center; justify-content:space-between; gap:12px; padding-top:14px; margin-top:16px; border-top:1px solid var(--line); }
    .filter-actions p { margin:0; color:var(--muted); font-size:12px; }
    .filter-actions .btn { justify-content:center; padding:10px 20px; font-size:14px; border-radius:999px; }
    .results { margin-top:32px; }
    .results-heading { margin-bottom:16px; }
    .results-heading > div { display:flex; flex-wrap:wrap; align-items:center; gap:6px 10px; }
    .results-heading .result-count { display:inline-flex; margin:0; padding:3px 10px; border-radius:999px; background:var(--mint); color:var(--navy); font-size:11.5px; font-weight:700; }
    .compare-action { display:flex; align-items:center; gap:10px; padding:5px 5px 5px 14px; border:1px solid var(--line); border-radius:999px; background:#fff; color:var(--muted); font-size:12.5px; font-weight:700; }
    .compare-action .btn { padding:8px 14px; font-size:12.5px; border-radius:999px; }
    .limit-hint { padding:4px 9px; border-radius:999px; background:#fff1df; color:#8a4c08; font-size:10.5px; font-weight:800; }
    .card-grid { display:grid; grid-template-columns:repeat(3,minmax(0,1fr)); gap:18px; }
    .catalog-card { position:relative; display:flex; flex-direction:column; min-width:0; padding:20px; overflow:hidden; border:1px solid var(--line); border-radius:18px; background:linear-gradient(180deg,#fff,#fbfcff); box-shadow:0 12px 34px -28px rgba(14,31,77,.35); transition:transform .2s, border-color .2s, box-shadow .2s; }
    .catalog-card::before { content:''; position:absolute; inset:0 0 auto 0; height:3px; background:linear-gradient(90deg,var(--navy),var(--teal)); opacity:.75; }
    .catalog-card:hover { transform:translateY(-3px); border-color:rgba(27,127,158,.35); box-shadow:0 24px 48px -32px rgba(14,31,77,.5); }
    .card-topline { display:flex; align-items:center; justify-content:space-between; gap:8px; }
    .badge { display:inline-flex; align-items:center; gap:5px; padding:5px 10px; border-radius:999px; background:var(--mint); color:#105744; font-size:11px; font-weight:800; }
    .badge::before { content:''; width:6px; height:6px; border-radius:50%; background:currentColor; opacity:.7; }
    .badge.private { background:#fff1df; color:#8a4c08; }
    .select-button { padding:6px 11px; border:1px solid var(--line); border-radius:999px; background:#fff; color:var(--navy); font:inherit; font-size:11px; font-weight:700; transition:border-color .2s, background .2s, color .2s; }
    .select-button:hover:not(:disabled) { border-color:rgba(27,127,158,.45); color:var(--teal-dark); }
    .select-button.selected { border-color:var(--teal); background:#eef9f7; color:var(--teal-dark); }
    .select-button:disabled { cursor:not-allowed; opacity:.5; }
    .catalog-card h3 { margin:16px 0 6px; font-size:18px; line-height:1.35; letter-spacing:-.015em; }
    .school-name { margin:0 0 3px; color:var(--navy); font-size:13px; font-weight:600; }
    .location { display:flex; align-items:center; gap:5px; margin:0 0 10px; color:var(--muted); font-size:12.5px; }
    .location span { color:var(--teal); font-size:15px; line-height:1; }
    .facts { display:grid; grid-template-columns:1fr 1fr; gap:10px; margin:6px 0 16px; }
    .facts div { min-width:0; padding:10px 12px; border:1px solid #edf1fb; border-radius:12px; background:#f7f9fe; }
    .facts dt { margin-bottom:3px; color:var(--muted); font-size:10px; font-weight:700; text-transform:uppercase; letter-spacing:.04em; }
    .facts dd { margin:0; overflow-wrap:anywhere; color:var(--navy); font-size:13px; font-weight:700; }
    .detail-link { display:flex; align-items:center; justify-content:space-between; margin-top:auto; padding:10px 14px; border:1px solid var(--line); border-radius:12px; background:#fff; color:var(--teal-dark); font-size:13px; font-weight:700; transition:background .2s, border-color .2s; }
    .detail-link:hover { border-color:#bfe4d8; background:var(--mint); }
    .detail-link span { font-size:17px; transition:transform .2s; }
    .detail-link:hover span { transform:translateX(3px); }
    .state-card { padding:38px 20px; border:1px solid var(--line); border-radius:18px; background:#fff; text-align:center; color:var(--muted); }
    .state-card h3 { margin:0 0 8px; color:var(--navy); }
    .state-card p { margin:0 auto 18px; max-width:560px; line-height:1.6; }
    .error-state { border-color:#f1c7c4; background:#fffafa; }
    .loader { display:inline-block; width:15px; height:15px; margin-right:10px; border:2px solid var(--line); border-top-color:var(--teal); border-radius:50%; vertical-align:-3px; animation:spin .8s linear infinite; }
    @keyframes spin { to { transform:rotate(360deg); } }
    .pagination { display:flex; flex-wrap:wrap; align-items:center; justify-content:center; gap:18px; margin-top:28px; color:var(--muted); font-size:13px; font-weight:700; }
    .pager { display:flex; align-items:center; gap:18px; }
    .pagination .btn { padding:9px 14px; font-size:13px; border-radius:999px; }
    .pagination button:disabled { cursor:not-allowed; opacity:.45; }
    .page-size { display:flex; align-items:center; gap:8px; }
    .page-size select { padding:8px 10px; border:1px solid #ccd6e8; border-radius:10px; background:#fff; color:var(--navy); font:inherit; font-size:13px; font-weight:700; }
    .page-size select:focus { border-color:var(--teal); box-shadow:0 0 0 3px rgba(27,127,158,.13); }
    @media(max-width:900px) { .card-grid { grid-template-columns:repeat(2,minmax(0,1fr)); } .filter-grid { grid-template-columns:repeat(2,minmax(0,1fr)); } }
    @media(max-width:700px) { .page-heading { align-items:flex-start; } }
    @media(max-width:600px) {
      .catalog-page { padding:28px 0 52px; }
      .filter-panel { border-radius:15px; }
      .search-row { padding:14px 14px 0; }
      .search-submit { width:100%; }
      .filter-bar { padding:10px 14px 14px; }
      .filter-body { padding:0 14px 16px; }
      .filter-heading,.results-heading { align-items:flex-start; flex-wrap:wrap; }
      .filter-grid,.card-grid { grid-template-columns:1fr; }
      .filter-actions { align-items:stretch; flex-direction:column; }
      .filter-actions .btn { width:100%; }
      .compare-action { flex-wrap:wrap; justify-content:flex-end; padding:8px 10px; border-radius:14px; }
      .pagination { gap:8px; }
      .pager { flex-wrap:wrap; justify-content:center; gap:8px; }
      .pagination .btn { padding:8px 10px; }
    }
    @media(prefers-reduced-motion:reduce) { .loader { animation:none; } .catalog-card,.detail-link span { transition:none; } }
  `],
})
export class CatalogListComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly catalog = inject(CatalogService);
  readonly selection = inject(ComparisonSelectionService);
  readonly kind: CatalogKind = this.route.snapshot.data['kind'] === 'filieres' ? 'filieres' : 'ecoles';
  readonly loading = signal(false);
  readonly error = signal('');
  readonly filtresOuverts = signal(false);
  readonly schools = signal<EcoleResume[]>([]);
  readonly programs = signal<FiliereResume[]>([]);
  readonly filtersForm = new FormGroup({
    nom: new FormControl('', { nonNullable: true }),
    statut: new FormControl<'' | StatutEcole>('', { nonNullable: true }),
    ville: new FormControl('', { nonNullable: true }),
    filiere: new FormControl('', { nonNullable: true }),
    fraisMax: new FormControl<number | null>(null),
    niveau: new FormControl('', { nonNullable: true }),
    sort: new FormControl('nom,asc', { nonNullable: true }),
  });
  pageNumber = 0;
  totalPages = 0;
  totalElements = 0;
  pageSize = 20;
  readonly pageSizes = [10, 20, 50, 100];

  ngOnInit(): void {
    this.route.queryParamMap.subscribe((params) => {
      const statut = params.get('statut');
      const fraisMax = Number(params.get('fraisMax'));
      const page = Number(params.get('page'));
      const size = Number(params.get('size'));
      const sort = params.get('sort') || 'nom,asc';
      this.pageNumber = Number.isInteger(page) && page >= 0 ? page : 0;
      this.pageSize = Number.isInteger(size) && size > 0 && size <= 100 ? size : 20;
      this.filtresOuverts.set(
        ['statut', 'ville', 'filiere', 'fraisMax', 'niveau'].some((cle) => (params.get(cle) ?? '').trim() !== ''),
      );
      this.filtersForm.patchValue({
        nom: params.get('nom') ?? '',
        statut: statut === 'PUBLIC' || statut === 'PRIVE' ? statut : '',
        ville: params.get('ville') ?? '',
        filiere: params.get('filiere') ?? '',
        fraisMax: Number.isFinite(fraisMax) && params.has('fraisMax') ? fraisMax : null,
        niveau: params.get('niveau') ?? '',
        sort,
      }, { emitEvent: false });
      this.load({
        nom: this.filtersForm.controls.nom.value,
        statut: this.filtersForm.controls.statut.value,
        ville: this.filtersForm.controls.ville.value,
        filiere: this.filtersForm.controls.filiere.value,
        fraisMax: this.filtersForm.controls.fraisMax.value ?? '',
        niveau: this.filtersForm.controls.niveau.value,
        page: this.pageNumber,
        size: this.pageSize,
        sort,
      });
    });
  }

  get nombreFiltresActifs(): number {
    const valeurs = this.filtersForm.getRawValue();
    let total = 0;
    if (valeurs.statut) total++;
    if (valeurs.ville.trim()) total++;
    if (valeurs.filiere.trim()) total++;
    if (valeurs.fraisMax !== null) total++;
    if (valeurs.niveau.trim()) total++;
    return total;
  }

  basculerFiltres(): void {
    this.filtresOuverts.update((ouvert) => !ouvert);
  }

  applyFilters(): void {
    const form = this.filtersForm.getRawValue();
    const queryParams: Record<string, string | number> = {
      page: 0,
      size: this.pageSize,
      sort: form.sort,
    };
    if (form.nom.trim()) queryParams['nom'] = form.nom.trim();
    if (form.statut) queryParams['statut'] = form.statut;
    if (form.ville.trim()) queryParams['ville'] = form.ville.trim();
    if (form.filiere.trim()) queryParams['filiere'] = form.filiere.trim();
    if (form.fraisMax !== null) queryParams['fraisMax'] = form.fraisMax;
    if (form.niveau.trim()) queryParams['niveau'] = form.niveau.trim();
    this.router.navigate([], { relativeTo: this.route, queryParams });
  }

  clearFilters(): void {
    this.filtersForm.reset({ nom: '', statut: '', ville: '', filiere: '', fraisMax: null, niveau: '', sort: 'nom,asc' });
    this.router.navigate([], { relativeTo: this.route, queryParams: { page: 0, size: this.pageSize, sort: 'nom,asc' } });
  }

  reload(): void {
    const params = this.route.snapshot.queryParamMap;
    const statut = params.get('statut');
    const frais = params.get('fraisMax');
    this.load({
      nom: params.get('nom') ?? '',
      statut: statut === 'PUBLIC' || statut === 'PRIVE' ? statut : '',
      ville: params.get('ville') ?? '',
      filiere: params.get('filiere') ?? '',
      fraisMax: frais === null ? '' : Number(frais),
      niveau: params.get('niveau') ?? '',
      page: this.pageNumber,
      size: this.pageSize,
      sort: params.get('sort') ?? 'nom,asc',
    });
  }

  goToPage(page: number): void {
    this.router.navigate([], {
      relativeTo: this.route,
      queryParams: { ...this.route.snapshot.queryParams, page },
    });
  }

  changePageSize(event: Event): void {
    const value = Number((event.target as HTMLSelectElement).value);
    const size = Number.isInteger(value) && value > 0 && value <= 100 ? value : 20;
    this.router.navigate([], {
      relativeTo: this.route,
      queryParams: { ...this.route.snapshot.queryParams, page: 0, size },
    });
  }

  toggleSelection(kind: CatalogKind, id: number): void {
    this.selection.toggle(kind, id);
  }

  compare(): void {
    const ids = this.selection.ids(this.kind);
    if (ids.length < 2) return;
    this.router.navigate(['/catalogue/comparer', this.kind], { queryParams: { ids: ids.join(',') } });
  }

  formatFees(amount: number | null): string {
    if (amount === null) return 'Non renseignés';
    return new Intl.NumberFormat('fr-MA', { style: 'currency', currency: 'MAD', maximumFractionDigits: 0 }).format(amount);
  }

  private load(filters: CatalogFilters): void {
    this.loading.set(true);
    this.error.set('');
    const errorHandler = () => this.error.set('Impossible de charger les résultats. Vérifie que le backend catalogue est démarré, puis réessaie.');
    if (this.kind === 'ecoles') {
      this.catalog.ecoles(filters).pipe(finalize(() => this.loading.set(false))).subscribe({
        next: (page) => {
          this.schools.set(page.content);
          this.setPageInfo(page);
        },
        error: errorHandler,
      });
    } else {
      this.catalog.filieres(filters).pipe(finalize(() => this.loading.set(false))).subscribe({
        next: (page) => {
          this.programs.set(page.content);
          this.setPageInfo(page);
        },
        error: errorHandler,
      });
    }
  }

  private setPageInfo(page: PageResult<unknown>): void {
    this.pageNumber = page.number;
    this.totalPages = page.totalPages;
    this.totalElements = page.totalElements;
  }
}
