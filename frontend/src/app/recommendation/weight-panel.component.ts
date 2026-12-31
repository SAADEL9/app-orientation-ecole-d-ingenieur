import {
  Component,
  EventEmitter,
  Input,
  OnChanges,
  OnDestroy,
  Output,
  SimpleChanges,
  inject,
  signal,
} from '@angular/core';
import { EMPTY, Subject, Subscription, catchError, debounceTime, switchMap, tap } from 'rxjs';
import {
  PONDERATION_DEFAUTS,
  Ponderation,
  PonderationDetail,
  RecommendationApiError,
  RecommandationResponse,
} from './recommendation.models';
import { RecommendationService } from './recommendation.service';

export type AxePonderation = keyof Ponderation;

interface DefinitionAxe {
  cle: AxePonderation;
  libelle: string;
}

/**
 * Panneau des cinq pondérations ajustables (US17) : curseurs 0–100 par pas de 5,
 * valeurs et pourcentages normalisés, aperçu live débouncé (350 ms) avec
 * annulation de la requête précédente, enregistrement et réinitialisation.
 */
@Component({
  selector: 'app-weight-panel',
  standalone: true,
  template: `
    <section class="weight-panel" aria-labelledby="weight-title">
      <div class="weight-head">
        <div>
          <h2 id="weight-title">Pondérations</h2>
          <p>Ajuste l’importance de chaque critère pour voir le classement évoluer.</p>
        </div>
        <div class="weight-head-tools">
          @if (previewing()) {
            <span class="preview-status" role="status">Mise à jour de l’aperçu…</span>
          }
          <button
            type="button"
            class="weight-toggle"
            (click)="basculer()"
            [attr.aria-expanded]="ouvert()"
            aria-controls="weight-body"
          >
            {{ ouvert() ? 'Masquer les pondérations' : 'Afficher les pondérations' }}
          </button>
        </div>
      </div>

      @if (ouvert()) {
      <div class="weight-body" id="weight-body">
      <div class="weight-grid">
        @for (axe of axes; track axe.cle) {
          <div class="weight-row">
            <label [for]="'poids-' + axe.cle">{{ axe.libelle }}</label>
            <input
              type="range"
              min="0"
              max="100"
              step="5"
              [id]="'poids-' + axe.cle"
              [value]="poids()[axe.cle]"
              [attr.aria-label]="axe.libelle"
              (input)="changerPoids(axe.cle, $event)"
            />
            <output [for]="'poids-' + axe.cle" class="weight-values">
              <strong>{{ poids()[axe.cle] }}</strong>
              <span>{{ formatPourcentage(pourcentage(axe.cle)) }} %</span>
            </output>
          </div>
        }
      </div>

      <p class="weight-help">
        Somme des poids : {{ somme() }}. Les pourcentages affichés sont normalisés sur 100.
      </p>
      @if (somme() === 0) {
        <p class="weight-error" role="alert">
          La somme des poids doit être supérieure à 0 pour calculer un aperçu et enregistrer.
        </p>
      }
      @if (erreur()) {
        <p class="weight-error" role="alert">{{ erreur() }}</p>
      }

      <div class="weight-actions">
        <button type="button" class="btn outline" (click)="reinitialiser()" [disabled]="saving()">
          Réinitialiser
        </button>
        <button
          type="button"
          class="btn primary save-button"
          (click)="enregistrer()"
          [disabled]="somme() === 0 || saving()"
        >
          {{ saving() ? 'Enregistrement…' : 'Enregistrer' }}
        </button>
      </div>
      <p class="weight-status" role="status" aria-live="polite">{{ message() }}</p>
      </div>
      }
    </section>
  `,
  styles: [`
    :host { display:block; }
    .weight-panel { margin:0 0 24px; padding:22px 24px; border:1px solid var(--line); border-radius:20px; background:linear-gradient(180deg,#fff,#fbfcff); box-shadow:0 14px 40px -32px rgba(14,31,77,.45); }
    .weight-head { display:flex; flex-wrap:wrap; align-items:center; justify-content:space-between; gap:10px; }
    .weight-head h2 { margin:0; color:var(--navy); font-size:18px; }
    .weight-head p { margin:4px 0 0; color:var(--muted); font-size:13px; }
    .weight-head-tools { display:flex; flex-wrap:wrap; align-items:center; gap:10px 12px; }
    .preview-status { color:var(--teal-dark); font-size:12px; font-weight:700; }
    .weight-toggle { display:inline-flex; align-items:center; gap:8px; padding:9px 16px; border:1px solid var(--line); border-radius:999px; background:#fff; color:var(--navy); font:inherit; font-size:13.5px; font-weight:700; cursor:pointer; transition:border-color .2s, background .2s, color .2s; }
    .weight-toggle:hover { border-color:rgba(27,127,158,.45); }
    .weight-toggle[aria-expanded="true"] { border-color:rgba(27,127,158,.55); background:#eaf7fb; color:var(--teal-dark); }
    .weight-body { margin-top:16px; }
    .weight-grid { display:flex; flex-direction:column; gap:12px; }
    .weight-row { display:grid; grid-template-columns:minmax(150px,210px) minmax(0,1fr) 104px; align-items:center; gap:14px; }
    .weight-row label { color:var(--navy); font-size:13px; font-weight:700; }
    .weight-row input[type="range"] { width:100%; accent-color:var(--teal); cursor:pointer; }
    .weight-row input[type="range"]:focus-visible { outline:3px solid var(--teal); outline-offset:4px; border-radius:6px; }
    .weight-values { display:flex; justify-content:flex-end; align-items:center; gap:7px; color:var(--navy); font-variant-numeric:tabular-nums; }
    .weight-values strong { display:inline-grid; place-items:center; min-width:32px; padding:2px 8px; border-radius:999px; background:var(--mint); color:var(--navy); font-size:12.5px; }
    .weight-values span { min-width:46px; color:var(--muted); font-size:12px; text-align:right; }
    .weight-help { margin:14px 0 0; color:var(--muted); font-size:12px; }
    .weight-error { margin:10px 0 0; padding:9px 12px; border-radius:10px; background:#fde8e8; color:#8b1e1e; font-size:13px; font-weight:700; }
    .weight-actions { display:flex; flex-wrap:wrap; justify-content:flex-end; gap:10px; margin-top:14px; }
    .weight-actions button { padding:10px 18px; font-size:14px; }
    .weight-actions button:disabled { cursor:not-allowed; opacity:.45; }
    .weight-status { min-height:18px; margin:8px 0 0; color:var(--teal-dark); font-size:12px; font-weight:700; text-align:right; }
    @media(max-width:720px) {
      .weight-row { grid-template-columns:1fr 96px; }
      .weight-row label { grid-column:1 / -1; }
    }
  `],
})
export class WeightPanelComponent implements OnChanges, OnDestroy {
  private readonly service = inject(RecommendationService);
  private readonly subscriptions = new Subscription();
  private readonly apercu$ = new Subject<Ponderation | null>();

  @Input() initial: PonderationDetail | null = null;
  @Input() page = 0;
  @Input() size = 10;
  @Output() preview = new EventEmitter<RecommandationResponse>();
  @Output() saved = new EventEmitter<PonderationDetail>();

  readonly axes: readonly DefinitionAxe[] = [
    { cle: 'academique', libelle: 'Adéquation académique' },
    { cle: 'domaine', libelle: 'Affinité de domaine' },
    { cle: 'contraintes', libelle: 'Contraintes' },
    { cle: 'objectifs', libelle: 'Objectif professionnel' },
    { cle: 'alternance', libelle: 'Alternance' },
  ];

  readonly poids = signal<Ponderation>({ ...PONDERATION_DEFAUTS });
  readonly ouvert = signal(false);
  readonly saving = signal(false);
  readonly previewing = signal(false);
  readonly message = signal('');
  readonly erreur = signal('');

  constructor() {
    this.subscriptions.add(
      this.apercu$
        .pipe(
          debounceTime(350),
          switchMap((poids) => {
            if (!poids || sommePoids(poids) <= 0) {
              this.previewing.set(false);
              return EMPTY;
            }
            this.previewing.set(true);
            return this.service.previsualiser(poids, this.page, this.size).pipe(
              tap({
                next: (response) => {
                  this.previewing.set(false);
                  this.erreur.set('');
                  this.preview.emit(response);
                },
                error: (error: unknown) => {
                  this.previewing.set(false);
                  this.erreur.set(this.messageErreur(error));
                },
              }),
              catchError(() => EMPTY),
            );
          }),
        )
        .subscribe(),
    );
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['initial']) {
      const detail = changes['initial'].currentValue as PonderationDetail | null;
      if (detail) {
        this.poids.set(extrairePoids(detail));
      }
    }
  }

  ngOnDestroy(): void {
    this.apercu$.complete();
    this.subscriptions.unsubscribe();
  }

  basculer(): void {
    this.ouvert.update((ouvert) => !ouvert);
  }

  changerPoids(cle: AxePonderation, event: Event): void {
    const valeur = Number((event.target as HTMLInputElement).value);
    const poids = { ...this.poids(), [cle]: Number.isFinite(valeur) ? Math.min(100, Math.max(0, valeur)) : 0 };
    this.poids.set(poids);
    this.message.set('');
    this.erreur.set('');
    if (sommePoids(poids) <= 0) {
      this.apercu$.next(null);
      this.previewing.set(false);
      return;
    }
    this.apercu$.next(poids);
  }

  somme(): number {
    return sommePoids(this.poids());
  }

  pourcentage(cle: AxePonderation): number {
    const total = this.somme();
    return total > 0 ? (this.poids()[cle] / total) * 100 : 0;
  }

  formatPourcentage(valeur: number): string {
    return new Intl.NumberFormat('fr-FR', { maximumFractionDigits: 1 }).format(valeur);
  }

  enregistrer(): void {
    if (this.somme() <= 0 || this.saving()) return;
    this.apercu$.next(null);
    this.saving.set(true);
    this.message.set('');
    this.erreur.set('');
    this.subscriptions.add(
      this.service.enregistrerPonderation(this.poids()).subscribe({
        next: (detail) => {
          this.saving.set(false);
          this.poids.set(extrairePoids(detail));
          this.message.set('Pondérations enregistrées.');
          this.saved.emit(detail);
        },
        error: (error: unknown) => {
          this.saving.set(false);
          this.erreur.set(this.messageErreur(error));
        },
      }),
    );
  }

  reinitialiser(): void {
    if (this.saving()) return;
    this.poids.set({ ...PONDERATION_DEFAUTS });
    this.erreur.set('');
    this.message.set('Poids réinitialisés aux valeurs par défaut.');
    this.apercu$.next(this.poids());
  }

  private messageErreur(error: unknown): string {
    const apiError = RecommendationApiError.depuis(error);
    return apiError.detail ?? apiError.titre ?? 'L’aperçu des recommandations a échoué.';
  }
}

function sommePoids(poids: Ponderation): number {
  return poids.academique + poids.domaine + poids.contraintes + poids.objectifs + poids.alternance;
}

function extrairePoids(detail: PonderationDetail): Ponderation {
  return {
    academique: detail.academique,
    domaine: detail.domaine,
    contraintes: detail.contraintes,
    objectifs: detail.objectifs,
    alternance: detail.alternance,
  };
}
