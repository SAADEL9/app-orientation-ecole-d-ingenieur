import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed, fakeAsync, tick } from '@angular/core/testing';
import {
  PONDERATION_DEFAUTS,
  PonderationDetail,
  RecommandationResponse,
} from './recommendation.models';
import {
  ponderation,
  ponderationDetail,
  recommandationResponse,
} from './recommendation-testing';
import { WeightPanelComponent } from './weight-panel.component';

describe('WeightPanelComponent', () => {
  let http: HttpTestingController;

  const urlApercu = '/api/recommendation/recommandations/apercu';
  const urlPonderation = '/api/recommendation/ponderation';
  const matches = (url: string) => (request: { url: string }) => request.url === url;

  function create(
    initial: PonderationDetail | null = ponderationDetail(),
    ouvrir = true,
  ): ComponentFixture<WeightPanelComponent> {
    TestBed.configureTestingModule({
      imports: [WeightPanelComponent],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    const fixture = TestBed.createComponent(WeightPanelComponent);
    fixture.componentRef.setInput('initial', initial);
    fixture.detectChanges();
    http = TestBed.inject(HttpTestingController);
    if (ouvrir) {
      (fixture.nativeElement as HTMLElement).querySelector<HTMLButtonElement>('.weight-toggle')!.click();
      fixture.detectChanges();
    }
    return fixture;
  }

  function text(fixture: ComponentFixture<WeightPanelComponent>): string {
    return (fixture.nativeElement as HTMLElement).textContent ?? '';
  }

  function input(value: number | string): Event {
    return { target: { value: String(value) } } as unknown as Event;
  }

  afterEach(() => http?.verify());

  it('masque les pondérations par défaut et les affiche avec le bouton', () => {
    const fixture = create(ponderationDetail(), false);
    const el = fixture.nativeElement as HTMLElement;

    expect(el.querySelector('.weight-grid')).toBeNull();
    const bouton = el.querySelector<HTMLButtonElement>('.weight-toggle')!;
    expect(bouton.getAttribute('aria-expanded')).toBe('false');

    bouton.click();
    fixture.detectChanges();
    expect(el.querySelectorAll('input[type="range"]').length).toBe(5);
    expect(bouton.getAttribute('aria-expanded')).toBe('true');

    bouton.click();
    fixture.detectChanges();
    expect(el.querySelector('.weight-grid')).toBeNull();
  });

  it('affiche les cinq curseurs 0–100 par pas de 5 avec valeurs et pourcentages normalisés', () => {
    const fixture = create(ponderationDetail({
      academique: 60,
      domaine: 40,
      contraintes: 20,
      objectifs: 10,
      alternance: 10,
    }));

    const ranges = (fixture.nativeElement as HTMLElement).querySelectorAll<HTMLInputElement>('input[type="range"]');
    expect(ranges.length).toBe(5);
    for (const range of Array.from(ranges)) {
      expect(range.min).toBe('0');
      expect(range.max).toBe('100');
      expect(range.step).toBe('5');
    }
    expect(ranges[0].value).toBe('60');

    const contenu = text(fixture);
    expect(contenu).toContain('Adéquation académique');
    expect(contenu).toContain('Affinité de domaine');
    expect(contenu).toContain('Contraintes');
    expect(contenu).toContain('Objectif professionnel');
    expect(contenu).toContain('Alternance');
    expect(contenu).toContain('Somme des poids : 140');
    // 60/140 = 42,857… % arrondi à une décimale.
    expect(contenu).toContain('42,9 %');
    expect(contenu).toContain('28,6 %');
  });

  it('débounce l’aperçu de 350 ms et annule la requête précédente avec switchMap', fakeAsync(() => {
    const fixture = create();
    const component = fixture.componentInstance;
    const preview = spyOn(component.preview, 'emit');

    component.changerPoids('academique', input(40));
    tick(349);
    http.expectNone(matches(urlApercu));
    tick(1);

    const first = http.expectOne(matches(urlApercu));
    expect(first.request.method).toBe('POST');
    expect(first.request.body).toEqual({ ...PONDERATION_DEFAUTS, academique: 40 });
    expect(first.request.params.get('page')).toBe('0');
    expect(first.request.params.get('size')).toBe('10');
    expect(component.previewing()).toBeTrue();

    component.changerPoids('domaine', input(50));
    tick(349);
    expect(first.cancelled).toBeFalse();
    tick(1);
    expect(first.cancelled).toBeTrue();

    const second = http.expectOne(matches(urlApercu));
    expect(second.request.body).toEqual({ ...PONDERATION_DEFAUTS, academique: 40, domaine: 50 });
    const reponse: RecommandationResponse = recommandationResponse();
    second.flush(reponse);

    expect(component.previewing()).toBeFalse();
    expect(preview).toHaveBeenCalledWith(reponse);
  }));

  it('bloque l’aperçu et l’enregistrement quand la somme des poids est nulle', fakeAsync(() => {
    const fixture = create();
    const component = fixture.componentInstance;

    for (const cle of ['academique', 'domaine', 'contraintes', 'objectifs', 'alternance'] as const) {
      component.changerPoids(cle, input(0));
    }
    tick(350);
    fixture.detectChanges();

    http.expectNone(matches(urlApercu));
    expect(component.somme()).toBe(0);
    expect(text(fixture)).toContain('La somme des poids doit être supérieure à 0');
    const enregistrer = (fixture.nativeElement as HTMLElement).querySelector<HTMLButtonElement>('.save-button');
    expect(enregistrer?.disabled).toBeTrue();

    component.enregistrer();
    http.expectNone(matches(urlPonderation));
  }));

  it('enregistre les pondérations via PUT, affiche une confirmation et émet saved', fakeAsync(() => {
    const fixture = create();
    const component = fixture.componentInstance;
    const saved = spyOn(component.saved, 'emit');

    component.changerPoids('academique', input(40));
    component.enregistrer();
    fixture.detectChanges();

    const request = http.expectOne(matches(urlPonderation));
    expect(request.request.method).toBe('PUT');
    expect(request.request.body).toEqual({ ...PONDERATION_DEFAUTS, academique: 40 });
    expect(component.saving()).toBeTrue();
    const bouton = (fixture.nativeElement as HTMLElement).querySelector<HTMLButtonElement>('.save-button');
    expect(bouton?.disabled).toBeTrue();
    expect(bouton?.textContent).toContain('Enregistrement');

    const detail = ponderationDetail({
      ...ponderation({ academique: 40 }),
      poidsEffectifs: ponderation({
        academique: 40,
        domaine: 21.6216,
        contraintes: 17.2973,
        objectifs: 12.973,
        alternance: 8.1081,
      }),
      personnalisee: true,
    });
    request.flush(detail);
    fixture.detectChanges();

    expect(component.saving()).toBeFalse();
    expect(component.message()).toBe('Pondérations enregistrées.');
    expect(text(fixture)).toContain('Pondérations enregistrées.');
    expect(saved).toHaveBeenCalledWith(detail);
    // L'aperçu en attente a été annulé par l'enregistrement.
    tick(350);
    http.expectNone(matches(urlApercu));
  }));

  it('réinitialise les curseurs aux poids par défaut et relance un aperçu', fakeAsync(() => {
    const fixture = create(ponderationDetail({
      academique: 60,
      domaine: 10,
      contraintes: 10,
      objectifs: 10,
      alternance: 10,
      personnalisee: true,
    }));
    const component = fixture.componentInstance;
    const preview = spyOn(component.preview, 'emit');

    component.changerPoids('academique', input(70));
    component.reinitialiser();
    fixture.detectChanges();

    expect(component.poids()).toEqual(PONDERATION_DEFAUTS);
    expect(text(fixture)).toContain('Poids réinitialisés aux valeurs par défaut.');
    tick(350);

    const request = http.expectOne(matches(urlApercu));
    expect(request.request.body).toEqual(PONDERATION_DEFAUTS);
    const reponse = recommandationResponse();
    request.flush(reponse);
    expect(preview).toHaveBeenCalledWith(reponse);
  }));

  it('affiche l’erreur d’aperçu sans perdre les curseurs', fakeAsync(() => {
    const fixture = create();
    const component = fixture.componentInstance;

    component.changerPoids('alternance', input(35));
    tick(350);
    http.expectOne(matches(urlApercu)).flush(
      {
        title: 'Catalogue indisponible',
        status: 503,
        detail: 'Le catalogue est momentanément indisponible',
        code: 'CATALOGUE_INDISPONIBLE',
      },
      { status: 503, statusText: 'Service Unavailable' },
    );
    fixture.detectChanges();

    expect(component.previewing()).toBeFalse();
    expect(component.poids().alternance).toBe(35);
    expect(text(fixture)).toContain('Le catalogue est momentanément indisponible');
  }));
});
