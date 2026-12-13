import { Component, inject, OnInit, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { fr } from '../i18n/fr';
import { StudentProfileService } from './student-profile.service';

type ChampProfil = 'niveauEtudes' | 'typeBacOuDiplome' | 'moyenne' | 'ville';

@Component({
  selector: 'app-student-profile',
  standalone: true,
  imports: [ReactiveFormsModule],
  template: `
    <section class="profile-page container">
      <header class="intro">
        <p class="eyebrow">{{ text.profile.eyebrow }}</p>
        <h1>{{ text.profile.title }}</h1>
        <p>{{ text.profile.intro }}</p>
      </header>

      <div class="profile-card">
        @if (loading()) {
          <p role="status">{{ text.profile.messages.loading }}</p>
        } @else {
          @if (!complet()) {
            <p class="notice">{{ text.profile.empty }}</p>
          }

          <form [formGroup]="form" (ngSubmit)="submit()" novalidate>
            <div class="grid">
              <label class="field">
                <span>{{ text.profile.fields.niveauEtudes }} <em aria-hidden="true">*</em></span>
                <input
                  type="text"
                  formControlName="niveauEtudes"
                  [placeholder]="text.profile.placeholders.niveauEtudes"
                  [attr.aria-invalid]="champInvalide('niveauEtudes')"
                  autocomplete="off"
                />
                @if (champInvalide('niveauEtudes')) {
                  <small class="error">{{ messageErreurChamp('niveauEtudes') }}</small>
                }
              </label>

              <label class="field">
                <span>{{ text.profile.fields.typeBacOuDiplome }} <em aria-hidden="true">*</em></span>
                <input
                  type="text"
                  formControlName="typeBacOuDiplome"
                  [placeholder]="text.profile.placeholders.typeBacOuDiplome"
                  [attr.aria-invalid]="champInvalide('typeBacOuDiplome')"
                  autocomplete="off"
                />
                @if (champInvalide('typeBacOuDiplome')) {
                  <small class="error">{{ messageErreurChamp('typeBacOuDiplome') }}</small>
                }
              </label>

              <label class="field">
                <span>{{ text.profile.fields.moyenne }} <em aria-hidden="true">*</em></span>
                <input
                  type="number"
                  formControlName="moyenne"
                  min="0"
                  max="20"
                  step="0.01"
                  inputmode="decimal"
                  [attr.aria-invalid]="champInvalide('moyenne')"
                  [attr.aria-describedby]="'moyenne-aide'"
                />
                <small id="moyenne-aide" class="hint">{{ text.profile.hints.moyenne }}</small>
                @if (champInvalide('moyenne')) {
                  <small class="error">{{ messageErreurChamp('moyenne') }}</small>
                }
              </label>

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
              <button class="btn primary" type="submit" [disabled]="saving()">
                {{ saving() ? text.profile.actions.saving : text.profile.actions.save }}
              </button>
            </div>

            @if (success()) {
              <p class="success" role="status">{{ text.profile.messages.saved }}</p>
            }
            @if (error()) {
              <p class="error-banner" role="alert">{{ error() }}</p>
            }
          </form>
        }
      </div>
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
      .notice { margin: 0 0 18px; padding: 12px 14px; border-radius: 10px; background: var(--mint); color: var(--navy); font-size: 14px; }
      .grid { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 18px; }
      .field { display: flex; flex-direction: column; gap: 6px; font-size: 14px; font-weight: 600; }
      .field em { color: #b00020; font-style: normal; }
      .field input { width: 100%; padding: 11px 12px; border: 1px solid var(--line); border-radius: 10px; font: inherit; font-weight: 400; background: #fff; color: var(--text); }
      .field input:focus { border-color: var(--teal); outline: none; box-shadow: 0 0 0 3px rgba(27, 127, 158, .15); }
      .field input[aria-invalid='true'] { border-color: #b00020; }
      .hint { color: var(--muted); font-weight: 400; }
      .error { color: #b00020; font-weight: 500; }
      .actions { margin-top: 24px; display: flex; flex-wrap: wrap; gap: 12px; }
      .success { margin: 16px 0 0; color: #136a3e; font-weight: 600; }
      .error-banner { margin: 16px 0 0; color: #b00020; font-weight: 600; }
      @media (max-width: 700px) {
        .grid { grid-template-columns: 1fr; }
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
  readonly complet = signal(false);
  readonly error = signal('');

  readonly form = this.formBuilder.group({
    niveauEtudes: ['', [Validators.required, Validators.maxLength(100)]],
    typeBacOuDiplome: ['', [Validators.required, Validators.maxLength(150)]],
    moyenne: this.formBuilder.control<number | null>(null, [
      Validators.required,
      Validators.min(0),
      Validators.max(20),
    ]),
    ville: ['', [Validators.required, Validators.maxLength(100)]],
  });

  ngOnInit() {
    this.charger();
    this.form.valueChanges.subscribe(() => this.success.set(false));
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
        niveauEtudes: valeurs.niveauEtudes ?? '',
        typeBacOuDiplome: valeurs.typeBacOuDiplome ?? '',
        moyenne: Number(valeurs.moyenne),
        ville: valeurs.ville ?? '',
      })
      .pipe(finalize(() => this.saving.set(false)))
      .subscribe({
        next: (profil) => {
          this.complet.set(profil.complet);
          this.form.patchValue({
            niveauEtudes: profil.niveauEtudes ?? '',
            typeBacOuDiplome: profil.typeBacOuDiplome ?? '',
            moyenne: profil.moyenne,
            ville: profil.ville ?? '',
          });
          this.success.set(true);
        },
        error: (erreur: unknown) => this.error.set(this.messageErreur(erreur)),
      });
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
    return this.text.common.invalid;
  }

  private charger() {
    this.loading.set(true);
    this.error.set('');
    this.profilService
      .charger()
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (profil) => {
          this.complet.set(profil.complet);
          if (profil.complet) {
            this.form.patchValue({
              niveauEtudes: profil.niveauEtudes ?? '',
              typeBacOuDiplome: profil.typeBacOuDiplome ?? '',
              moyenne: profil.moyenne,
              ville: profil.ville ?? '',
            });
          }
        },
        error: (erreur: unknown) => this.error.set(this.messageErreur(erreur)),
      });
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
