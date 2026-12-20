import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { RecommendationService } from './recommendation.service';
import { RecommendationApiError } from './recommendation.models';
import {
  derniereSoumission,
  ponderation,
  ponderationDetail,
  recommandationResponse,
} from './recommendation-testing';

describe('RecommendationService', () => {
  let service: RecommendationService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(RecommendationService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  // --- Succès -------------------------------------------------------------

  it('charge le classement avec la pagination par défaut', () => {
    const reponse = recommandationResponse();
    let resultat: unknown;

    service.getRecommandations().subscribe((value) => (resultat = value));

    const request = http.expectOne((req) => req.url === '/api/recommendation/recommandations');
    expect(request.request.method).toBe('GET');
    expect(request.request.params.get('page')).toBe('0');
    expect(request.request.params.get('size')).toBe('20');
    request.flush(reponse);

    expect(resultat).toEqual(reponse);
  });

  it('transmet page et size au classement', () => {
    let resultat: unknown;

    service.getRecommandations(2, 50).subscribe((value) => (resultat = value));

    const request = http.expectOne(
      (req) => req.url === '/api/recommendation/recommandations',
    );
    expect(request.request.params.get('page')).toBe('2');
    expect(request.request.params.get('size')).toBe('50');
    request.flush(recommandationResponse({ page: 2, size: 50 }));

    expect(resultat).toBeTruthy();
  });

  it('prévisualise le classement avec les pondérations du corps', () => {
    const poids = ponderation({ academique: 40, alternance: 5 });
    const reponse = recommandationResponse({
      ponderation: ponderationDetail({ ...poids, personnalisee: true }),
    });
    let resultat: unknown;

    service.previsualiser(poids).subscribe((value) => (resultat = value));

    const request = http.expectOne('/api/recommendation/recommandations/apercu');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual(poids);
    expect(request.request.params.keys()).toEqual([]);
    request.flush(reponse);

    expect(resultat).toEqual(reponse);
  });

  it('lit les pondérations enregistrées du compte', () => {
    const reponse = ponderationDetail({
      academique: 40,
      poidsEffectifs: ponderation({ academique: 40, domaine: 27.5862, contraintes: 13.7931, objectifs: 13.7931, alternance: 4.8276 }),
      personnalisee: true,
    });
    let resultat: unknown;

    service.getPonderation().subscribe((value) => (resultat = value));

    const request = http.expectOne('/api/recommendation/ponderation');
    expect(request.request.method).toBe('GET');
    request.flush(reponse);

    expect(resultat).toEqual(reponse);
  });

  it('enregistre les pondérations du compte', () => {
    const poids = ponderation({ domaine: 40 });
    const reponse = ponderationDetail({ ...poids, personnalisee: true });
    let resultat: unknown;

    service.enregistrerPonderation(poids).subscribe((value) => (resultat = value));

    const request = http.expectOne('/api/recommendation/ponderation');
    expect(request.request.method).toBe('PUT');
    expect(request.request.body).toEqual(poids);
    request.flush(reponse);

    expect(resultat).toEqual(reponse);
  });

  it('lit la dernière soumission du questionnaire', () => {
    const reponse = derniereSoumission();
    let resultat: unknown;

    service.getDerniereSoumission().subscribe((value) => (resultat = value));

    const request = http.expectOne('/api/recommendation/questionnaire/derniere');
    expect(request.request.method).toBe('GET');
    request.flush(reponse);

    expect(resultat).toEqual(reponse);
  });

  it('utilise uniquement des URLs relatives sous /api/recommendation sans double préfixe', () => {
    service.getRecommandations().subscribe();
    service.previsualiser(ponderation()).subscribe();
    service.getPonderation().subscribe();
    service.enregistrerPonderation(ponderation()).subscribe();
    service.getDerniereSoumission().subscribe();

    const requests = http.match(() => true);
    const urls = requests.map((request) => request.request.url);
    expect(urls).toEqual([
      '/api/recommendation/recommandations',
      '/api/recommendation/recommandations/apercu',
      '/api/recommendation/ponderation',
      '/api/recommendation/ponderation',
      '/api/recommendation/questionnaire/derniere',
    ]);
    for (const url of urls) {
      expect(url.startsWith('/api/recommendation/')).toBeTrue();
      expect(url).not.toContain('/api/api');
      expect(url).not.toMatch(/^https?:\/\//);
    }
    for (const request of requests) {
      request.flush({});
    }
  });

  // --- Erreurs typées -----------------------------------------------------

  it('type un 404 QUESTIONNAIRE_ABSENT pour le distinguer d’une panne', () => {
    let erreur: RecommendationApiError | undefined;

    service.getRecommandations().subscribe({
      error: (value: RecommendationApiError) => (erreur = value),
    });

    const request = http.expectOne((req) => req.url === '/api/recommendation/recommandations');
    request.flush(
      {
        type: 'about:blank',
        title: 'Questionnaire absent',
        status: 404,
        detail: "Aucun questionnaire n'a été enregistré pour ce compte",
        code: 'QUESTIONNAIRE_ABSENT',
      },
      { status: 404, statusText: 'Not Found' },
    );

    expect(erreur).toBeInstanceOf(RecommendationApiError);
    expect(erreur?.status).toBe(404);
    expect(erreur?.code).toBe('QUESTIONNAIRE_ABSENT');
    expect(erreur?.estQuestionnaireAbsent).toBeTrue();
    expect(erreur?.titre).toBe('Questionnaire absent');
    expect(erreur?.detail).toBe("Aucun questionnaire n'a été enregistré pour ce compte");
    expect(erreur?.message).toBe("Aucun questionnaire n'a été enregistré pour ce compte");
  });

  it('type un 503 CATALOGUE_INDISPONIBLE comme une panne distincte', () => {
    let erreur: RecommendationApiError | undefined;

    service.getRecommandations().subscribe({
      error: (value: RecommendationApiError) => (erreur = value),
    });

    const request = http.expectOne((req) => req.url === '/api/recommendation/recommandations');
    request.flush(
      {
        title: 'Catalogue indisponible',
        status: 503,
        detail: 'Le catalogue est momentanément indisponible',
        code: 'CATALOGUE_INDISPONIBLE',
      },
      { status: 503, statusText: 'Service Unavailable' },
    );

    expect(erreur).toBeInstanceOf(RecommendationApiError);
    expect(erreur?.status).toBe(503);
    expect(erreur?.code).toBe('CATALOGUE_INDISPONIBLE');
    expect(erreur?.estQuestionnaireAbsent).toBeFalse();
    expect(erreur?.detail).toBe('Le catalogue est momentanément indisponible');
  });

  it('type un 400 PONDERATION_INVALIDE avec les champs fautifs', () => {
    let erreur: RecommendationApiError | undefined;

    service.previsualiser(ponderation({ academique: -1 })).subscribe({
      error: (value: RecommendationApiError) => (erreur = value),
    });

    const request = http.expectOne('/api/recommendation/recommandations/apercu');
    request.flush(
      {
        title: 'Pondération invalide',
        status: 400,
        detail: 'Un ou plusieurs poids sont invalides : academique',
        code: 'PONDERATION_INVALIDE',
        champs: { academique: 'Le poids académique doit être compris entre 0 et 100' },
      },
      { status: 400, statusText: 'Bad Request' },
    );

    expect(erreur).toBeInstanceOf(RecommendationApiError);
    expect(erreur?.status).toBe(400);
    expect(erreur?.code).toBe('PONDERATION_INVALIDE');
    expect(erreur?.estQuestionnaireAbsent).toBeFalse();
    expect(erreur?.champs).toEqual({
      academique: 'Le poids académique doit être compris entre 0 et 100',
    });
  });

  it('type une panne réseau sans code métier', () => {
    let erreur: RecommendationApiError | undefined;

    service.getDerniereSoumission().subscribe({
      error: (value: RecommendationApiError) => (erreur = value),
    });

    const request = http.expectOne('/api/recommendation/questionnaire/derniere');
    request.error(new ProgressEvent('error'), { status: 0, statusText: 'Unknown Error' });

    expect(erreur).toBeInstanceOf(RecommendationApiError);
    expect(erreur?.status).toBe(0);
    expect(erreur?.code).toBeNull();
    expect(erreur?.estQuestionnaireAbsent).toBeFalse();
  });
});
