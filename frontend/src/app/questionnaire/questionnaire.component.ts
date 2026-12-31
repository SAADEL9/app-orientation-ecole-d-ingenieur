import { AfterViewInit, Component, OnDestroy, ViewChild, inject } from '@angular/core';
import { AbstractControl, FormControl, FormGroup, ReactiveFormsModule, ValidationErrors, ValidatorFn, Validators } from '@angular/forms';
import { StepperSelectionEvent } from '@angular/cdk/stepper';
import { Router } from '@angular/router';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatRadioModule } from '@angular/material/radio';
import { MatSelect, MatSelectChange, MatSelectModule } from '@angular/material/select';
import { MatStepper, MatStepperModule } from '@angular/material/stepper';
import { Subscription } from 'rxjs';
import { QUESTIONNAIRE_STEPS, QuestionnaireField, QuestionnaireStep } from './questionnaire.config';
import { QuestionnaireService } from './questionnaire.service';

const minArrayLength = (min: number): ValidatorFn => (control: AbstractControl): ValidationErrors | null =>
  Array.isArray(control.value) && control.value.length >= min ? null : { minSelections: { min } };

@Component({
  selector: 'app-questionnaire',
  standalone: true,
  imports: [ReactiveFormsModule, MatStepperModule, MatFormFieldModule, MatInputModule, MatRadioModule, MatSelectModule],
  template: `
    <main class="questionnaire-page">
      <header class="page-heading">
        <h1>Questionnaire d’orientation</h1>
        <p>Réponds à quelques questions pour préparer tes recommandations d’écoles et de filières.</p>
      </header>

      <section class="questionnaire-card" aria-label="Questionnaire d’orientation">
        <header class="quiz-head">
          <div class="quiz-top">
            <div>
              <span class="quiz-eyebrow">Étape {{ activeIndex + 1 }} sur {{ steps.length }}</span>
              <h2 class="quiz-title">{{ steps[activeIndex].title }}</h2>
            </div>
            <span class="quiz-pct">{{ progress }} %</span>
          </div>
          <div class="quiz-progress" role="progressbar" [attr.aria-valuenow]="progress" aria-valuemin="0" aria-valuemax="100" aria-label="Progression du questionnaire">
            <span [style.width.%]="progress"></span>
          </div>
          <ol class="quiz-steps" aria-label="Étapes du questionnaire">
            @for (step of steps; track step.id; let i = $index) {
              <li class="quiz-step" [class.done]="i < activeIndex" [class.current]="i === activeIndex" [attr.aria-current]="i === activeIndex ? 'step' : null">
                <span class="quiz-step-dot" aria-hidden="true">{{ i < activeIndex ? '✓' : i + 1 }}</span>
                <span class="quiz-step-label">{{ step.title }}</span>
              </li>
            }
          </ol>
        </header>

        <mat-stepper #stepper linear (selectionChange)="onStepChange($event)">
          @for (step of steps; track step.id; let i = $index) {
            <mat-step [stepControl]="stepGroup(step)">
              <form [formGroup]="stepGroup(step)" (ngSubmit)="i === steps.length - 1 ? submit() : suivant()" class="step-content">
                <p class="step-desc">{{ step.description }}</p>

                <div class="fields">
                  @for (field of step.fields; track field.id) {
                    @if (fieldVisible(field)) {
                      <div class="question" [class.span-full]="field.kind === 'multiple' || field.kind === 'ordered-multiple' || field.kind === 'scale'" [class.question-error]="showError(step, field)">
                        <label class="question-label" [attr.id]="field.id + '-label'">{{ field.label }}@if (field.required) { <span class="required-mark" aria-hidden="true">*</span> }</label>
                        @if (field.hint) { <p class="hint">{{ field.hint }}</p> }

                        @switch (field.kind) {
                          @case ('select') {
                            <mat-form-field appearance="outline" subscriptSizing="dynamic" class="full-width">
                              <mat-select [formControlName]="field.id" [attr.aria-labelledby]="field.id + '-label'" placeholder="Sélectionne une option" (selectionChange)="selectionChanged($event)">
                                @for (option of field.options; track option.value) { <mat-option [value]="option.value">{{ option.label }}</mat-option> }
                              </mat-select>
                              @if (controlValue(step, field)) { <button type="button" matSuffix class="clear-select" (mousedown)="$event.preventDefault()" (click)="clearField(step, field)" [attr.aria-label]="'Retirer la réponse : ' + field.label">×</button> }
                              @if (showError(step, field)) { <mat-error>{{ errorMessage(step, field) }}</mat-error> }
                            </mat-form-field>
                          }
                          @case ('conditional-select') {
                            <mat-form-field appearance="outline" subscriptSizing="dynamic" class="full-width">
                              <mat-select [formControlName]="field.id" [attr.aria-labelledby]="field.id + '-label'" placeholder="Sélectionne une option" (selectionChange)="selectionChanged($event)">
                                @for (option of field.options; track option.value) { <mat-option [value]="option.value">{{ option.label }}</mat-option> }
                              </mat-select>
                              @if (controlValue(step, field)) { <button type="button" matSuffix class="clear-select" (mousedown)="$event.preventDefault()" (click)="clearField(step, field)" [attr.aria-label]="'Retirer la réponse : ' + field.label">×</button> }
                              @if (showError(step, field)) { <mat-error>{{ errorMessage(step, field) }}</mat-error> }
                            </mat-form-field>
                          }
                          @case ('number') {
                            <mat-form-field appearance="outline" subscriptSizing="dynamic" class="full-width">
                              <input matInput type="number" placeholder="Ex. 15.5" [min]="field.min ?? null" [max]="field.max ?? null" [step]="field.step ?? null" [formControlName]="field.id" [attr.aria-labelledby]="field.id + '-label'" />
                              <span matTextSuffix class="unit">/ 20</span>
                              @if (showError(step, field)) { <mat-error>{{ errorMessage(step, field) }}</mat-error> }
                            </mat-form-field>
                          }
                          @case ('multiple') {
                            <mat-form-field appearance="outline" subscriptSizing="dynamic" class="full-width">
                              <mat-select multiple [formControlName]="field.id" [attr.aria-labelledby]="field.id + '-label'" placeholder="Sélectionne un ou plusieurs choix" (selectionChange)="multiSelectionChanged(step, field, $event)">
                                @for (option of availableOptions(field); track option.value) { <mat-option [value]="option.value" [disabled]="choiceDisabled(step, field, option.value)">{{ option.label }}</mat-option> }
                              </mat-select>
                              @if (showError(step, field)) { <mat-error>{{ errorMessage(step, field) }}</mat-error> }
                            </mat-form-field>
                            @if (selectedValues(step, field).length) {
                              <div class="selection-chips" aria-label="Sélections — appuie sur retirer pour supprimer un choix">
                                @for (value of selectedValues(step, field); track value) {
                                  <button type="button" class="selection-chip" (click)="toggleChoice(step, field, value, false)" [attr.aria-label]="'Retirer ' + optionLabel(field, value)">{{ optionLabel(field, value) }} <span aria-hidden="true">×</span></button>
                                }
                              </div>
                            }
                          }
                          @case ('ordered-multiple') {
                            <mat-form-field appearance="outline" subscriptSizing="dynamic" class="full-width">
                              <mat-select multiple [formControlName]="field.id" [attr.aria-labelledby]="field.id + '-label'" placeholder="Sélectionne un ou plusieurs choix" (selectionChange)="multiSelectionChanged(step, field, $event)">
                                @for (option of availableOptions(field); track option.value) { <mat-option [value]="option.value" [disabled]="choiceDisabled(step, field, option.value)">{{ option.label }}</mat-option> }
                              </mat-select>
                              @if (showError(step, field)) { <mat-error>{{ errorMessage(step, field) }}</mat-error> }
                            </mat-form-field>
                            @if (selectedValues(step, field).length) {
                              <ol class="ordered-list" aria-label="Ordre de préférence">
                                @for (value of selectedValues(step, field); track value; let index = $index) {
                                  <li><span class="rank">{{ index + 1 }}</span><span class="ordered-label">{{ optionLabel(field, value) }}</span><button type="button" (click)="toggleChoice(step, field, value, false)" [attr.aria-label]="'Retirer ' + optionLabel(field, value)">Retirer</button></li>
                                }
                              </ol>
                            }
                          }
                          @case ('scale') {
                            <div class="scale-copy"><span>{{ scaleLow(field) }}</span><span>{{ scaleHigh(field) }}</span></div>
                            <mat-radio-group class="scale-options" [formControlName]="field.id" [attr.aria-labelledby]="field.id + '-label'">
                              @for (value of range(field.min!, field.max!); track value) { <mat-radio-button [value]="value" color="primary">{{ value }}</mat-radio-button> }
                            </mat-radio-group>
                            @if (showError(step, field)) { <p class="field-error" role="alert">{{ errorMessage(step, field) }}</p> }
                          }
                        }
                      </div>
                    }
                  }
                </div>

                @if (i === steps.length - 1) {
                  <section class="summary" aria-labelledby="summary-title">
                    <h3 id="summary-title">Récapitulatif de tes réponses</h3>
                    <div class="summary-grid">
                      @for (summaryStep of steps; track summaryStep.id) {
                        <div class="summary-section"><h4>{{ summaryStep.title }}</h4>
                          @for (field of summaryStep.fields; track field.id) {
                            @if (fieldVisible(field)) { <p><span>{{ field.label }}</span><strong>{{ displayValue(summaryStep, field) }}</strong></p> }
                          }
                        </div>
                      }
                    </div>
                  </section>
                }

                <div class="step-actions">
                  <button type="button" class="qbtn ghost" (click)="precedent()" [disabled]="i === 0">Précédent</button>
                  <span class="autosave-status" role="status">{{ savedMessage }}</span>
                  @if (i < steps.length - 1) {
                    <button type="button" class="qbtn primary" (click)="suivant()">Suivant <span aria-hidden="true">→</span></button>
                  } @else {
                    <button type="submit" class="qbtn primary" [disabled]="submitting">Voir mes recommandations</button>
                  }
                </div>
              </form>
            </mat-step>
          }
        </mat-stepper>
        @if (confirmation) { <div class="confirmation" role="status" aria-live="polite">{{ confirmation }}</div> }
      </section>
    </main>
  `,
  styles: [`
    :host { display:block; color:var(--navy); --mat-sys-primary:#1b7f9e; --field-border:#dbe3f2; --field-bg:#fbfcff; }
    .questionnaire-page { width:min(900px,100% - 40px); margin:0 auto; padding:38px 0 68px; }
    .page-heading { max-width:620px; margin:0 auto 26px; text-align:center; }
    h1 { margin:0; font-size:clamp(22px,3.2vw,30px); letter-spacing:-.035em; }
    .page-heading>p:last-child { margin:10px 0 0; color:var(--muted); font-size:14.5px; line-height:1.6; }
    .questionnaire-card { padding:clamp(20px,3.4vw,34px); border:1px solid var(--line); border-radius:22px; background:#fff; box-shadow:0 24px 60px -36px rgba(14,31,77,.35); }

    .quiz-head { margin-bottom:24px; padding-bottom:22px; border-bottom:1px solid #eef2f9; }
    .quiz-top { display:flex; align-items:flex-end; justify-content:space-between; gap:16px; margin-bottom:14px; }
    .quiz-eyebrow { display:block; color:var(--teal-dark); font-size:11.5px; font-weight:800; letter-spacing:.09em; text-transform:uppercase; }
    .quiz-title { margin:4px 0 0; font-size:20px; letter-spacing:-.02em; }
    .quiz-pct { flex:0 0 auto; padding:6px 12px; border-radius:999px; background:var(--mint); color:var(--teal-dark); font-size:12.5px; font-weight:800; }
    .quiz-progress { height:6px; margin-bottom:16px; border-radius:999px; background:#e8eef8; overflow:hidden;
      span { display:block; height:100%; border-radius:inherit; background:linear-gradient(90deg,var(--teal),var(--navy)); transition:width .3s ease; } }
    .quiz-steps { list-style:none; display:grid; grid-template-columns:repeat(5,minmax(0,1fr)); gap:8px; margin:0; padding:0; }
    .quiz-step { display:flex; flex-direction:column; gap:6px; min-width:0; }
    .quiz-step-dot { width:27px; height:27px; display:grid; place-items:center; border-radius:50%; background:#eef2f9; color:#6b7892; font-size:12px; font-weight:800; transition:background .2s,color .2s,box-shadow .2s; }
    .quiz-step-label { color:#8a96ad; font-size:11.5px; font-weight:600; line-height:1.3; }
    .quiz-step.current .quiz-step-dot { background:var(--navy); color:#fff; box-shadow:0 0 0 4px rgba(27,127,158,.15); }
    .quiz-step.current .quiz-step-label { color:var(--navy); font-weight:800; }
    .quiz-step.done .quiz-step-dot { background:var(--mint); color:var(--teal-dark); }
    .quiz-step.done .quiz-step-label { color:var(--muted); }

    :host ::ng-deep .mat-horizontal-stepper-header-container { display:none !important; }
    :host ::ng-deep .mat-horizontal-content-container { padding:0 !important; background:transparent !important; }
    :host ::ng-deep .mat-horizontal-stepper-content { background:transparent !important; }
    :host ::ng-deep mat-stepper.mat-stepper-horizontal { background:transparent !important; }
    :host ::ng-deep mat-form-field .mat-mdc-select-arrow,
    :host ::ng-deep mat-form-field .mat-mdc-select-arrow svg { color:#6b7892 !important; }

    .step-content { padding-top:0; }
    .step-desc { margin:0 0 22px; color:var(--muted); font-size:14.5px; line-height:1.6; }
    .fields { display:grid; grid-template-columns:repeat(2,minmax(0,1fr)); gap:20px 22px; align-items:start; }
    .question { margin:0; min-width:0; }
    .question.span-full { grid-column:1 / -1; }
    .question-label { display:block; margin-bottom:7px; color:var(--navy); font-size:14px; font-weight:700; line-height:1.4; }
    .required-mark { margin-left:4px; color:#d92d20; }
    .hint { margin:0 0 8px; color:#6b7892; font-size:12.5px; line-height:1.5; }

    mat-form-field { width:100%; }
    ::ng-deep mat-form-field.mat-mdc-form-field { font-family:var(--font); font-size:14.5px; line-height:1.4; }
    ::ng-deep mat-form-field .mdc-text-field--outlined { background:var(--field-bg); }
    ::ng-deep mat-form-field .mat-mdc-text-field-wrapper { padding:0; }
    ::ng-deep mat-form-field .mdc-notched-outline__leading { width:12px !important; border-radius:12px 0 0 12px; }
    ::ng-deep mat-form-field .mdc-notched-outline__trailing { border-radius:0 12px 12px 0; }
    ::ng-deep mat-form-field .mdc-notched-outline__leading,
    ::ng-deep mat-form-field .mdc-notched-outline__notch,
    ::ng-deep mat-form-field .mdc-notched-outline__trailing { border-color:var(--field-border) !important; }
    ::ng-deep mat-form-field .mdc-notched-outline__notch { border-left:0 !important; }
    ::ng-deep mat-form-field.mat-focused .mdc-notched-outline__leading,
    ::ng-deep mat-form-field.mat-focused .mdc-notched-outline__notch,
    ::ng-deep mat-form-field.mat-focused .mdc-notched-outline__trailing { border-color:var(--teal) !important; }
    ::ng-deep mat-form-field.ng-touched.mat-form-field-invalid .mdc-notched-outline__leading,
    ::ng-deep mat-form-field.ng-touched.mat-form-field-invalid .mdc-notched-outline__notch,
    ::ng-deep mat-form-field.ng-touched.mat-form-field-invalid .mdc-notched-outline__trailing { border-color:#d92d20 !important; }
    ::ng-deep mat-form-field .mdc-text-field { height:52px; padding-left:14px; padding-right:8px; }
    ::ng-deep mat-form-field .mat-mdc-form-field-infix { padding-top:13px; padding-bottom:13px; min-height:52px; }
    ::ng-deep mat-form-field .mat-mdc-select-arrow { color:#6b7892; }
    ::ng-deep mat-form-field .mat-mdc-select-placeholder,
    ::ng-deep mat-form-field input::placeholder { color:#8b97ad !important; opacity:1 !important; }
    ::ng-deep mat-form-field .mat-mdc-select-value-text { color:var(--navy); font-weight:600; }
    ::ng-deep mat-form-field input { color:var(--navy); font-weight:600; }
    ::ng-deep mat-form-field .mat-mdc-form-field-text-suffix { color:#6b7892; font-size:13px; padding-left:4px; }
    ::ng-deep mat-form-field .mat-mdc-form-field-icon-suffix { padding:0 8px 0 0; }
    .clear-select { width:24px; height:24px; display:grid; place-items:center; padding:0; border:0; border-radius:50%; background:#eef2f8; color:#55627f; font-size:16px; line-height:1; }
    .clear-select:hover { background:#dfe7f4; color:var(--navy); }
    ::ng-deep .mat-mdc-form-field-error { font-size:12px; }

    .selection-chips { display:flex; flex-wrap:wrap; gap:8px; margin:10px 0 0; }
    .selection-chip { display:inline-flex; align-items:center; gap:6px; padding:6px 10px 6px 12px; border:1px solid #bfe3da; border-radius:999px; background:#eaf8f4; color:#0e4f45; font-size:12.5px; font-weight:700; }
    .selection-chip span { color:#136a86; font-size:15px; line-height:1; }
    .selection-chip:hover { border-color:#8bcfc0; }

    .ordered-list { display:flex; flex-direction:column; gap:8px; max-width:560px; margin:10px 0 0; padding:0; list-style:none; }
    .ordered-list li { display:flex; align-items:center; gap:10px; padding:8px 10px; border:1px solid var(--line); border-radius:11px; background:var(--field-bg); color:var(--navy); font-size:13.5px; font-weight:600; }
    .ordered-label { flex:1; min-width:0; }
    .ordered-list li button { padding:4px 7px; border:0; border-radius:7px; background:transparent; color:#6b7892; font-size:12px; font-weight:700; }
    .ordered-list li button:hover { background:#eef2f8; color:#b42318; }
    .rank { width:24px; height:24px; flex:0 0 auto; display:grid; place-items:center; border-radius:50%; background:var(--mint); color:var(--teal-dark); font-size:11.5px; font-weight:800; }

    .scale-copy { display:flex; justify-content:space-between; max-width:560px; margin:-2px 0 8px; color:#6b7892; font-size:12px; }
    .scale-options { display:grid; grid-template-columns:repeat(5,minmax(0,1fr)); gap:8px; max-width:560px; }
    .scale-options ::ng-deep mat-radio-button { display:block; }
    .scale-options ::ng-deep .mdc-form-field { position:relative; width:100%; }
    .scale-options ::ng-deep .mdc-radio { position:absolute; width:1px; height:1px; overflow:hidden; clip:rect(0 0 0 0); opacity:0; }
    .scale-options ::ng-deep .mdc-label { display:flex; width:100%; min-height:42px; align-items:center; justify-content:center; padding:0; border:1.5px solid var(--field-border); border-radius:11px; background:var(--field-bg); color:var(--navy); font-family:var(--font); font-size:14px; font-weight:700; cursor:pointer; transition:background .15s,border-color .15s,color .15s; }
    .scale-options ::ng-deep .mdc-label:hover { border-color:#9db4d6; }
    .scale-options ::ng-deep mat-radio-button.mat-mdc-radio-checked .mdc-label,
    .scale-options ::ng-deep mat-radio-button:has(.mdc-radio__native-control:checked) .mdc-label { border-color:var(--teal); background:var(--teal); color:#fff; }
    .scale-options ::ng-deep mat-radio-button:has(.mdc-radio__native-control:focus-visible) .mdc-label { outline:3px solid var(--teal); outline-offset:2px; }
    .field-error { margin:7px 0 0; color:#b42318; font-size:12px; }

    .step-actions { display:flex; align-items:center; gap:12px; margin-top:26px; padding-top:20px; border-top:1px solid #eef2f9; }
    .autosave-status { display:inline-flex; align-items:center; gap:6px; margin-left:auto; margin-right:4px; color:#8592aa; font-size:12px; }
    .autosave-status::before { content:''; width:6px; height:6px; border-radius:50%; background:#2f9e77; }
    .qbtn { display:inline-flex; align-items:center; justify-content:center; gap:8px; min-height:42px; padding:10px 20px; border:1.5px solid transparent; border-radius:11px; font-family:var(--font); font-size:14px; font-weight:700; transition:background .2s,border-color .2s,box-shadow .2s; }
    .qbtn.ghost { border-color:var(--field-border); background:#fff; color:var(--navy); }
    .qbtn.ghost:hover:not(:disabled) { border-color:#9db4d6; background:#f8fafd; }
    .qbtn.primary { background:var(--navy); color:#fff; box-shadow:0 14px 24px -16px rgba(14,31,77,.7); }
    .qbtn.primary:hover:not(:disabled) { background:var(--navy-soft); }
    .qbtn.ghost:disabled { border-color:#e8eef7; background:#f8fafd; color:#a3aec0; opacity:1; }
    .qbtn.primary:disabled { opacity:.45; }
    .qbtn:disabled { cursor:not-allowed; box-shadow:none; }

    .summary { margin-top:26px; padding:20px; border:1px solid var(--line); border-radius:16px; background:#f8fafd; }
    .summary h3 { margin:0; font-size:16px; }
    .summary-grid { display:grid; grid-template-columns:repeat(2,minmax(0,1fr)); gap:12px; margin-top:14px; }
    .summary-section { padding:13px 14px; border:1px solid #e7edf8; border-radius:12px; background:#fff; }
    .summary-section h4 { margin:0 0 8px; color:var(--teal-dark); font-size:11.5px; font-weight:800; letter-spacing:.06em; text-transform:uppercase; }
    .summary-section p { display:flex; justify-content:space-between; gap:14px; margin:6px 0; color:var(--muted); font-size:12.5px; }
    .summary-section strong { color:var(--navy); text-align:right; }
    .confirmation { margin-top:18px; padding:13px 16px; border-radius:11px; background:var(--mint); color:#105744; font-size:13.5px; font-weight:700; }

    @media (max-width:640px) {
      .questionnaire-page { width:min(100% - 24px,900px); padding:26px 0 48px; }
      .questionnaire-card { padding:18px 15px; border-radius:16px; }
      .quiz-top { align-items:center; }
      .quiz-title { font-size:18px; }
      .quiz-step { align-items:center; }
      .quiz-step-label { display:none; }
      .fields { grid-template-columns:1fr; gap:18px; }
      .summary-grid { grid-template-columns:1fr; }
      .step-actions { flex-wrap:wrap; }
      .autosave-status { order:3; width:100%; margin:2px 0 0; justify-content:center; }
      .qbtn.primary { margin-left:auto; }
      .summary-section p { flex-direction:column; gap:2px; }
      .summary-section strong { text-align:left; }
    }
  `],
})
export class QuestionnaireComponent implements AfterViewInit, OnDestroy {
  @ViewChild('stepper') private stepper!: MatStepper;
  readonly steps = QUESTIONNAIRE_STEPS;
  readonly form = new FormGroup(Object.fromEntries(this.steps.map(step => [step.id, this.makeStepGroup(step)])));
  activeIndex = 0;
  progress = 20;
  submitting = false;
  savedMessage = 'Les réponses sont sauvegardées automatiquement.';
  confirmation = '';
  private readonly attemptedSteps = new Set<number>();
  private readonly selectionCache = new Map<string, string[]>();
  private readonly service = inject(QuestionnaireService);
  private readonly router = inject(Router);
  private readonly subscriptions = new Subscription();

  constructor() {
    const draft = this.service.loadDraft();
    if (draft) {
      this.form.patchValue(draft.answers, { emitEvent: false });
      this.activeIndex = draft.lastStep;
      this.progress = Math.round(((this.activeIndex + 1) / this.steps.length) * 100);
    }
    for (const step of this.steps) for (const field of step.fields) {
      if (field.kind === 'multiple' || field.kind === 'ordered-multiple') this.selectionCache.set(this.selectionKey(step, field), this.selectedValues(step, field));
    }
    this.updateBudgetRequirement();
    this.subscriptions.add(this.form.valueChanges.subscribe(() => {
      this.updateBudgetRequirement();
      this.saveDraft();
    }));
    const typeEcole = this.form.get('contraintes.typeEcole');
    if (typeEcole) this.subscriptions.add(typeEcole.valueChanges.subscribe(() => this.updateBudgetRequirement()));
    const domainesPreferes = this.form.get('interets.domainesPreferes');
    const domainesEviter = this.form.get('interets.domainesEviter');
    if (domainesPreferes && domainesEviter) this.subscriptions.add(domainesPreferes.valueChanges.subscribe((value: string[] | null) => {
      const filtered = (domainesEviter.value ?? []).filter((domain: string) => !(value ?? []).includes(domain));
      domainesEviter.setValue(filtered);
      this.selectionCache.set('interets.domainesEviter', filtered);
    }));
  }

  ngAfterViewInit(): void { queueMicrotask(() => { if (this.stepper) this.stepper.selectedIndex = this.activeIndex; }); }
  ngOnDestroy(): void { this.subscriptions.unsubscribe(); }

  private makeStepGroup(step: QuestionnaireStep): FormGroup {
    const controls: Record<string, FormControl> = {};
    for (const field of step.fields) {
      const validators = [];
      if (field.required && field.kind !== 'conditional-select') validators.push(Validators.required);
      if (field.kind === 'number' || field.kind === 'scale') {
        if (field.min !== undefined) validators.push(Validators.min(field.min));
        if (field.max !== undefined) validators.push(Validators.max(field.max));
      }
      if (field.minSelections) validators.push(minArrayLength(field.minSelections));
      controls[field.id] = new FormControl(field.kind === 'multiple' || field.kind === 'ordered-multiple' ? [] : null, validators);
    }
    return new FormGroup(controls);
  }

  stepGroup(step: QuestionnaireStep): FormGroup { return this.form.get(step.id) as FormGroup; }
  private control(step: QuestionnaireStep, field: QuestionnaireField): FormControl { return this.stepGroup(step).get(field.id) as FormControl; }
  fieldVisible(field: QuestionnaireField): boolean {
    if (!field.showWhen) return true;
    const value = this.form.get(`contraintes.${field.showWhen.field}`)?.value;
    return field.showWhen.values.includes(String(value ?? ''));
  }

  onStepChange(event: StepperSelectionEvent): void {
    this.activeIndex = event.selectedIndex;
    this.progress = Math.round(((this.activeIndex + 1) / this.steps.length) * 100);
    this.saveDraft();
  }
  suivant(): void {
    const group = this.stepGroup(this.steps[this.activeIndex]);
    if (group.invalid) { this.attemptedSteps.add(this.activeIndex); group.markAllAsTouched(); this.focusFirstError(); return; }
    if (this.activeIndex < this.steps.length - 1 && this.stepper) this.stepper.next();
  }
  precedent(): void { if (this.stepper && this.activeIndex > 0) this.stepper.previous(); }
  private focusFirstError(): void {
    setTimeout(() => document.querySelector<HTMLElement>('.mat-step-content .mat-form-field-invalid input, .mat-step-content .mat-form-field-invalid button, .question-error input, .question-error button')?.focus(), 0);
  }

  showError(step: QuestionnaireStep, field: QuestionnaireField): boolean {
    const control = this.control(step, field);
    return this.fieldVisible(field) && control.invalid && (control.touched || control.dirty || this.attemptedSteps.has(this.steps.indexOf(step)));
  }
  errorMessage(step: QuestionnaireStep, field: QuestionnaireField): string {
    const control = this.control(step, field);
    if (control.hasError('required') || control.hasError('minSelections')) {
      if (field.minSelections && field.maxSelections) return `Choisis entre ${field.minSelections} et ${field.maxSelections} éléments.`;
      if (field.minSelections) return `Choisis au moins ${field.minSelections} élément.`;
      return 'Ce champ est obligatoire.';
    }
    if (control.hasError('min')) return `La valeur minimale est ${field.min}.`;
    if (control.hasError('max')) return `La valeur maximale est ${field.max}.`;
    return 'Vérifie cette réponse.';
  }
  selectedValues(step: QuestionnaireStep, field: QuestionnaireField): string[] { return this.control(step, field).value ?? []; }
  controlValue(step: QuestionnaireStep, field: QuestionnaireField): unknown { return this.control(step, field).value; }
  clearField(step: QuestionnaireStep, field: QuestionnaireField): void {
    const control = this.control(step, field);
    control.setValue(null);
    control.markAsTouched();
  }
  selectionChanged(event: MatSelectChange): void { setTimeout(() => event.source.close()); }
  isSelected(step: QuestionnaireStep, field: QuestionnaireField, value: string): boolean { return this.selectedValues(step, field).includes(value); }
  selectedLabels(step: QuestionnaireStep, field: QuestionnaireField): string {
    return this.selectedValues(step, field).map(value => this.optionLabel(field, value)).join(', ');
  }
  multiSelectionChanged(step: QuestionnaireStep, field: QuestionnaireField, event: MatSelectChange): void {
    const key = this.selectionKey(step, field);
    const previouslySelected = this.selectionCache.get(key) ?? [];
    const selected = Array.isArray(event.value) ? event.value as string[] : [];
    let next = selected;
    if (field.kind === 'ordered-multiple') {
      const added = selected.filter(value => !previouslySelected.includes(value));
      next = [...previouslySelected.filter(value => selected.includes(value)), ...added];
    }
    if (field.id === 'villes' && selected.includes('partout')) {
      next = previouslySelected.includes('partout') ? selected : ['partout'];
    }
    this.selectionCache.set(key, next);
    const control = this.control(step, field);
    if (next !== selected) control.setValue(next, { emitEvent: false });
    control.markAsTouched();
    setTimeout(() => event.source.close());
  }
  private selectionKey(step: QuestionnaireStep, field: QuestionnaireField): string { return `${step.id}.${field.id}`; }
  availableOptions(field: QuestionnaireField) {
    if (field.id === 'domainesEviter') {
      const selected = this.form.get('interets.domainesPreferes')?.value ?? [];
      return (field.options ?? []).filter(option => !selected.includes(option.value));
    }
    return field.options ?? [];
  }
  choiceDisabled(step: QuestionnaireStep, field: QuestionnaireField, value: string): boolean {
    const selected = this.selectedValues(step, field);
    if (selected.includes(value)) return false;
    if (field.maxSelections && selected.length >= field.maxSelections) return true;
    return field.id === 'villes' && value !== 'partout' && selected.includes('partout');
  }
  toggleChoice(step: QuestionnaireStep, field: QuestionnaireField, value: string, checked: boolean): void {
    const current = this.selectedValues(step, field);
    let next = checked ? [...current, value] : current.filter(item => item !== value);
    if (field.id === 'villes') {
      if (value === 'partout' && checked) next = ['partout'];
      else if (checked) next = next.filter(item => item !== 'partout');
    }
    this.control(step, field).setValue(next);
    if (field.kind === 'multiple' || field.kind === 'ordered-multiple') this.selectionCache.set(this.selectionKey(step, field), next);
    this.control(step, field).markAsTouched();
  }
  optionLabel(field: QuestionnaireField, value: string): string { return field.options?.find(option => option.value === value)?.label ?? value; }
  range(min: number, max: number): number[] { return Array.from({ length: max - min + 1 }, (_, i) => min + i); }
  scaleLow(field: QuestionnaireField): string { return field.id === 'theoriePratique' ? 'Théorie' : 'À améliorer'; }
  scaleHigh(field: QuestionnaireField): string { return field.id === 'theoriePratique' ? 'Pratique' : 'Très important / très bon'; }

  displayValue(step: QuestionnaireStep, field: QuestionnaireField): string {
    const value = this.control(step, field).value;
    if (Array.isArray(value)) return value.length ? value.map(item => this.optionLabel(field, item)).join(', ') : '—';
    if (value === null || value === undefined || value === '') return '—';
    return field.kind === 'scale' ? `${value} / 5` : field.kind === 'number' ? `${value} / 20` : this.optionLabel(field, String(value));
  }

  private updateBudgetRequirement(): void {
    const budget = this.form.get('contraintes.budget');
    if (!budget) return;
    if (this.fieldVisible(this.steps[2].fields.find(field => field.id === 'budget')!)) budget.setValidators(Validators.required);
    else { budget.clearValidators(); budget.setValue(null, { emitEvent: false }); budget.markAsPristine(); }
    budget.updateValueAndValidity({ emitEvent: false });
  }
  private saveDraft(): void {
    this.service.saveDraft({ answers: this.form.getRawValue(), lastStep: this.activeIndex });
  }
  submit(): void {
    const lastGroup = this.stepGroup(this.steps[this.steps.length - 1]);
    if (lastGroup.invalid || this.form.invalid) {
      for (const step of this.steps) this.stepGroup(step).markAllAsTouched();
      const firstInvalid = this.steps.findIndex(step => this.stepGroup(step).invalid);
      if (firstInvalid >= 0 && this.stepper) this.stepper.selectedIndex = firstInvalid;
      return;
    }
    this.submitting = true;
    const reponses = Object.assign({}, ...this.steps.map(step => this.stepGroup(step).getRawValue()));
    this.service.submit(reponses).subscribe({
      next: () => {
        this.submitting = false;
        this.confirmation = 'Merci ! Tes réponses ont été enregistrées. Tes recommandations sont prêtes.';
        this.savedMessage = 'Réponses envoyées';
        void this.router.navigate(['/recommandations']);
      },
      error: () => {
        this.submitting = false;
        this.confirmation = '';
        this.savedMessage = "L'envoi a échoué. Tes réponses restent sauvegardées dans ce navigateur.";
      },
    });
  }
}
