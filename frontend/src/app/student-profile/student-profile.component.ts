import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { fr } from '../i18n/fr';
import { StudentProfile, StudentProfileService } from './student-profile.service';
import { StudentTranscriptsComponent } from './student-transcripts.component';

type ChampProfil =
  | 'typeBacOuDiplome'
  | 'ville'
  | 'anneeBac'
  | 'mentionBac'
  | 'moyenneBac'
  | 'moyenneExamenRegional'
  | 'moyenneExamenNational';

const TYPES_BAC = [
  'Sciences Mathématiques',
  'Sciences Expérimentales',
  'Sciences et Technologies',
  'Sciences Mathématiques A',
  'Sciences Mathématiques B',
  'Sciences Physiques',
  'Sciences de la Vie et de la Terre',
  'Sciences Agronomiques',
  'Sciences et Technologies Électriques',
  'Sciences et Technologies Mécaniques',
];

@Component({
  selector: 'app-student-profile',
  standalone: true,
  imports: [ReactiveFormsModule, StudentTranscriptsComponent],
  template: `
    <section class="profile-page container">
      <header class="intro">
        <p class="eyebrow">{{ text.profile.eyebrow }}</p>
        <h1>{{ text.profile.title }}</h1>
        <p>{{ text.profile.intro }}</p>
      </header>

      @if (loading()) {
        <div class="profile-card">
          <p role="status">{{ text.profile.messages.loading }}</p>
        </div>
      } @else {
        <div class="profile-card">
          @if (!edition()) {
            <header class="card-head">
              <h2>{{ text.profile.sections.informations }}</h2>
              @if (complet()) {
                <button class="btn ghost" type="button" (click)="ouvrirEdition()">
                  {{ text.profile.actions.edit }}
                </button>
              }
            </header>

            @if (!complet()) {
              <p class="notice">{{ text.profile.empty }}</p>
              <button class="btn primary" type="button" (click)="ouvrirEdition()">
                {{ text.profile.emptyCta }}
              </button>
            } @else {
              <h3 class="section-title">{{ text.profile.sections.bac }}</h3>
              <dl class="details">
                <div>
                  <dt>{{ text.profile.fields.typeBacOuDiplome }}</dt>
                  <dd>{{ profil()?.typeBacOuDiplome ?? '—' }}</dd>
                </div>
                <div>
                  <dt>{{ text.profile.fields.anneeBac }}</dt>
                  <dd>{{ profil()?.anneeBac ?? '—' }}</dd>
                </div>
                <div>
                  <dt>{{ text.profile.fields.mentionBac }}</dt>
                  <dd>{{ profil()?.mentionBac ?? '—' }}</dd>
                </div>
                <div>
                  <dt>{{ text.profile.fields.moyenneBac }}</dt>
                  <dd>{{ noteAffichee(profil()?.moyenneBac) }}</dd>
                </div>
                <div>
                  <dt>{{ text.profile.fields.moyenneExamenRegional }}</dt>
                  <dd>{{ noteAffichee(profil()?.moyenneExamenRegional) }}</dd>
                </div>
                <div>
                  <dt>{{ text.profile.fields.moyenneExamenNational }}</dt>
                  <dd>{{ noteAffichee(profil()?.moyenneExamenNational) }}</dd>
                </div>
              </dl>

              <h3 class="section-title">{{ text.profile.sections.autres }}</h3>
              <dl class="details">
                <div>
                  <dt>{{ text.profile.fields.ville }}</dt>
                  <dd>{{ profil()?.ville ?? '—' }}</dd>
                </div>
                <div>
                  <dt>{{ text.profile.fields.moyenne }}</dt>
                  <dd class="moyenne">{{ moyenneAffichee() }}</dd>
                </div>
              </dl>
              <p class="hint">{{ text.profile.hints.moyenne }}</p>
              @if (profil()?.moyenne == null) {
                <p class="notice">{{ text.profile.messages.noMoyenne }}</p>
              }
            }
          } @else {
            <form [formGroup]="form" (ngSubmit)="submit()" novalidate>
              <h2>{{ text.profile.sections.informations }}</h2>

              <h3 class="section-title">{{ text.profile.sections.bac }}</h3>
              <div class="grid">
                <label class="field">
                  <span>{{ text.profile.fields.typeBacOuDiplome }} <em aria-hidden="true">*</em></span>
                  <select
                    formControlName="typeBacOuDiplome"
                    [attr.aria-invalid]="champInvalide('typeBacOuDiplome')"
                  >
                    <option value="" disabled>{{ text.profile.placeholders.typeBacOuDiplome }}</option>
                    @for (type of typesBacAffiches(); track type) {
                      <option [value]="type">{{ type }}</option>
                    }
                  </select>
                  @if (champInvalide('typeBacOuDiplome')) {
                    <small class="error">{{ messageErreurChamp('typeBacOuDiplome') }}</small>
                  }
                </label>

                <label class="field">
                  <span>{{ text.profile.fields.anneeBac }}</span>
                  <input
                    type="number"
                    formControlName="anneeBac"
                    min="1950"
                    [max]="anneeMax"
                    step="1"
                    inputmode="numeric"
                    [attr.aria-invalid]="champInvalide('anneeBac')"
                  />
                  @if (champInvalide('anneeBac')) {
                    <small class="error">{{ messageErreurChamp('anneeBac') }}</small>
                  }
                </label>

                <label class="field">
                  <span>{{ text.profile.fields.mentionBac }}</span>
                  <input
                    type="text"
                    formControlName="mentionBac"
                    maxlength="50"
                    [attr.aria-invalid]="champInvalide('mentionBac')"
                    autocomplete="off"
                  />
                  @if (champInvalide('mentionBac')) {
                    <small class="error">{{ messageErreurChamp('mentionBac') }}</small>
                  }
                </label>

                <label class="field">
                  <span>{{ text.profile.fields.moyenneBac }}</span>
                  <input
                    type="number"
                    formControlName="moyenneBac"
                    min="0"
                    max="20"
                    step="0.01"
                    inputmode="decimal"
                    [attr.aria-invalid]="champInvalide('moyenneBac')"
                  />
                  @if (champInvalide('moyenneBac')) {
                    <small class="error">{{ messageErreurChamp('moyenneBac') }}</small>
                  }
                </label>

                <label class="field">
                  <span>{{ text.profile.fields.moyenneExamenRegional }}</span>
                  <input
                    type="number"
                    formControlName="moyenneExamenRegional"
                    min="0"
                    max="20"
                    step="0.01"
                    inputmode="decimal"
                    [attr.aria-invalid]="champInvalide('moyenneExamenRegional')"
                  />
                  @if (champInvalide('moyenneExamenRegional')) {
                    <small class="error">{{ messageErreurChamp('moyenneExamenRegional') }}</small>
                  }
                </label>

                <label class="field">
                  <span>{{ text.profile.fields.moyenneExamenNational }}</span>
                  <input
                    type="number"
                    formControlName="moyenneExamenNational"
                    min="0"
                    max="20"
                    step="0.01"
                    inputmode="decimal"
                    [attr.aria-invalid]="champInvalide('moyenneExamenNational')"
                  />
                  @if (champInvalide('moyenneExamenNational')) {
                    <small class="error">{{ messageErreurChamp('moyenneExamenNational') }}</small>
                  }
                </label>
              </div>

              <h3 class="section-title">{{ text.profile.sections.autres }}</h3>
              <div class="grid">
                <label class="field">
                  <span>{{ text.profile.fields.ville }} <em aria-hidden="true">*</em></span>
                  <input
                    type="text"
                    formControlName="ville"
                    [placeholder]="text.profile.placeholders.ville"
                    [attr.aria-invalid]="champInvalide('ville')"
                    autocomplete="address-level2"
                  />
                  @if (champInvalide('ville')) {
                    <small class="error">{{ messageErreurChamp('ville') }}</small>
                  }
                </label>
              </div>

              <div class="actions">
                <button class="btn ghost" type="button" (click)="annulerEdition()">
                  {{ text.profile.actions.cancel }}
                </button>
                <button class="btn primary" type="submit" [disabled]="saving()">
                  {{ saving() ? text.profile.actions.saving : text.profile.actions.save }}
                </button>
              </div>
            </form>
          }

          @if (success()) {
            <p class="success" role="status">{{ text.profile.messages.saved }}</p>
          }
          @if (error()) {
            <p class="error-banner" role="alert">{{ error() }}</p>
          }
        </div>

        <app-student-transcripts
          [typeBacSelectionne]="edition() ? form.controls.typeBacOuDiplome.value : profil()?.typeBacOuDiplome ?? null"
          (typeBacSelectionneChange)="typeBacChoisi($event)"
          (modifie)="rafraichirProfil()"
        />
      }
    </section>
  `,
  styles: [
    `
      .profile-page { max-width: 860px; margin: 32px auto; }
      .intro { margin-bottom: 20px; }
      .eyebrow { margin: 0 0 6px; color: var(--teal); font-size: 13px; font-weight: 700; text-transform: uppercase; letter-spacing: .08em; }
      h1 { margin: 0 0 8px; font-size: clamp(26px, 4vw, 34px); }
      .intro p:last-child { margin: 0; color: var(--muted); line-height: 1.6; max-width: 640px; }
      .profile-card { background: var(--surface); border: 1px solid var(--line); border-radius: var(--radius); padding: clamp(20px, 4vw, 36px); }
      .card-head { display: flex; align-items: center; justify-content: space-between; gap: 16px; margin-bottom: 18px; }
      h2 { margin: 0; font-size: 20px; }
      .section-title { margin: 22px 0 0; font-size: 16px; color: var(--navy); }
      .notice { margin: 14px 0 0; padding: 12px 14px; border-radius: 10px; background: var(--mint); color: var(--navy); font-size: 14px; }
      .details { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 18px 24px; margin: 0; }
      .details div { margin: 0; }
      dt { color: var(--muted); font-size: 13px; font-weight: 700; text-transform: uppercase; letter-spacing: .05em; margin-bottom: 4px; }
      dd { margin: 0; font-size: 17px; font-weight: 600; }
      .moyenne { color: var(--teal); font-size: 22px; }
      .hint { margin: 16px 0 0; color: var(--muted); font-size: 13px; }
      .grid { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 18px; margin-top: 16px; }
      .field { display: flex; flex-direction: column; gap: 6px; font-size: 14px; font-weight: 600; }
      .field em { color: #b00020; font-style: normal; }
      .field input, .field select { width: 100%; padding: 11px 12px; border: 1px solid var(--line); border-radius: 10px; font: inherit; font-weight: 400; background: #fff; color: var(--text); }
      .field input:focus, .field select:focus { border-color: var(--teal); outline: none; box-shadow: 0 0 0 3px rgba(27, 127, 158, .15); }
      .field input[aria-invalid='true'], .field select[aria-invalid='true'] { border-color: #b00020; }
      .error { color: #b00020; font-weight: 500; }
      .actions { margin-top: 24px; display: flex; flex-wrap: wrap; gap: 12px; }
      .success { margin: 16px 0 0; color: #136a3e; font-weight: 600; }
      .error-banner { margin: 16px 0 0; color: #b00020; font-weight: 600; }
      @media (max-width: 700px) {
        .grid, .details { grid-template-columns: 1fr; }
        .profile-page { margin: 20px auto; }
      }
    `,
  ],
})
export class StudentProfileComponent implements OnInit {
  private readonly profilService = inject(StudentProfileService);
  private readonly formBuilder = inject(FormBuilder);

  readonly text = fr;
  readonly loading = signal(true);
  readonly saving = signal(false);
  readonly success = signal(false);
  readonly error = signal('');
  readonly edition = signal(false);
  readonly profil = signal<StudentProfile | null>(null);
  readonly complet = computed(() => this.profil()?.complet ?? false);
  readonly anneeMax = new Date().getFullYear();
  readonly typesBacAffiches = computed(() => {
    const actuel = this.profil()?.typeBacOuDiplome;
    return actuel && !TYPES_BAC.includes(actuel) ? [actuel, ...TYPES_BAC] : TYPES_BAC;
  });

  readonly form = this.formBuilder.group({
    typeBacOuDiplome: ['', [Validators.required, Validators.maxLength(150)]],
    ville: ['', [Validators.required, Validators.maxLength(100)]],
    anneeBac: [null as number | null, [Validators.min(1950), Validators.max(this.anneeMax)]],
    mentionBac: ['', [Validators.maxLength(50)]],
    moyenneBac: [null as number | null, [Validators.min(0), Validators.max(20)]],
    moyenneExamenRegional: [null as number | null, [Validators.min(0), Validators.max(20)]],
    moyenneExamenNational: [null as number | null, [Validators.min(0), Validators.max(20)]],
  });

  ngOnInit() {
    this.charger();
  }

  ouvrirEdition() {
    this.success.set(false);
    this.error.set('');
    this.remplirFormulaire(this.profil());
    this.edition.set(true);
  }

  annulerEdition() {
    this.edition.set(false);
    this.remplirFormulaire(this.profil());
    this.error.set('');
  }

  submit() {
    this.success.set(false);
    this.error.set('');

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const valeurs = this.form.getRawValue();
    this.saving.set(true);
    this.profilService
      .enregistrer({
        typeBacOuDiplome: valeurs.typeBacOuDiplome ?? '',
        ville: valeurs.ville ?? '',
        anneeBac: valeurs.anneeBac ?? null,
        mentionBac: valeurs.mentionBac?.trim() || null,
        moyenneBac: valeurs.moyenneBac ?? null,
        moyenneExamenRegional: valeurs.moyenneExamenRegional ?? null,
        moyenneExamenNational: valeurs.moyenneExamenNational ?? null,
      })
      .pipe(finalize(() => this.saving.set(false)))
      .subscribe({
        next: (profil) => {
          this.profil.set(profil);
          this.remplirFormulaire(profil);
          this.edition.set(false);
          this.success.set(true);
        },
        error: (erreur: unknown) => this.error.set(this.messageErreur(erreur)),
      });
  }

  rafraichirProfil() {
    this.charger(false);
  }

  typeBacChoisi(typeBac: string) {
    if (this.edition()) {
      this.form.controls.typeBacOuDiplome.setValue(typeBac);
      this.form.controls.typeBacOuDiplome.markAsDirty();
    }
  }

  moyenneAffichee(): string {
    const moyenne = this.profil()?.moyenne;
    return moyenne == null ? '—' : moyenne.toFixed(2).replace('.', ',');
  }

  noteAffichee(note: number | null | undefined): string {
    return note == null ? '—' : `${note.toFixed(2).replace('.', ',')} / 20`;
  }

  champInvalide(champ: ChampProfil): boolean {
    const controle = this.form.get(champ);
    return !!controle && controle.invalid && (controle.touched || controle.dirty);
  }

  messageErreurChamp(champ: ChampProfil): string {
    const controle = this.form.get(champ);
    if (controle?.hasError('required')) {
      return this.text.common.required;
    }
    if (controle?.hasError('maxlength')) {
      return this.text.common.maxLength;
    }
    if (controle?.hasError('min') || controle?.hasError('max')) {
      return champ === 'anneeBac' ? this.text.common.invalidYear : this.text.common.noteRange;
    }
    return this.text.common.invalid;
  }

  private charger(montrerChargement = true) {
    if (montrerChargement) {
      this.loading.set(true);
      this.error.set('');
    }
    this.profilService
      .charger()
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (profil) => {
          this.profil.set(profil);
          if (profil.complet) {
            this.remplirFormulaire(profil);
          }
        },
        error: (erreur: unknown) => this.error.set(this.messageErreur(erreur)),
      });
  }

  private remplirFormulaire(profil: StudentProfile | null) {
    this.form.patchValue({
      typeBacOuDiplome: profil?.typeBacOuDiplome ?? '',
      ville: profil?.ville ?? '',
      anneeBac: profil?.anneeBac ?? null,
      mentionBac: profil?.mentionBac ?? '',
      moyenneBac: profil?.moyenneBac ?? null,
      moyenneExamenRegional: profil?.moyenneExamenRegional ?? null,
      moyenneExamenNational: profil?.moyenneExamenNational ?? null,
    });
    this.form.markAsPristine();
    this.form.markAsUntouched();
  }

  private messageErreur(erreur: unknown): string {
    if (erreur instanceof HttpErrorResponse) {
      if (erreur.status === 401) return this.text.common.sessionExpired;
      if (erreur.status === 403) return this.text.common.forbidden;
      if (erreur.status === 0 || erreur.status === 502) return this.text.common.serverUnavailable;
    }
    return this.text.common.genericError;
  }
}
