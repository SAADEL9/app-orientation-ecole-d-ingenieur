import { TestBed } from '@angular/core/testing';
import { fakeAsync, tick } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { Router, provideRouter } from '@angular/router';
import { QuestionnaireComponent } from './questionnaire.component';
import { QuestionnaireService } from './questionnaire.service';

describe('QuestionnaireComponent', () => {
  beforeEach(async () => {
    localStorage.clear();
    await TestBed.configureTestingModule({
      imports: [QuestionnaireComponent, NoopAnimationsModule],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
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

    profil.patchValue({ niveau: 'bachelier', typeBac: 'sm_a', moyenne: 20.5, matieresFortes: ['maths'], niveauMaths: 4, niveauSciences: 3 });
    expect(profil.get('moyenne')?.invalid).toBeTrue();
    profil.get('moyenne')?.setValue(17.25);
    expect(profil.valid).toBeTrue();
  });

  it('rend obligatoire la question du budget seulement si une école privée est choisie', () => {
    const fixture = TestBed.createComponent(QuestionnaireComponent);
    const component = fixture.componentInstance;
    const contraintes = component.stepGroup(component.steps[2]);
    const budget = contraintes.get('budget');

    contraintes.get('typeEcole')?.setValue('public');
    expect(budget?.valid).toBeTrue();
    expect(budget?.value).toBeNull();

    contraintes.get('typeEcole')?.setValue('prive');
    expect(budget?.invalid).toBeTrue();
    budget?.setValue('moins_30k');
    expect(budget?.valid).toBeTrue();

    contraintes.get('typeEcole')?.setValue('les_deux');
    expect(budget?.valid).toBeTrue();
  });

  it('sauvegarde et restaure les réponses ainsi que la dernière étape (brouillon v2)', () => {
    const first = TestBed.createComponent(QuestionnaireComponent).componentInstance;
    first.stepGroup(first.steps[0]).patchValue({ niveau: '2bac', typeBac: 'pc', moyenne: 15.5 });
    first.onStepChange({ selectedIndex: 2, previouslySelectedIndex: 0 } as never);

    expect(localStorage.getItem('masari.questionnaire.draft.v2')).not.toBeNull();
    expect(localStorage.getItem('masari.questionnaire.draft.v1')).toBeNull();
    const restored = TestBed.createComponent(QuestionnaireComponent).componentInstance;
    expect(restored.activeIndex).toBe(2);
    expect(restored.stepGroup(restored.steps[0]).get('typeBac')?.value).toBe('pc');
    expect(TestBed.inject(QuestionnaireService).loadDraft()?.lastStep).toBe(2);
  });

  it('ignore un brouillon v1 et affiche les libellés français des codes canoniques', () => {
    localStorage.setItem('masari.questionnaire.draft.v1', JSON.stringify({
      answers: { profil: { niveau: 'bachelier', typeBac: 'svt', moyenne: 15 } },
      lastStep: 3,
    }));

    const component = TestBed.createComponent(QuestionnaireComponent).componentInstance;
    expect(component.activeIndex).toBe(0);
    expect(component.stepGroup(component.steps[0]).get('niveau')?.value).toBeNull();

    const interets = component.steps[1];
    const domaines = interets.fields.find(field => field.id === 'domainesPreferes')!;
    const contraintes = component.steps[2];
    const typeEcole = contraintes.fields.find(field => field.id === 'typeEcole')!;
    const villes = contraintes.fields.find(field => field.id === 'villes')!;
    expect(component.optionLabel(domaines, 'dev')).toBe('Développement');
    expect(component.optionLabel(typeEcole, 'les_deux')).toBe('Les deux');
    expect(component.optionLabel(villes, 'partout')).toBe('Partout au Maroc');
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

  it('applique l’exclusivité de « Partout au Maroc » avec le code canonique partout', fakeAsync(() => {
    const component = TestBed.createComponent(QuestionnaireComponent).componentInstance;
    const step = component.steps[2];
    const field = step.fields.find(item => item.id === 'villes')!;
    const control = component.stepGroup(step).get(field.id)!;
    const close = jasmine.createSpy('close');
    control.setValue(['Casablanca', 'Rabat']);

    component.multiSelectionChanged(step, field, { value: ['Casablanca', 'Rabat', 'partout'], source: { close } } as never);
    tick();
    expect(component.selectedValues(step, field)).toEqual(['partout']);
    expect(component.choiceDisabled(step, field, 'Rabat')).toBeTrue();
    expect(component.choiceDisabled(step, field, 'partout')).toBeFalse();

    component.toggleChoice(step, field, 'partout', false);
    expect(component.selectedValues(step, field)).toEqual([]);
    component.toggleChoice(step, field, 'Casablanca', true);
    expect(component.selectedValues(step, field)).toEqual(['Casablanca']);
  }));

  it('referme et permet de vider une liste à choix unique', fakeAsync(() => {
    const component = TestBed.createComponent(QuestionnaireComponent).componentInstance;
    const step = component.steps[0];
    const field = step.fields.find(item => item.id === 'niveau')!;
    const control = component.stepGroup(step).get(field.id)!;
    const close = jasmine.createSpy('close');
    control.setValue('bachelier');

    component.selectionChanged({ value: 'bachelier', source: { close } } as never);
    tick();
    expect(close).toHaveBeenCalled();
    component.clearField(step, field);
    expect(control.value).toBeNull();
    expect(control.invalid).toBeTrue();
  }));

  it('envoie les codes canoniques, efface le brouillon et redirige vers les recommandations', () => {
    const component = TestBed.createComponent(QuestionnaireComponent).componentInstance;
    const http = TestBed.inject(HttpTestingController);
    const navigate = spyOn(TestBed.inject(Router), 'navigate').and.returnValue(Promise.resolve(true));
    localStorage.setItem('masari.questionnaire.draft.v1', JSON.stringify({ answers: { profil: { niveau: 'Bachelier' } }, lastStep: 4 }));
    const [profil, interets, contraintes, objectifs, apprentissage] = component.steps.map(step => component.stepGroup(step));

    profil.patchValue({ niveau: 'bachelier', typeBac: 'sm_a', moyenne: 15, matieresFortes: ['maths'], niveauMaths: 4, niveauSciences: 3 });
    interets.patchValue({ domainesPreferes: ['ia'], activites: ['programmer'] });
    contraintes.patchValue({ typeEcole: 'public', villes: ['Rabat'] });
    objectifs.patchValue({ metierVise: 'developpeur', apresDiplome: 'emploi', international: 4 });
    apprentissage.patchValue({ theoriePratique: 3, importanceStages: 4, alternance: 'oui' });
    expect(component.form.valid).toBeTrue();
    expect(localStorage.getItem('masari.questionnaire.draft.v2')).not.toBeNull();

    component.submit();

    const request = http.expectOne('/api/recommendation/questionnaire');
    expect(request.request.method).toBe('POST');
    const answers = request.request.body.answers;
    expect(answers.niveau).toBe('bachelier');
    expect(answers.typeBac).toBe('sm_a');
    expect(answers.moyenne).toBe(15);
    expect(answers.matieresFortes).toEqual(['maths']);
    expect(answers.niveauMaths).toBe(4);
    expect(answers.niveauSciences).toBe(3);
    expect(answers.domainesPreferes).toEqual(['ia']);
    expect(answers.activites).toEqual(['programmer']);
    expect(answers.domainesEviter).toEqual([]);
    expect(answers.typeEcole).toBe('public');
    expect(answers.budget).toBeNull();
    expect(answers.villes).toEqual(['Rabat']);
    expect(answers.metierVise).toBe('developpeur');
    expect(answers.apresDiplome).toBe('emploi');
    expect(answers.international).toBe(4);
    expect(answers.theoriePratique).toBe(3);
    expect(answers.importanceStages).toBe(4);
    expect(answers.alternance).toBe('oui');
    expect(answers.profil).toBeUndefined();
    expect(answers.contraintes).toBeUndefined();
    request.flush({ id: '11111111-1111-1111-1111-111111111111', userId: null, submittedAt: '2026-12-14T10:00:00Z' }, { status: 201, statusText: 'Created' });

    expect(component.submitting).toBeFalse();
    expect(component.confirmation).toContain('enregistrées');
    expect(component.confirmation).not.toContain('bientôt');
    expect(navigate).toHaveBeenCalledWith(['/recommandations']);
    expect(localStorage.getItem('masari.questionnaire.draft.v2')).toBeNull();
    expect(localStorage.getItem('masari.questionnaire.draft.v1')).not.toBeNull();
    http.verify();
  });

  it('conserve le brouillon v2 et affiche un message d’échec quand l’envoi échoue', () => {
    const component = TestBed.createComponent(QuestionnaireComponent).componentInstance;
    const http = TestBed.inject(HttpTestingController);
    const navigate = spyOn(TestBed.inject(Router), 'navigate').and.returnValue(Promise.resolve(true));
    const [profil, interets, contraintes, objectifs, apprentissage] = component.steps.map(step => component.stepGroup(step));
    profil.patchValue({ niveau: 'bachelier', typeBac: 'sm_a', moyenne: 15, matieresFortes: ['maths'], niveauMaths: 4, niveauSciences: 3 });
    interets.patchValue({ domainesPreferes: ['ia'], activites: ['programmer'] });
    contraintes.patchValue({ typeEcole: 'public', villes: ['Rabat'] });
    objectifs.patchValue({ metierVise: 'developpeur', apresDiplome: 'emploi', international: 4 });
    apprentissage.patchValue({ theoriePratique: 3, importanceStages: 4, alternance: 'oui' });

    component.submit();
    http.expectOne('/api/recommendation/questionnaire').flush(
      { title: 'Questionnaire invalide', status: 400, code: 'QUESTIONNAIRE_INVALIDE' },
      { status: 400, statusText: 'Bad Request' },
    );

    expect(component.submitting).toBeFalse();
    expect(component.savedMessage).toContain('échoué');
    expect(component.savedMessage).toContain('sauvegardées');
    expect(component.confirmation).toBe('');
    expect(navigate).not.toHaveBeenCalled();
    expect(localStorage.getItem('masari.questionnaire.draft.v2')).not.toBeNull();
  });
});
