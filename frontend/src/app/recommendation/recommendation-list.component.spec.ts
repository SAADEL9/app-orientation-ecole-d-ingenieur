import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed, fakeAsync, tick } from '@angular/core/testing';
import { ActivatedRoute, Router, provideRouter } from '@angular/router';
import { createActivatedRouteStub, matchesUrl } from '../catalog/catalog-testing';
import { RecommendationListComponent } from './recommendation-list.component';
import {
  PONDERATION_DEFAUTS,
  critereScore,
  pointAttention,
  ponderationDetail,
  recommandationFiliere,
  recommandationResponse,
} from './recommendation-testing';

describe('RecommendationListComponent', () => {
  let http: HttpTestingController;
  let router: Router;

  function setup(query: Record<string, string> = {}): ComponentFixture<RecommendationListComponent> {
    const route = createActivatedRouteStub({ query });
    TestBed.configureTestingModule({
      imports: [RecommendationListComponent],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        { provide: ActivatedRoute, useValue: route },
      ],
    });
    const fixture = TestBed.createComponent(RecommendationListComponent);
    http = TestBed.inject(HttpTestingController);
    router = TestBed.inject(Router);
    fixture.detectChanges();
    return fixture;
  }

  function element(fixture: ComponentFixture<RecommendationListComponent>): HTMLElement {
    return fixture.nativeElement as HTMLElement;
  }

  function text(fixture: ComponentFixture<RecommendationListComponent>): string {
    return element(fixture).textContent ?? '';
  }

  const url = '/api/recommendation/recommandations';

  afterEach(() => http?.verify());

  it('affiche le chargement puis le classement avec score, école et explications', () => {
    const fixture = setup();

    expect(text(fixture)).toContain('Calcul de tes recommandations');
    const request = http.expectOne(matchesUrl(url));
    expect(request.request.method).toBe('GET');
    expect(request.request.params.get('page')).toBe('0');
    expect(request.request.params.get('size')).toBe('10');

    request.flush(recommandationResponse({
      total: 2,
      items: [
        recommandationFiliere({
          rang: 1,
          filiereId: 1,
          filiereNom: 'Génie informatique',
          score: 82,
          admissible: true,
          criteres: [
            critereScore(),
            critereScore({
              cle: 'domaine',
              libelle: 'Adéquation domaine',
              sousScore: 70,
              contribution: 18,
              explication: 'Deux domaines correspondent à tes intérêts.',
            }),
          ],
          pointsAttention: [pointAttention()],
        }),
        recommandationFiliere({
          rang: 2,
          filiereId: 2,
          filiereNom: 'Génie civil',
          score: 48,
          admissible: false,
          ecole: {
            id: 2,
            nom: 'École Oasis',
            statut: 'PUBLIC',
            ville: 'Rabat',
            typeConcours: null,
            fraisScolaire: 30000,
          },
          formation: {
            id: 22,
            nom: 'Cycle ingénieur civil',
            niveau: 'Cycle ingénieur',
            duree: 5,
            alternance: false,
          },
          pointsAttention: [
            pointAttention({
              code: 'MOYENNE_SOUS_SEUIL',
              gravite: 'BLOQUANT',
              message: 'Moyenne inférieure au seuil de 14,00/20.',
            }),
          ],
        }),
      ],
    }));
    fixture.detectChanges();

    const contenu = text(fixture);
    expect(contenu).toContain('2 filières classées selon ton profil');
    expect(contenu).toContain('Calculé le');
    expect(contenu).toContain('#1');
    expect(contenu).toContain('#2');
    expect(contenu.indexOf('#1')).toBeLessThan(contenu.indexOf('#2'));
    expect(contenu).toContain('82');
    expect(contenu).toContain('Génie informatique');
    expect(contenu).toContain('École fictive Atlas');
    expect(contenu).toContain('Casablanca');
    expect(contenu).toContain('Admissible');
    expect(contenu).toContain('Cycle ingénieur');
    expect(contenu).toContain('À renforcer');
    expect(contenu).toContain('École Oasis');
    expect(contenu).toContain('Rabat');
    expect(contenu).toContain('Cycle ingénieur civil');

    // Conditions d'accès de la filière (seuil, matières clés, concours, frais).
    expect(contenu).toContain('Conditions d’accès');
    expect(contenu).toContain('Seuil académique');
    expect(contenu).toContain('13,00 / 20');
    expect(contenu).toContain('Matières clés');
    expect(contenu).toContain('Mathématiques');
    expect(contenu).toContain('Type de concours');
    expect(contenu).toContain('Concours');
    expect(contenu).toContain('Frais annuels');
    expect(element(fixture).querySelector('[aria-label="Gravité : Information"]')).not.toBeNull();
    expect(element(fixture).querySelector('[aria-label="Gravité : Bloquant"]')).not.toBeNull();

    // Points d'attention visibles dès la carte, avec libellé français de gravité.
    expect(contenu).toContain('Admission sur concours.');
    expect(contenu).toContain('Information');
    expect(contenu).toContain('Moyenne inférieure au seuil de 14,00/20.');
    expect(contenu).toContain('Bloquant');

    // « Pourquoi ce score ? » : critères, contribution et explication.
    expect(contenu).toContain('Pourquoi ce score ?');
    expect(contenu).toContain('Adéquation académique');
    expect(contenu).toContain('Adéquation domaine');
    expect(contenu).toContain('Ta moyenne de 16,00 dépasse le seuil de 13,00.');
    expect(contenu).toContain('Deux domaines correspondent à tes intérêts.');
    expect(contenu).toContain('+25 pts');

    const lienFiliere = element(fixture).querySelector('a[href="/catalogue/filieres/1"]');
    expect(lienFiliere).not.toBeNull();
    expect(element(fixture).querySelector('[aria-live="polite"]')?.textContent)
      .toContain('2 filières classées selon ton profil');
  });

  it('restaure la page et la taille depuis les query params', () => {
    const fixture = setup({ page: '1', size: '20' });

    const request = http.expectOne(matchesUrl(url));
    expect(request.request.params.get('page')).toBe('1');
    expect(request.request.params.get('size')).toBe('20');
    request.flush(recommandationResponse({
      page: 1,
      size: 20,
      total: 45,
      items: [recommandationFiliere({ rang: 21, filiereId: 21 })],
    }));
    fixture.detectChanges();

    const select = element(fixture).querySelector<HTMLSelectElement>('.page-size select');
    expect(select?.value).toBe('20');
    expect(text(fixture)).toContain('Page 2 sur 3');

    const pager = element(fixture).querySelectorAll<HTMLButtonElement>('.pager button');
    expect(pager[0].disabled).toBeFalse();
    expect(pager[1].disabled).toBeFalse();
  });

  it('pagine via l’URL et ramène à la première page au changement de taille', () => {
    const fixture = setup({ page: '0', size: '10' });
    http.expectOne(matchesUrl(url)).flush(recommandationResponse({
      total: 25,
      items: [recommandationFiliere()],
    }));
    fixture.detectChanges();

    const pager = element(fixture).querySelectorAll<HTMLButtonElement>('.pager button');
    expect(pager[0].disabled).toBeTrue();
    expect(pager[1].disabled).toBeFalse();

    const navigate = spyOn(router, 'navigate').and.returnValue(Promise.resolve(true));
    pager[1].click();
    expect(navigate).toHaveBeenCalledWith([], jasmine.objectContaining({
      queryParams: jasmine.objectContaining({ page: 1, size: 10 }),
    }));

    navigate.calls.reset();
    const select = element(fixture).querySelector<HTMLSelectElement>('.page-size select')!;
    select.value = '20';
    select.dispatchEvent(new Event('change'));
    expect(navigate).toHaveBeenCalledWith([], jasmine.objectContaining({
      queryParams: jasmine.objectContaining({ page: 0, size: 20 }),
    }));
  });

  it('affiche un CTA vers le questionnaire quand il est absent (404)', () => {
    const fixture = setup();
    http.expectOne(matchesUrl(url)).flush(
      {
        type: 'about:blank',
        title: 'Questionnaire absent',
        status: 404,
        detail: "Aucun questionnaire n'a été enregistré pour ce compte",
        code: 'QUESTIONNAIRE_ABSENT',
      },
      { status: 404, statusText: 'Not Found' },
    );
    fixture.detectChanges();

    expect(text(fixture)).toContain('Complète d’abord ton questionnaire');
    expect(text(fixture)).not.toContain('Réessayer');
    expect(element(fixture).querySelector('a[href="/questionnaire"]')).not.toBeNull();
  });

  it('affiche l’erreur catalogue et permet de réessayer', () => {
    const fixture = setup();
    http.expectOne(matchesUrl(url)).flush(
      {
        title: 'Catalogue indisponible',
        status: 503,
        detail: 'Le catalogue est momentanément indisponible',
        code: 'CATALOGUE_INDISPONIBLE',
      },
      { status: 503, statusText: 'Service Unavailable' },
    );
    fixture.detectChanges();

    expect(text(fixture)).toContain('Impossible d’afficher tes recommandations');
    expect(text(fixture)).toContain('catalogue est momentanément indisponible');

    element(fixture).querySelector<HTMLButtonElement>('.error-state button')!.click();
    const retry = http.expectOne(matchesUrl(url));
    retry.flush(recommandationResponse({
      items: [recommandationFiliere({ filiereNom: 'Filière relancée' })],
    }));
    fixture.detectChanges();

    expect(text(fixture)).toContain('Filière relancée');
  });

  it('affiche l’état vide quand aucune filière n’est retournée', () => {
    const fixture = setup();
    http.expectOne(matchesUrl(url)).flush(recommandationResponse({ total: 0, items: [] }));
    fixture.detectChanges();

    expect(text(fixture)).toContain('Aucune filière à te recommander pour le moment');
    expect(element(fixture).querySelector('.rec-card')).toBeNull();
  });

  it('signale le repli sur la moyenne déclarée quand le profil est indisponible', () => {
    const fixture = setup();
    http.expectOne(matchesUrl(url)).flush(recommandationResponse({ profilUtilise: false }));
    fixture.detectChanges();

    expect(text(fixture)).toContain('moyenne déclarée');
  });

  it('affiche le panneau de pondérations et met à jour l’ordre sans rechargement de page', fakeAsync(() => {
    const fixture = setup({ page: '0', size: '10' });
    http.expectOne(matchesUrl(url)).flush(recommandationResponse({
      total: 2,
      items: [
        recommandationFiliere({ rang: 1, filiereId: 1, filiereNom: 'Filière IA', score: 82 }),
        recommandationFiliere({ rang: 2, filiereId: 2, filiereNom: 'Filière BTP', score: 48 }),
      ],
    }));
    fixture.detectChanges();

    expect(text(fixture)).toContain('Pondérations');
    expect(element(fixture).querySelectorAll('app-weight-panel input[type="range"]').length).toBe(0);
    element(fixture).querySelector<HTMLButtonElement>('app-weight-panel .weight-toggle')!.click();
    fixture.detectChanges();
    expect(element(fixture).querySelectorAll('app-weight-panel input[type="range"]').length).toBe(5);
    const navigate = spyOn(router, 'navigate');

    const slider = element(fixture).querySelectorAll<HTMLInputElement>('app-weight-panel input[type="range"]')[0];
    slider.value = '60';
    slider.dispatchEvent(new Event('input'));
    tick(349);
    http.expectNone(matchesUrl('/api/recommendation/recommandations/apercu'));
    tick(1);

    const apercu = http.expectOne(matchesUrl('/api/recommendation/recommandations/apercu'));
    expect(apercu.request.method).toBe('POST');
    expect(apercu.request.params.get('page')).toBe('0');
    expect(apercu.request.params.get('size')).toBe('10');
    expect(apercu.request.body).toEqual({ ...PONDERATION_DEFAUTS, academique: 60 });
    apercu.flush(recommandationResponse({
      total: 2,
      ponderation: ponderationDetail({ ...PONDERATION_DEFAUTS, academique: 60, personnalisee: true }),
      items: [
        recommandationFiliere({ rang: 1, filiereId: 2, filiereNom: 'Filière BTP', score: 61 }),
        recommandationFiliere({ rang: 2, filiereId: 1, filiereNom: 'Filière IA', score: 55 }),
      ],
    }));
    fixture.detectChanges();

    const contenu = text(fixture);
    expect(contenu.indexOf('Filière BTP')).toBeLessThan(contenu.indexOf('Filière IA'));
    expect(navigate).not.toHaveBeenCalled();
    http.expectNone(matchesUrl(url));
  }));

  it('recharge le classement après enregistrement des pondérations sans masquer le panneau', () => {
    const fixture = setup();
    http.expectOne(matchesUrl(url)).flush(recommandationResponse());
    fixture.detectChanges();

    element(fixture).querySelector<HTMLButtonElement>('app-weight-panel .weight-toggle')!.click();
    fixture.detectChanges();
    element(fixture).querySelector<HTMLButtonElement>('app-weight-panel .save-button')!.click();
    const put = http.expectOne('/api/recommendation/ponderation');
    expect(put.request.method).toBe('PUT');
    const detail = ponderationDetail({ ...PONDERATION_DEFAUTS, personnalisee: true });
    put.flush(detail);
    fixture.detectChanges();

    const reload = http.expectOne(matchesUrl(url));
    expect(reload.request.method).toBe('GET');
    expect(reload.request.params.get('page')).toBe('0');
    expect(reload.request.params.get('size')).toBe('10');
    reload.flush(recommandationResponse({ ponderation: detail }));
    fixture.detectChanges();

    expect(text(fixture)).not.toContain('Calcul de tes recommandations');
    expect(text(fixture)).toContain('Pondérations enregistrées.');
    expect(element(fixture).querySelector('app-weight-panel')).not.toBeNull();
  });

  it('affiche des valeurs de repli quand les conditions d’accès sont absentes', () => {
    const fixture = setup();
    http.expectOne(matchesUrl(url)).flush(recommandationResponse({
      items: [recommandationFiliere({
        conditionsAcces: {
          moyenneMin: null,
          matieresCle: [],
          typeConcours: null,
          fraisScolaire: null,
          statut: null,
          ville: null,
          niveau: null,
          duree: null,
        },
      })],
    }));
    fixture.detectChanges();

    const contenu = text(fixture);
    expect(contenu).toContain('Conditions d’accès');
    expect(contenu).toContain('Non précisé');
    expect(contenu).toContain('Non précisées');
    expect(contenu).toContain('Non renseignés');
  });
});
