import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import {
  AdminStatistiquesService,
  ResultatStatistiques,
  StatistiquesCatalogue,
  StatistiquesRecommandation,
  StatistiquesUtilisateurs,
} from './admin-statistiques.service';

describe('AdminStatistiquesService', () => {
  let service: AdminStatistiquesService;
  let http: HttpTestingController;

  const utilisateurs: StatistiquesUtilisateurs = {
    totalUtilisateurs: 10,
    etudiants: 8,
    admins: 2,
    comptesActifs: 9,
    comptesDesactives: 1,
    nouveaux7Jours: 2,
    nouveaux30Jours: 5,
  };

  const catalogue: StatistiquesCatalogue = {
    totalEcoles: 5,
    ecolesPubliques: 3,
    ecolesPrivees: 2,
    totalFilieres: 9,
    totalFormations: 14,
    formationsAvecCritere: 6,
    repartitionVilles: [{ ville: 'Casablanca', ecoles: 2 }],
    repartitionDomaines: [{ domaine: 'ia', filieres: 2 }],
  };

  const recommandation: StatistiquesRecommandation = {
    totalSoumissions: 20,
    utilisateursAyantSoumis: 12,
    soumissions7Jours: 3,
    soumissions30Jours: 9,
    ponderationsPersonnalisees: 4,
    derniereSoumission: '2026-03-14T09:30:00Z',
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(AdminStatistiquesService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('charge les statistiques utilisateurs avec les identifiants', () => {
    let resultat: ResultatStatistiques<StatistiquesUtilisateurs> | undefined;
    service.utilisateurs().subscribe((r) => (resultat = r));

    const requete = http.expectOne('/api/auth/statistiques');
    expect(requete.request.method).toBe('GET');
    expect(requete.request.withCredentials).toBeTrue();
    requete.flush(utilisateurs);

    expect(resultat).toEqual({ donnees: utilisateurs, erreur: null });
  });

  it('charge les statistiques du catalogue', () => {
    let resultat: ResultatStatistiques<StatistiquesCatalogue> | undefined;
    service.catalogue().subscribe((r) => (resultat = r));

    const requete = http.expectOne('/api/catalog/admin/statistiques');
    expect(requete.request.method).toBe('GET');
    requete.flush(catalogue);

    expect(resultat).toEqual({ donnees: catalogue, erreur: null });
  });

  it('charge les statistiques de recommandation', () => {
    let resultat: ResultatStatistiques<StatistiquesRecommandation> | undefined;
    service.recommandation().subscribe((r) => (resultat = r));

    const requete = http.expectOne('/api/recommendation/admin/statistiques');
    expect(requete.request.method).toBe('GET');
    requete.flush(recommandation);

    expect(resultat).toEqual({ donnees: recommandation, erreur: null });
  });

  it('convertit chaque erreur HTTP en résultat sans bloquer les autres appels', () => {
    const resultats: Record<string, ResultatStatistiques<unknown>> = {};
    service.utilisateurs().subscribe((r) => (resultats['utilisateurs'] = r));
    service.catalogue().subscribe((r) => (resultats['catalogue'] = r));
    service.recommandation().subscribe((r) => (resultats['recommandation'] = r));

    http.expectOne('/api/auth/statistiques').flush(
      { code: 'INDISPONIBLE' },
      { status: 503, statusText: 'Service Unavailable' },
    );
    http.expectOne('/api/catalog/admin/statistiques').flush(catalogue);
    http.expectOne('/api/recommendation/admin/statistiques').flush(recommandation);

    expect(resultats['utilisateurs'].donnees).toBeNull();
    expect((resultats['utilisateurs'].erreur as { status: number }).status).toBe(503);
    expect(resultats['catalogue']).toEqual({ donnees: catalogue, erreur: null });
    expect(resultats['recommandation']).toEqual({ donnees: recommandation, erreur: null });
  });
});
