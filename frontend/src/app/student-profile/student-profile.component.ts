import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { AuthService } from '../auth/auth.service';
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
      <header class="page-head">
        <h1>{{ text.profile.title }}</h1>
        <p>{{ text.profile.intro }}</p>
      </header>

      <article class="account-card">
        <div class="identity">
          <span class="avatar" aria-hidden="true">{{ initiales }}</span>
          <div class="identity-text">
            <h2 class="identity-name">{{ nomUtilisateur }}</h2>
            <p class="identity-email">{{ emailUtilisateur }}</p>
          </div>
        </div>
        <dl class="account-grid">
          <div>
            <dt>{{ text.profile.fields.role }}</dt>
            <dd>{{ roleLibelle }}</dd>
          </div>
          <div>
            <dt>{{ text.profile.fields.provider }}</dt>
            <dd>{{ fournisseurLibelle }}</dd>
          </div>
          <div>
            <dt>{{ text.profile.fields.createdAt }}</dt>
            <dd>{{ membreDepuis }}</dd>
          </div>
          <div>
            <dt>{{ text.profile.fields.statut }}</dt>
            <dd class="statut" [class.actif]="utilisateur?.actif">{{ statutLibelle }}</dd>
          </div>
        </dl>
      </article>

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
              <div class="empty-state">
                <p class="notice">{{ text.profile.empty }}</p>
                <button class="btn primary" type="button" (click)="ouvrirEdition()">
                  {{ text.profile.emptyCta }}
                </button>
              </div>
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
              <dl class="details details-autres">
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
      .profile-page { max-width: 960px; margin: 32px auto 48px; }
      .page-head { margin-bottom: 22px; }
      h1 { margin: 0 0 8px; font-size: clamp(24px, 3vw, 30px); letter-spacing: -.02em; }
      .page-head p { margin: 0; color: var(--muted); line-height: 1.6; max-width: 660px; }
      .account-card, .profile-card { background: var(--surface); border: 1px solid var(--line); border-radius: 18px; padding: clamp(20px, 3vw, 28px); box-shadow: 0 18px 40px -34px rgba(14,31,77,.45); }
      .account-card { margin-bottom: 18px; }
      .identity { display: flex; align-items: center; gap: 16px; padding-bottom: 20px; border-bottom: 1px solid var(--line); }
      .avatar { width: 64px; height: 64px; flex: 0 0 auto; border-radius: 50%; display: grid; place-items: center; background: linear-gradient(135deg, var(--navy), var(--teal)); color: #fff; font-size: 22px; font-weight: 800; letter-spacing: .02em; }
      .identity-text { min-width: 0; }
      .identity-name { margin: 0; font-size: 22px; letter-spacing: -.01em; }
      .identity-email { margin: 4px 0 0; color: var(--muted); font-size: 14px; overflow-wrap: anywhere; }
      .account-grid { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 12px; margin: 18px 0 0; }
      .account-grid div { padding: 12px 14px; border-radius: 12px; background: #f7f9fe; border: 1px solid #edf1fb; }
      .card-head { display: flex; align-items: center; justify-content: space-between; gap: 16px; margin-bottom: 4px; }
      h2 { margin: 0; font-size: 20px; }
      .section-title { display: flex; align-items: center; gap: 12px; margin: 24px 0 12px; font-size: 13px; font-weight: 700; letter-spacing: .06em; text-transform: uppercase; color: var(--teal-dark); }
      .section-title::after { content: ''; flex: 1; height: 1px; background: var(--line); }
      .notice { margin: 14px 0 0; padding: 12px 14px; border-radius: 10px; background: var(--mint); color: var(--navy); font-size: 14px; }
      .empty-state { display: flex; flex-wrap: wrap; align-items: center; justify-content: space-between; gap: 14px; margin-top: 16px; padding: 16px 18px; border-radius: 14px; background: var(--mint); border: 1px solid #bfe4d8; }
      .empty-state .notice { margin: 0; padding: 0; background: none; }
      .details { display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 12px; margin: 0; }
      .details-autres { grid-template-columns: repeat(2, minmax(0, 1fr)); }
      .details div { margin: 0; padding: 14px 16px; border: 1px solid var(--line); border-radius: 12px; background: #fbfcff; }
      dt { color: var(--muted); font-size: 11px; font-weight: 700; text-transform: uppercase; letter-spacing: .06em; margin-bottom: 5px; }
      dd { margin: 0; font-size: 16px; font-weight: 600; overflow-wrap: anywhere; }
      .statut { color: #a01818; }
      .statut.actif { color: #136a3e; }
      .moyenne { color: var(--teal); font-size: 22px; }
      .hint { margin: 14px 0 0; color: var(--muted); font-size: 13px; }
      .grid { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 14px; margin-top: 4px; }
      .field { display: flex; flex-direction: column; gap: 6px; font-size: 13px; font-weight: 700; color: var(--navy); }
      .field em { color: #b00020; font-style: normal; }
      .field input, .field select { width: 100%; padding: 11px 12px; border: 1px solid var(--line); border-radius: 10px; font: inherit; font-weight: 500; background: #fff; color: var(--text); transition: border-color .2s, box-shadow .2s; }
      .field input:focus, .field select:focus { border-color: var(--teal); outline: none; box-shadow: 0 0 0 3px rgba(27, 127, 158, .15); }
      .field input[aria-invalid='true'], .field select[aria-invalid='true'] { border-color: #b00020; }
      .error { color: #b00020; font-weight: 500; }
      .actions { margin-top: 24px; display: flex; flex-wrap: wrap; justify-content: flex-end; gap: 10px; }
      .profile-card .btn.ghost { border-color: var(--line); background: #fff; }
      .success { margin: 16px 0 0; color: #136a3e; font-weight: 600; }
      .error-banner { margin: 16px 0 0; color: #b00020; font-weight: 600; }
      @media (max-width: 800px) {
        .account-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); }
        .details { grid-template-columns: repeat(2, minmax(0, 1fr)); }
      }
      @media (max-width: 700px) {
        .grid, .details, .details-autres { grid-template-columns: 1fr; }
        .profile-page { margin: 20px auto 36px; }
      }
      @media (max-width: 460px) {
        .account-grid { grid-template-columns: 1fr; }
        .identity { flex-direction: column; align-items: flex-start; }
      }
    `,
  ],
})
export class StudentProfileComponent implements OnInit {
  private readonly profilService = inject(StudentProfileService);
  private readonly formBuilder = inject(FormBuilder);
  private readonly auth = inject(AuthService);

  readonly text = fr;
  get utilisateur() {
    return this.auth.currentUser;
  }
  get nomUtilisateur() {
    return this.utilisateur?.name?.trim() || '—';
  }
  get emailUtilisateur() {
    return this.utilisateur?.email || '—';
  }
  get initiales() {
    return this.nomUtilisateur
      .split(/\s+/)
      .filter((part) => part !== '—')
      .slice(0, 2)
      .map((part) => part[0]!.toUpperCase())
      .join('') || '?';
  }
  get roleLibelle() {
    const role = this.utilisateur?.role;
    if (!role) return '—';
    return role === 'ADMIN' ? this.text.profile.roles.admin : this.text.profile.roles.student;
  }
  get fournisseurLibelle() {
    const provider = this.utilisateur?.provider?.toUpperCase();
    if (!provider || provider === 'LOCAL') return this.text.profile.providers.local;
    if (provider === 'GOOGLE') return this.text.profile.providers.google;
    return provider;
  }
  get membreDepuis() {
    const iso = this.utilisateur?.createdAt;
    if (!iso) return '—';
    const date = new Date(iso);
    if (Number.isNaN(date.getTime())) return '—';
    return date.toLocaleDateString('fr-FR', { day: 'numeric', month: 'long', year: 'numeric', timeZone: 'UTC' });
  }
  get statutLibelle() {
    if (!this.utilisateur) return '—';
    return this.utilisateur.actif ? this.text.profile.status.actif : this.text.profile.status.inactif;
  }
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
