import { TestBed } from '@angular/core/testing';
import { fakeAsync, tick } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { QuestionnaireComponent } from './questionnaire.component';
import { QuestionnaireService } from './questionnaire.service';

describe('QuestionnaireComponent', () => {
  beforeEach(async () => {
    localStorage.clear();
    await TestBed.configureTestingModule({
      imports: [QuestionnaireComponent, NoopAnimationsModule],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();
  });

  it('valide les champs obligatoires et les bornes de la moyenne', () => {
    const fixture = TestBed.createComponent(QuestionnaireComponent);
    const component = fixture.componentInstance;
    fixture.detectChanges();
    const profil = component.stepGroup(component.steps[0]);
    expect(profil.invalid).toBeTrue();
    component.suivant();
    expect(component.activeIndex).toBe(0);
    expect(component.showError(component.steps[0], component.steps[0].fields[0])).toBeTrue();

    profil.patchValue({ niveau: 'Bachelier', typeBac: 'SM A', moyenne: 20.5, matieresFortes: ['Maths'], niveauMaths: 4, niveauSciences: 3 });
    expect(profil.get('moyenne')?.invalid).toBeTrue();
    profil.get('moyenne')?.setValue(17.25);
    expect(profil.valid).toBeTrue();
  });

  it('rend obligatoire la question du budget seulement si une école privée est choisie', () => {
    const fixture = TestBed.createComponent(QuestionnaireComponent);
    const component = fixture.componentInstance;
    const contraintes = component.stepGroup(component.steps[2]);
    const budget = contraintes.get('budget');

    contraintes.get('typeEcole')?.setValue('Public');
    expect(budget?.valid).toBeTrue();
    expect(budget?.value).toBeNull();

    contraintes.get('typeEcole')?.setValue('Privé');
    expect(budget?.invalid).toBeTrue();
    budget?.setValue('Moins de 30 000 DH');
    expect(budget?.valid).toBeTrue();

    contraintes.get('typeEcole')?.setValue('Les deux');
    expect(budget?.valid).toBeTrue();
  });

  it('sauvegarde et restaure les réponses ainsi que la dernière étape', () => {
    const first = TestBed.createComponent(QuestionnaireComponent).componentInstance;
    first.stepGroup(first.steps[0]).patchValue({ niveau: '2ème année bac', typeBac: 'PC', moyenne: 15.5 });
    first.onStepChange({ selectedIndex: 2, previouslySelectedIndex: 0 } as never);

    const restored = TestBed.createComponent(QuestionnaireComponent).componentInstance;
    expect(restored.activeIndex).toBe(2);
    expect(restored.stepGroup(restored.steps[0]).get('typeBac')?.value).toBe('PC');
    expect(TestBed.inject(QuestionnaireService).loadDraft()?.lastStep).toBe(2);
  });

  it('referme les listes multi-choix après une sélection et permet de retirer un choix', fakeAsync(() => {
    const component = TestBed.createComponent(QuestionnaireComponent).componentInstance;
    const step = component.steps[2];
    const field = step.fields.find(item => item.id === 'villes')!;
    const control = component.stepGroup(step).get(field.id)!;
    const close = jasmine.createSpy('close');
    control.setValue(['Rabat']);

    component.multiSelectionChanged(step, field, { value: ['Rabat'], source: { close } } as never);
    tick();
    expect(close).toHaveBeenCalled();
    expect(component.selectedValues(step, field)).toEqual(['Rabat']);

    component.toggleChoice(step, field, 'Rabat', false);
    expect(component.selectedValues(step, field)).toEqual([]);
  }));

  it('referme et permet de vider une liste à choix unique', fakeAsync(() => {
    const component = TestBed.createComponent(QuestionnaireComponent).componentInstance;
    const step = component.steps[0];
    const field = step.fields.find(item => item.id === 'niveau')!;
    const control = component.stepGroup(step).get(field.id)!;
    const close = jasmine.createSpy('close');
    control.setValue('Bachelier');

    component.selectionChanged({ value: 'Bachelier', source: { close } } as never);
    tick();
    expect(close).toHaveBeenCalled();
    component.clearField(step, field);
    expect(control.value).toBeNull();
    expect(control.invalid).toBeTrue();
  }));

  it('enregistre le questionnaire côté serveur et efface le brouillon', () => {
    const component = TestBed.createComponent(QuestionnaireComponent).componentInstance;
    const http = TestBed.inject(HttpTestingController);
    const [profil, interets, contraintes, objectifs, apprentissage] = component.steps.map(step => component.stepGroup(step));

    profil.patchValue({ niveau: 'Bachelier', typeBac: 'SM A', moyenne: 15, matieresFortes: ['Maths'], niveauMaths: 4, niveauSciences: 3 });
    interets.patchValue({ domainesPreferes: ['IA'], activites: ['Programmer'] });
    contraintes.patchValue({ typeEcole: 'Public', villes: ['Rabat'] });
    objectifs.patchValue({ metierVise: 'Développeur', apresDiplome: 'Emploi', international: 4 });
    apprentissage.patchValue({ theoriePratique: 3, importanceStages: 4, alternance: 'Oui' });
    expect(component.form.valid).toBeTrue();
    expect(localStorage.getItem('masari.questionnaire.draft.v1')).not.toBeNull();

    component.submit();

    const request = http.expectOne('/api/recommendation/questionnaire');
    expect(request.request.method).toBe('POST');
    expect(request.request.body.answers.profil.niveau).toBe('Bachelier');
    request.flush({ id: '11111111-1111-1111-1111-111111111111', userId: null, submittedAt: '2026-12-14T10:00:00Z' }, { status: 201, statusText: 'Created' });

    expect(component.submitting).toBeFalse();
    expect(component.confirmation).toContain('enregistrées');
    expect(localStorage.getItem('masari.questionnaire.draft.v1')).toBeNull();
    http.verify();
  });
});
