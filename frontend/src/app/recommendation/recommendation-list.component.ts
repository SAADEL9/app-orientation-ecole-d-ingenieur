import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import {
  DomaineCode,
  GravitePointAttention,
  PonderationDetail,
  RecommendationApiError,
  RecommandationFiliere,
  RecommandationResponse,
} from './recommendation.models';
import { RecommendationService } from './recommendation.service';
import { WeightPanelComponent } from './weight-panel.component';

/**
 * Écran « Mes recommandations » (US14/US15) : classement paginé des filières
 * avec score, critères expliqués et points d'attention. Les paramètres de
 * pagination (`page`, `size`) vivent dans l'URL pour être partageables.
 */
@Component({
  selector: 'app-recommendation-list',
  standalone: true,
  imports: [RouterLink, WeightPanelComponent],
  template: `
    <section class="rec-page container" [attr.aria-busy]="loading()">
      <header class="page-heading">
        <div class="heading-row">
          <h1>Mes recommandations</h1>
          @if (response(); as data) {
            <p class="computed-at">Calculé le {{ formatDate(data.calculeLe) }}</p>
          }
        </div>
        @if (response(); as data) {
          <p class="summary" aria-live="polite">
            {{ data.total }} filière{{ data.total === 1 ? '' : 's' }} classée{{ data.total === 1 ? '' : 's' }} selon ton profil
          </p>
          @if (!data.profilUtilise) {
            <p class="notice" role="status">
              Ton profil académique est momentanément indisponible : le score s’appuie sur ta moyenne déclarée.
            </p>
          }
        }
      </header>

      @if (response()) {
        <app-weight-panel
          [initial]="initialPonderation()"
          [page]="pageNumber()"
          [size]="pageSize()"
          (preview)="onPreview($event)"
          (saved)="onSaved($event)"
        />
      }

      @if (loading()) {
        <div class="state-card" role="status">
          <span class="loader" aria-hidden="true"></span>Calcul de tes recommandations…
        </div>
      } @else if (error()) {
        @if (questionnaireAbsent()) {
          <div class="state-card" role="alert">
            <h2>Complète d’abord ton questionnaire</h2>
            <p>
              Pour classer les filières selon ton profil, nous avons besoin de tes réponses au questionnaire
              d’orientation.
            </p>
            <a class="btn primary" routerLink="/questionnaire">Répondre au questionnaire</a>
          </div>
        } @else {
          <div class="state-card error-state" role="alert">
            <h2>Impossible d’afficher tes recommandations</h2>
            <p>{{ messageErreur(error()!) }}</p>
            <button class="btn outline" type="button" (click)="reload()">Réessayer</button>
          </div>
        }
      } @else if (items().length === 0) {
        <div class="state-card">
          <h2>Aucune filière à te recommander pour le moment</h2>
          <p>Essaie d’élargir tes critères dans le questionnaire ou explore le catalogue des formations.</p>
          <a class="btn outline" routerLink="/questionnaire">Modifier mes réponses</a>
        </div>
      } @else {
        <ol class="rec-list">
          @for (item of items(); track item.filiereId) {
            <li>
              <article class="rec-card" [class.not-admissible]="!item.admissible">
                <div class="rank-score">
                  <span class="rank" [attr.aria-label]="'Rang ' + item.rang">#{{ item.rang }}</span>
                  <div class="score-ring" role="img" [attr.aria-label]="'Score de ' + item.score + ' sur 100'">
                    <svg viewBox="0 0 64 64" aria-hidden="true">
                      <circle class="ring-bg" cx="32" cy="32" r="26"></circle>
                      <circle
                        class="ring-value"
                        cx="32"
                        cy="32"
                        r="26"
                        [attr.stroke-dasharray]="ringCircumference"
                        [attr.stroke-dashoffset]="ringOffset(item.score)"
                      ></circle>
                    </svg>
                    <span class="score-value">{{ item.score }}</span>
                  </div>
                </div>

                <div class="card-body">
                  <div class="card-topline">
                    <span class="badge" [class.admissible]="item.admissible" [class.renforcer]="!item.admissible">
                      {{ item.admissible ? 'Admissible' : 'À renforcer' }}
                    </span>
                    @if (item.domaines.length > 0) {
                      <span class="domaines">
                        @for (domaine of item.domaines; track domaine) {
                          <span class="domain-chip">{{ domaineLabel(domaine) }}</span>
                        }
                      </span>
                    }
                  </div>

                  <h2>{{ item.filiereNom }}</h2>
                  @if (item.ecole; as ecole) {
                    <p class="school">
                      <strong>{{ ecole.nom }}</strong> · {{ ecole.statut === 'PUBLIC' ? 'Public' : 'Privé' }}
                    </p>
                  }

                  <dl class="facts">
                    <div><dt>Ville</dt><dd>{{ item.ecole?.ville || 'Non renseignée' }}</dd></div>
                    <div><dt>Frais annuels</dt><dd>{{ formatFees(item.ecole?.fraisScolaire ?? null) }}</dd></div>
                    <div><dt>Formation retenue</dt><dd>{{ item.formation?.nom || 'Non précisée' }}</dd></div>
                    <div><dt>Niveau / durée</dt><dd>{{ formationMeta(item) }}</dd></div>
                  </dl>

                  @if (item.pointsAttention.length > 0 || item.conditionsAcces) {
                    <div class="insights">
                      @if (item.pointsAttention.length > 0) {
                        <section class="attention" aria-label="Points d’attention">
                          <h3>Points d’attention</h3>
                          <ul>
                            @for (point of item.pointsAttention; track point.code + point.message) {
                              <li class="attention-item">
                                <span
                                  class="gravity-badge"
                                  [class.bloquant]="point.gravite === 'BLOQUANT'"
                                  [class.attention]="point.gravite === 'ATTENTION'"
                                  [class.info]="point.gravite === 'INFO'"
                                  [attr.aria-label]="'Gravité : ' + graviteLabel(point.gravite)"
                                >{{ graviteLabel(point.gravite) }}</span>
                                <span>{{ point.message }}</span>
                              </li>
                            }
                          </ul>
                        </section>
                      }

                      @if (item.conditionsAcces; as conditions) {
                        <section class="conditions" aria-label="Conditions d’accès">
                          <h3>Conditions d’accès</h3>
                          <dl class="conditions-grid">
                            <div>
                              <dt>Seuil académique</dt>
                              <dd>{{ formatSeuil(conditions.moyenneMin) }}</dd>
                            </div>
                            <div>
                              <dt>Matières clés</dt>
                              <dd>
                                @if (conditions.matieresCle.length > 0) {
                                  <span class="key-subjects">
                                    @for (matiere of conditions.matieresCle; track matiere) {
                                      <span class="subject-chip">{{ matiere }}</span>
                                    }
                                  </span>
                                } @else {
                                  Non précisées
                                }
                              </dd>
                            </div>
                            <div>
                              <dt>Type de concours</dt>
                              <dd>{{ conditions.typeConcours || 'Non précisé' }}</dd>
                            </div>
                            <div>
                              <dt>Frais annuels</dt>
                              <dd>{{ formatFees(conditions.fraisScolaire) }}</dd>
                            </div>
                          </dl>
                        </section>
                      }
                    </div>
                  }

                  <details class="why">
                    <summary>Pourquoi ce score ?</summary>
                    <ul class="criteria">
                      @for (critere of item.criteres; track critere.cle) {
                        <li>
                          <div class="critere-head">
                            <span class="critere-label">{{ critere.libelle }}</span>
                            <span class="critere-meta">
                              {{ formatPercent(critere.poidsEffectif) }} % · sous-score {{ critere.sousScore }}/100
                              · +{{ critere.contribution }} pts
                            </span>
                          </div>
                          <div class="critere-bar" role="presentation">
                            <span [style.width.%]="critere.sousScore"></span>
                          </div>
                          <p class="critere-explication">{{ critere.explication }}</p>
                        </li>
                      }
                    </ul>
                  </details>

                  <a class="detail-link" [routerLink]="['/catalogue/filieres', item.filiereId]">
                    Voir la fiche de la filière <span aria-hidden="true">→</span>
                  </a>
                </div>
              </article>
            </li>
          }
        </ol>

        @if (total() > 0) {
          <nav class="pagination" aria-label="Pagination des recommandations">
            <div class="pager">
              <button
                class="btn outline"
                type="button"
                (click)="goToPage(pageNumber() - 1)"
                [disabled]="pageNumber() === 0"
              >Précédent</button>
              <span>Page {{ pageNumber() + 1 }} sur {{ totalPages() || 1 }}</span>
              <button
                class="btn outline"
                type="button"
                (click)="goToPage(pageNumber() + 1)"
                [disabled]="pageNumber() + 1 >= totalPages()"
              >Suivant</button>
            </div>
            <label class="page-size">
              <span>Résultats par page</span>
              <select [value]="pageSize()" (change)="changePageSize($event)">
                @for (size of pageSizes; track size) {
                  <option [value]="size" [selected]="size === pageSize()">{{ size }}</option>
                }
              </select>
            </label>
          </nav>
        }
      }
    </section>
  `,
  styles: [`
    :host { display:block; color:var(--navy); }
    .rec-page { padding:36px 0 72px; }
    .page-heading { margin:0 0 24px; }
    .heading-row { display:flex; flex-wrap:wrap; align-items:baseline; justify-content:space-between; gap:8px 18px; }
    h1 { margin:0; font-size:clamp(24px,3vw,30px); letter-spacing:-.02em; }
    .summary { margin:8px 0 0; font-size:15px; font-weight:600; color:var(--muted); }
    .computed-at { margin:0; color:var(--muted); font-size:12.5px; }
    .notice { margin:12px 0 0; max-width:680px; padding:10px 14px; border:1px solid #f0d9b5; border-radius:12px; background:#fff8ec; color:#7a4a07; font-size:13px; }
    .rec-list { display:flex; flex-direction:column; gap:18px; margin:0; padding:0; list-style:none; }
    .rec-card { display:grid; grid-template-columns:118px minmax(0,1fr); gap:22px; padding:22px 24px; border:1px solid var(--line); border-radius:20px; background:linear-gradient(180deg,#fff,#fbfcff); box-shadow:0 14px 40px -30px rgba(14,31,77,.4); transition:border-color .2s, box-shadow .2s; }
    .rec-card:hover { border-color:#d5e0f4; box-shadow:0 20px 44px -32px rgba(14,31,77,.55); }
    .rec-card.not-admissible { border-color:#f0d9b5; }
    .rank-score { display:flex; flex-direction:column; align-items:center; gap:10px; padding-right:18px; border-right:1px solid var(--line); }
    .rank { display:inline-flex; align-items:center; justify-content:center; min-width:46px; padding:4px 10px; border-radius:999px; background:var(--navy); color:#fff; font-size:13px; font-weight:800; }
    .score-ring { position:relative; width:92px; height:92px; }
    .score-ring svg { width:100%; height:100%; transform:rotate(-90deg); }
    .ring-bg,.ring-value { fill:none; stroke-width:6; }
    .ring-bg { stroke:#e3e9f6; }
    .ring-value { stroke:var(--teal); stroke-linecap:round; }
    .not-admissible .ring-value { stroke:#b45309; }
    .score-value { position:absolute; inset:0; display:flex; align-items:center; justify-content:center; font-size:24px; font-weight:800; letter-spacing:-.03em; }
    .card-body { min-width:0; }
    .card-topline { display:flex; flex-wrap:wrap; align-items:center; justify-content:space-between; gap:10px; }
    .badge { display:inline-flex; padding:5px 11px; border-radius:999px; font-size:11px; font-weight:800; }
    .badge.admissible { background:var(--mint); color:#105744; }
    .badge.renforcer { background:#fff1df; color:#8a4c08; }
    .domaines { display:flex; flex-wrap:wrap; gap:6px; }
    .domain-chip { padding:4px 9px; border:1px solid var(--line); border-radius:999px; background:#fff; color:var(--muted); font-size:11px; font-weight:700; }
    .rec-card h2 { margin:12px 0 4px; font-size:22px; line-height:1.3; letter-spacing:-.02em; }
    .school { margin:0; color:var(--muted); font-size:14px; }
    .school strong { color:var(--navy); }
    .facts { display:grid; grid-template-columns:repeat(4,minmax(0,1fr)); gap:14px; padding:13px 0; margin:14px 0 16px; border-top:1px solid var(--line); border-bottom:1px solid var(--line); }
    .facts div { min-width:0; }
    .facts dt { margin-bottom:4px; color:var(--muted); font-size:10.5px; font-weight:700; text-transform:uppercase; letter-spacing:.05em; }
    .facts dd { margin:0; overflow-wrap:anywhere; color:var(--navy); font-size:13px; font-weight:700; }
    .insights { display:grid; grid-template-columns:repeat(2,minmax(0,1fr)); gap:14px; margin:0 0 14px; }
    .insights > :only-child { grid-column:1 / -1; }
    .attention,.conditions { margin:0; padding:14px 16px; border:1px solid var(--line); border-radius:14px; }
    .attention { background:#fffaf2; border-color:#f2e4cb; }
    .conditions { background:#f3f9fb; border-color:#d7e9ef; }
    .attention h3,.conditions h3 { margin:0 0 10px; font-size:11.5px; font-weight:800; letter-spacing:.06em; text-transform:uppercase; }
    .attention h3 { color:#8a4c08; }
    .conditions h3 { color:var(--teal-dark); }
    .attention ul { display:flex; flex-direction:column; gap:8px; margin:0; padding:0; list-style:none; }
    .attention-item { display:flex; align-items:flex-start; gap:9px; font-size:13px; line-height:1.45; }
    .gravity-badge { flex:0 0 auto; padding:3px 8px; border-radius:999px; font-size:10px; font-weight:800; letter-spacing:.03em; text-transform:uppercase; }
    .gravity-badge.bloquant { background:#fde8e8; color:#8b1e1e; }
    .gravity-badge.attention { background:#fff1df; color:#8a4c08; }
    .gravity-badge.info { background:#e8f1fb; color:#1c4a7a; }
    .conditions-grid { display:grid; grid-template-columns:repeat(2,minmax(0,1fr)); gap:12px 14px; margin:0; }
    .conditions-grid div { min-width:0; }
    .conditions-grid dt { margin-bottom:3px; color:var(--muted); font-size:10.5px; font-weight:700; text-transform:uppercase; letter-spacing:.04em; }
    .conditions-grid dd { margin:0; overflow-wrap:anywhere; color:var(--navy); font-size:13px; font-weight:700; }
    .key-subjects { display:flex; flex-wrap:wrap; gap:4px; }
    .subject-chip { padding:2px 7px; border:1px solid #d7e9ef; border-radius:999px; background:#fff; color:var(--navy); font-size:11px; font-weight:700; }
    .why { margin:0 0 14px; border:1px solid var(--line); border-radius:14px; background:#fff; }
    .why summary { display:flex; align-items:center; justify-content:space-between; gap:10px; padding:12px 16px; color:var(--navy); font-size:13.5px; font-weight:800; cursor:pointer; list-style:none; }
    .why summary::-webkit-details-marker { display:none; }
    .why summary::after { content:'▾'; color:var(--teal-dark); font-size:14px; transition:transform .2s; }
    .why[open] summary::after { transform:rotate(180deg); }
    .why summary:focus-visible { outline:3px solid var(--teal); outline-offset:-3px; border-radius:14px; }
    .criteria { display:flex; flex-direction:column; gap:14px; margin:0 16px; padding:14px 0 16px; border-top:1px solid var(--line); list-style:none; }
    .critere-head { display:flex; flex-wrap:wrap; align-items:baseline; justify-content:space-between; gap:8px; margin-bottom:6px; }
    .critere-label { font-size:13px; font-weight:800; }
    .critere-meta { color:var(--muted); font-size:12px; }
    .critere-bar { height:8px; overflow:hidden; border-radius:999px; background:#e9eef8; }
    .critere-bar span { display:block; height:100%; border-radius:999px; background:var(--teal); }
    .critere-explication { margin:6px 0 0; color:var(--muted); font-size:13px; line-height:1.5; }
    .detail-link { display:inline-flex; align-items:center; gap:8px; padding:9px 16px; border-radius:999px; background:var(--navy); color:#fff; font-size:13px; font-weight:700; transition:background .2s; }
    .detail-link:hover { background:var(--teal-dark); }
    .detail-link span { font-size:16px; transition:transform .2s; }
    .detail-link:hover span { transform:translateX(3px); }
    .state-card { padding:40px 20px; border:1px solid var(--line); border-radius:18px; background:#fff; text-align:center; color:var(--muted); }
    .state-card h2 { margin:0 0 8px; color:var(--navy); font-size:20px; }
    .state-card p { margin:0 auto 18px; max-width:560px; line-height:1.6; }
    .error-state { border-color:#f1c7c4; background:#fffafa; }
    .loader { display:inline-block; width:15px; height:15px; margin-right:10px; border:2px solid var(--line); border-top-color:var(--teal); border-radius:50%; vertical-align:-3px; animation:spin .8s linear infinite; }
    @keyframes spin { to { transform:rotate(360deg); } }
    .pagination { display:flex; flex-wrap:wrap; align-items:center; justify-content:center; gap:18px; margin-top:26px; color:var(--muted); font-size:13px; font-weight:700; }
    .pager { display:flex; align-items:center; gap:18px; }
    .pagination .btn { padding:9px 14px; font-size:13px; }
    .pagination button:disabled { cursor:not-allowed; opacity:.45; }
    .page-size { display:flex; align-items:center; gap:8px; }
    .page-size select { padding:8px 10px; border:1px solid #ccd6e8; border-radius:10px; background:#fff; color:var(--navy); font:inherit; font-size:13px; font-weight:700; }
    .page-size select:focus { border-color:var(--teal); box-shadow:0 0 0 3px rgba(27,127,158,.13); }
    @media(max-width:900px) { .facts { grid-template-columns:repeat(2,minmax(0,1fr)); } }
    @media(max-width:780px) { .insights { grid-template-columns:1fr; } }
    @media(max-width:640px) {
      .rec-page { padding:28px 0 48px; }
      .rec-card { grid-template-columns:1fr; gap:14px; padding:18px; }
      .rank-score { flex-direction:row; justify-content:flex-start; gap:14px; padding:0 0 14px; border-right:none; border-bottom:1px solid var(--line); }
      .score-ring { width:76px; height:76px; }
      .score-value { font-size:20px; }
      .facts, .conditions-grid { grid-template-columns:1fr; }
      .pagination { gap:8px; }
      .pager { flex-wrap:wrap; justify-content:center; gap:8px; }
      .pagination .btn { padding:8px 10px; }
    }
    @media(prefers-reduced-motion:reduce) { .loader { animation:none; } .detail-link span, .why summary::after { transition:none; } }
  `],
})
export class RecommendationListComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly service = inject(RecommendationService);

  readonly loading = signal(false);
  readonly error = signal<RecommendationApiError | null>(null);
  readonly response = signal<RecommandationResponse | null>(null);
  readonly initialPonderation = signal<PonderationDetail | null>(null);
  readonly pageNumber = signal(0);
  readonly pageSize = signal(10);
  readonly pageSizes = [10, 20] as const;
  readonly ringCircumference = 2 * Math.PI * 26;

  readonly items = computed(() => this.response()?.items ?? []);
  readonly total = computed(() => this.response()?.total ?? 0);
  readonly totalPages = computed(() => {
    const size = this.pageSize();
    return size > 0 ? Math.ceil(this.total() / size) : 0;
  });
  readonly questionnaireAbsent = computed(() => this.error()?.estQuestionnaireAbsent === true);

  private readonly domaineLabels: Record<DomaineCode, string> = {
    ia: 'IA',
    data: 'Data',
    dev: 'Développement',
    cyber: 'Cybersécurité',
    telecoms: 'Télécoms',
    genie_civil: 'Génie civil',
    mecanique: 'Mécanique',
    electrique: 'Électrique',
    energie: 'Énergie',
    industriel: 'Industriel',
    biomedical: 'Biomédical',
  };

  ngOnInit(): void {
    this.route.queryParamMap.subscribe((params) => {
      const page = Number(params.get('page'));
      const size = Number(params.get('size'));
      this.pageNumber.set(Number.isInteger(page) && page >= 0 ? page : 0);
      this.pageSize.set(size === 10 || size === 20 ? size : 10);
      this.load();
    });
  }

  reload(): void {
    this.load();
  }

  onPreview(response: RecommandationResponse): void {
    this.response.set(response);
  }

  onSaved(detail: PonderationDetail): void {
    this.initialPonderation.set(detail);
    this.load(true);
  }

  goToPage(page: number): void {
    const maxPage = Math.max(0, this.totalPages() - 1);
    const target = Math.min(Math.max(0, page), maxPage);
    this.router.navigate([], {
      relativeTo: this.route,
      queryParams: { ...this.route.snapshot.queryParams, page: target, size: this.pageSize() },
    });
  }

  changePageSize(event: Event): void {
    const value = Number((event.target as HTMLSelectElement).value);
    const size = value === 20 ? 20 : 10;
    this.router.navigate([], {
      relativeTo: this.route,
      queryParams: { ...this.route.snapshot.queryParams, page: 0, size },
    });
  }

  ringOffset(score: number): number {
    const clamped = Math.min(100, Math.max(0, score));
    return this.ringCircumference * (1 - clamped / 100);
  }

  graviteLabel(gravite: GravitePointAttention): string {
    switch (gravite) {
      case 'BLOQUANT':
        return 'Bloquant';
      case 'ATTENTION':
        return 'Attention';
      default:
        return 'Information';
    }
  }

  domaineLabel(domaine: DomaineCode): string {
    return this.domaineLabels[domaine] ?? domaine;
  }

  formationMeta(item: RecommandationFiliere): string {
    const formation = item.formation;
    if (!formation) return 'Non précisée';
    const parts: string[] = [];
    if (formation.niveau) parts.push(formation.niveau);
    if (formation.duree != null) parts.push(`${formation.duree} ans`);
    if (formation.alternance === true) parts.push('Alternance possible');
    return parts.length > 0 ? parts.join(' · ') : 'Non précisée';
  }

  formatDate(iso: string): string {
    const date = new Date(iso);
    if (Number.isNaN(date.getTime())) return iso;
    return new Intl.DateTimeFormat('fr-FR', { dateStyle: 'long', timeStyle: 'short' }).format(date);
  }

  formatFees(amount: number | null): string {
    if (amount === null) return 'Non renseignés';
    return new Intl.NumberFormat('fr-MA', {
      style: 'currency',
      currency: 'MAD',
      maximumFractionDigits: 0,
    }).format(amount);
  }

  formatSeuil(moyenneMin: number | null): string {
    if (moyenneMin == null) return 'Non précisé';
    const valeur = new Intl.NumberFormat('fr-FR', {
      minimumFractionDigits: 2,
      maximumFractionDigits: 2,
    }).format(moyenneMin);
    return `${valeur} / 20`;
  }

  formatPercent(value: number): string {
    return new Intl.NumberFormat('fr-FR', { maximumFractionDigits: 1 }).format(value);
  }

  messageErreur(err: RecommendationApiError): string {
    if (err.code === 'CATALOGUE_INDISPONIBLE') {
      return 'Le catalogue est momentanément indisponible. Réessaie dans quelques instants.';
    }
    if (err.status === 0) {
      return 'Le serveur de recommandations est injoignable. Vérifie que les services sont démarrés.';
    }
    return err.detail ?? err.titre ?? 'Une erreur est survenue lors du calcul de tes recommandations.';
  }

  private load(silent = false): void {
    if (!silent) {
      this.loading.set(true);
      this.error.set(null);
    }
    this.service
      .getRecommandations(this.pageNumber(), this.pageSize())
      .pipe(finalize(() => {
        if (!silent) this.loading.set(false);
      }))
      .subscribe({
        next: (response) => {
          this.response.set(response);
          this.pageNumber.set(response.page);
          if (!this.initialPonderation()) this.initialPonderation.set(response.ponderation);
        },
        error: (error: unknown) => {
          this.response.set(null);
          this.error.set(RecommendationApiError.depuis(error));
        },
      });
  }
}
