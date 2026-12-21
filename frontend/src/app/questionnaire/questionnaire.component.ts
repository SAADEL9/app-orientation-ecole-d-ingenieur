import { AfterViewInit, Component, OnDestroy, ViewChild, inject } from '@angular/core';
import { AbstractControl, FormControl, FormGroup, ReactiveFormsModule, ValidationErrors, ValidatorFn, Validators } from '@angular/forms';
import { StepperSelectionEvent } from '@angular/cdk/stepper';
import { Router } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatProgressBarModule } from '@angular/material/progress-bar';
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
  imports: [ReactiveFormsModule, MatStepperModule, MatButtonModule, MatFormFieldModule, MatInputModule, MatProgressBarModule, MatRadioModule, MatSelectModule],
  template: `
    <main class="questionnaire-page">
      <div class="page-heading">
        <p class="eyebrow">Orientation · Écoles d’ingénieurs</p>
        <h1>Questionnaire d’orientation</h1>
        <p>Réponds à quelques questions pour préparer tes recommandations d’écoles et de filières.</p>
      </div>

      <section class="questionnaire-card" aria-label="Questionnaire d’orientation">
        <div class="progress-heading"><span>Étape {{ activeIndex + 1 }} sur {{ steps.length }}</span><span>{{ progress }} %</span></div>
        <mat-progress-bar mode="determinate" [value]="progress" aria-label="Progression du questionnaire" />

        <mat-stepper #stepper linear labelPosition="bottom" (selectionChange)="onStepChange($event)">
          @for (step of steps; track step.id; let i = $index) {
            <mat-step [stepControl]="stepGroup(step)" [label]="step.title">
              <form [formGroup]="stepGroup(step)" (ngSubmit)="i === steps.length - 1 ? submit() : suivant()" class="step-content">
                <div class="step-title"><span class="step-count">0{{ i + 1 }}</span><div><h2>{{ step.title }}</h2><p>{{ step.description }}</p></div></div>

                @for (field of step.fields; track field.id) {
                  @if (fieldVisible(field)) {
                    <div class="question" [class.question-error]="showError(step, field)">
                      <label class="question-label" [attr.id]="field.id + '-label'">{{ field.label }} <span class="required-mark" [attr.aria-hidden]="!field.required">{{ field.required ? '*' : '' }}</span></label>
                      @if (field.hint) { <p class="hint">{{ field.hint }}</p> }

                      @switch (field.kind) {
                        @case ('select') {
                          <mat-form-field appearance="outline" class="full-width">
                            <mat-label>{{ field.label }}</mat-label>
                            <mat-select [formControlName]="field.id" [attr.aria-labelledby]="field.id + '-label'" (selectionChange)="selectionChanged($event)">
                              @for (option of field.options; track option.value) { <mat-option [value]="option.value">{{ option.label }}</mat-option> }
                            </mat-select>
                            @if (controlValue(step, field)) { <button mat-icon-button matSuffix type="button" class="clear-select" (mousedown)="$event.preventDefault()" (click)="clearField(step, field)" [attr.aria-label]="'Retirer la réponse : ' + field.label">×</button> }
                            @if (showError(step, field)) { <mat-error>{{ errorMessage(step, field) }}</mat-error> }
                          </mat-form-field>
                        }
                        @case ('conditional-select') {
                          <mat-form-field appearance="outline" class="full-width">
                            <mat-label>{{ field.label }}</mat-label>
                            <mat-select [formControlName]="field.id" [attr.aria-labelledby]="field.id + '-label'" (selectionChange)="selectionChanged($event)">
                              @for (option of field.options; track option.value) { <mat-option [value]="option.value">{{ option.label }}</mat-option> }
                            </mat-select>
                            @if (controlValue(step, field)) { <button mat-icon-button matSuffix type="button" class="clear-select" (mousedown)="$event.preventDefault()" (click)="clearField(step, field)" [attr.aria-label]="'Retirer la réponse : ' + field.label">×</button> }
                            @if (showError(step, field)) { <mat-error>{{ errorMessage(step, field) }}</mat-error> }
                          </mat-form-field>
                        }
                        @case ('number') {
                          <mat-form-field appearance="outline" class="field-number">
                            <mat-label>{{ field.label }}</mat-label>
                            <input matInput type="number" [min]="field.min ?? null" [max]="field.max ?? null" [step]="field.step ?? null" [formControlName]="field.id" [attr.aria-labelledby]="field.id + '-label'" />
                            <span matTextSuffix>/ 20</span>
                            @if (showError(step, field)) { <mat-error>{{ errorMessage(step, field) }}</mat-error> }
                          </mat-form-field>
                        }
                        @case ('multiple') {
                          <mat-form-field appearance="outline" class="full-width">
                            <mat-label>{{ field.label }}</mat-label>
                            <mat-select multiple [formControlName]="field.id" [attr.aria-labelledby]="field.id + '-label'" (selectionChange)="multiSelectionChanged(step, field, $event)">
                              <mat-select-trigger>{{ selectedLabels(step, field) }}</mat-select-trigger>
                              @for (option of availableOptions(field); track option.value) { <mat-option [value]="option.value" [disabled]="choiceDisabled(step, field, option.value)">{{ option.label }}</mat-option> }
                            </mat-select>
                            @if (showError(step, field)) { <mat-error>{{ errorMessage(step, field) }}</mat-error> }
                          </mat-form-field>
                          @if (selectedValues(step, field).length) {
                            <div class="selection-chips" aria-label="Sélections — appuie sur retirer pour supprimer un choix">
                              @for (value of selectedValues(step, field); track value) {
                                <button mat-stroked-button type="button" class="selection-chip" (click)="toggleChoice(step, field, value, false)" [attr.aria-label]="'Retirer ' + optionLabel(field, value)">{{ optionLabel(field, value) }} <span aria-hidden="true">×</span></button>
                              }
                            </div>
                          }
                        }
                        @case ('ordered-multiple') {
                          <mat-form-field appearance="outline" class="full-width">
                            <mat-label>{{ field.label }}</mat-label>
                            <mat-select multiple [formControlName]="field.id" [attr.aria-labelledby]="field.id + '-label'" (selectionChange)="multiSelectionChanged(step, field, $event)">
                              <mat-select-trigger>{{ selectedLabels(step, field) }}</mat-select-trigger>
                              @for (option of availableOptions(field); track option.value) { <mat-option [value]="option.value" [disabled]="choiceDisabled(step, field, option.value)">{{ option.label }}</mat-option> }
                            </mat-select>
                            @if (showError(step, field)) { <mat-error>{{ errorMessage(step, field) }}</mat-error> }
                          </mat-form-field>
                          @if (selectedValues(step, field).length) {
                            <ol class="ordered-list" aria-label="Ordre de préférence">
                              @for (value of selectedValues(step, field); track value; let index = $index) {
                                <li><span class="rank">{{ index + 1 }}</span>{{ optionLabel(field, value) }}<button mat-button type="button" (click)="toggleChoice(step, field, value, false)" [attr.aria-label]="'Retirer ' + optionLabel(field, value)">Retirer</button></li>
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

                @if (i === steps.length - 1) {
                  <section class="summary" aria-labelledby="summary-title">
                    <h3 id="summary-title">Récapitulatif de tes réponses</h3>
                    @for (summaryStep of steps; track summaryStep.id) {
                      <div class="summary-section"><h4>{{ summaryStep.title }}</h4>
                        @for (field of summaryStep.fields; track field.id) {
                          @if (fieldVisible(field)) { <p><span>{{ field.label }}</span><strong>{{ displayValue(summaryStep, field) }}</strong></p> }
                        }
                      </div>
                    }
                  </section>
                }

                <div class="step-actions">
                  <button mat-stroked-button type="button" (click)="precedent()" [disabled]="i === 0">Précédent</button>
                  <span class="autosave-status" role="status">{{ savedMessage }}</span>
                  @if (i < steps.length - 1) {
                    <button mat-flat-button color="primary" type="button" (click)="suivant()">Suivant <span aria-hidden="true">→</span></button>
                  } @else {
                    <button mat-flat-button color="primary" type="submit" [disabled]="submitting">Voir mes recommandations</button>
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
    :host { display:block; color:#0e1f4d; }
    .questionnaire-page { width:min(1040px,100% - 36px); margin:0 auto; padding:48px 0 72px; }
    .page-heading { max-width:700px; margin:0 auto 28px; text-align:center; }
    .eyebrow { margin:0 0 8px; color:#1b7f9e; font-size:12px; font-weight:800; letter-spacing:.12em; text-transform:uppercase; }
    h1 { margin:0; font-size:clamp(30px,5vw,44px); letter-spacing:-.04em; }
    .page-heading>p:last-child { margin:12px 0 0; color:#55627f; line-height:1.6; }
    .questionnaire-card { padding:clamp(18px,4vw,38px); border:1px solid #e3e9f6; border-radius:20px; background:#fff; box-shadow:0 16px 48px rgba(14,31,77,.08); }
    .progress-heading { display:flex; justify-content:space-between; margin-bottom:10px; color:#55627f; font-size:13px; font-weight:700; }
    mat-progress-bar { margin-bottom:22px; border-radius:9px; }
    .step-content { padding-top:18px; }
    .step-title { display:flex; align-items:center; gap:14px; margin-bottom:30px; }
    .step-count { display:grid; width:48px; height:48px; flex:0 0 auto; place-items:center; border-radius:15px; background:#d9f3ec; color:#136a86; font-size:18px; font-weight:800; }
    .step-title h2 { margin:0; font-size:25px; letter-spacing:-.025em; }
    .step-title p { margin:5px 0 0; color:#55627f; font-size:14px; }
    .question { margin:0 0 24px; }
    .question-label { display:block; margin-bottom:8px; font-size:15px; font-weight:700; }
    .required-mark { color:#b42318; }
    .hint { margin:-2px 0 11px; color:#64708b; font-size:13px; line-height:1.5; }
    .full-width { width:100%; max-width:560px; }
    .field-number { width:100%; max-width:250px; }
    .selection-chips { display:flex; flex-wrap:wrap; gap:8px; margin:-4px 0 16px; }
    .selection-chip { border-color:#b8c6dd; border-radius:18px; color:#0e1f4d; }
    .selection-chip span { margin-left:5px; color:#136a86; font-size:18px; line-height:1; }
    .clear-select { color:#55627f; font-size:20px; }
    .ordered-list { display:flex; flex-direction:column; gap:4px; max-width:440px; padding:0; margin:15px 0 0; list-style:none; }
    .ordered-list li { display:flex; align-items:center; gap:10px; min-height:44px; padding:4px 8px; border:1px solid #e3e9f6; border-radius:10px; }
    .ordered-list li button { margin-left:auto; }
    .rank { display:grid; width:25px; height:25px; place-items:center; border-radius:50%; background:#d9f3ec; color:#136a86; font-size:12px; font-weight:800; }
    .scale-copy { display:flex; justify-content:space-between; max-width:400px; margin:12px 0 4px; color:#64708b; font-size:12px; }
    .scale-options { display:flex; flex-wrap:wrap; gap:clamp(12px,5vw,38px); }
    .field-error { margin:8px 0 0; color:#b42318; font-size:12px; }
    .step-actions { display:flex; align-items:center; justify-content:space-between; gap:10px; padding-top:22px; margin-top:28px; border-top:1px solid #e3e9f6; }
    .autosave-status { margin-left:auto; margin-right:4px; color:#64708b; font-size:12px; }
    .summary { padding:20px; margin-top:30px; border:1px solid #d7e4f1; border-radius:14px; background:#f7f9fd; }
    .summary h3 { margin:0 0 16px; font-size:18px; }
    .summary-section { padding:14px 0; border-top:1px solid #e3e9f6; }
    .summary-section h4 { margin:0 0 9px; color:#136a86; font-size:14px; }
    .summary-section p { display:flex; justify-content:space-between; gap:16px; margin:7px 0; color:#55627f; font-size:13px; }
    .summary-section strong { color:#0e1f4d; text-align:right; }
    .confirmation { margin-top:18px; padding:14px 16px; border-radius:10px; background:#d9f3ec; color:#105744; font-weight:700; }
    @media(max-width:600px) { .questionnaire-page { width:min(100% - 24px,1040px); padding:30px 0 48px; } .questionnaire-card { padding:15px; border-radius:15px; } .step-title { align-items:flex-start; } .step-title h2 { font-size:21px; } .choice-grid { grid-template-columns:1fr; } .step-actions { flex-wrap:wrap; } .autosave-status { order:3; width:100%; margin:4px 0 0; text-align:center; } .step-actions button:last-child { margin-left:auto; } .summary-section p { flex-direction:column; gap:3px; } .summary-section strong { text-align:left; } }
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
