import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { AdminCatalogueService, CritereAdmissionAdminRequest, FiliereAdminRequest, FormationAdminRequest } from './admin-catalogue.service';

describe('AdminCatalogueService', () => {
  let service: AdminCatalogueService;
  let http: HttpTestingController;

  const detail = {
    id: 12,
    nom: 'ENSIAS',
    statut: 'PUBLIC' as const,
    ville: 'Rabat',
    typeConcours: 'Concours',
    fraisScolaire: 0,
    filieres: [],
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(AdminCatalogueService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('charge les écoles avec une taille de 100', () => {
    service.listerEcoles().subscribe();

    const request = http.expectOne((req) => req.url === '/api/catalog/ecoles');
    expect(request.request.method).toBe('GET');
    expect(request.request.params.get('size')).toBe('100');
    request.flush({ content: [], totalElements: 0, totalPages: 0, number: 0, size: 100 });
  });

  it('crée une école via /api/catalog/admin/ecoles', () => {
    const corps = {
      nom: 'ENSIAS',
      statut: 'PUBLIC' as const,
      ville: 'Rabat',
      typeConcours: 'Concours',
      fraisScolaire: 0,
    };

    service.creerEcole(corps).subscribe((ecole) => expect(ecole.id).toBe(12));

    const request = http.expectOne('/api/catalog/admin/ecoles');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual(corps);
    request.flush(detail);
  });

  it('modifie une école par son identifiant', () => {
    const corps = {
      nom: 'ENSIAS Rabat',
      statut: 'PUBLIC' as const,
      ville: 'Rabat',
      typeConcours: null,
      fraisScolaire: null,
    };

    service.modifierEcole(12, corps).subscribe();

    const request = http.expectOne('/api/catalog/admin/ecoles/12');
    expect(request.request.method).toBe('PUT');
    expect(request.request.body).toEqual(corps);
    request.flush(detail);
  });

  it('supprime une école par son identifiant', () => {
    service.supprimerEcole(12).subscribe();

    const request = http.expectOne('/api/catalog/admin/ecoles/12');
    expect(request.request.method).toBe('DELETE');
    request.flush(null, { status: 204, statusText: 'No Content' });
  });

  it('propage les erreurs HTTP de l’administration', () => {
    let statut: number | undefined;
    service.supprimerEcole(5).subscribe({
      error: (error) => (statut = error.status as number),
    });

    http.expectOne('/api/catalog/admin/ecoles/5')
      .flush({ code: 'ECOLE_NON_VIDE' }, { status: 409, statusText: 'Conflict' });

    expect(statut).toBe(409);
  });

  const ecole = {
    id: 1,
    nom: 'ENSIAS',
    statut: 'PUBLIC' as const,
    ville: 'Rabat',
    typeConcours: 'Concours',
    fraisScolaire: 0,
  };

  const filiereDetail = {
    id: 7,
    nom: 'Génie informatique',
    ecole,
    domaines: ['ia', 'data'] as FiliereAdminRequest['domaines'],
    formations: [],
  };

  const formation = {
    id: 3,
    nom: 'Cycle ingénieur',
    niveau: 'Cycle ingénieur',
    duree: 5,
    description: 'Formation d’ingénieur',
    critere: null,
    alternance: false,
  };

  it('charge les filières avec une taille de 100', () => {
    service.listerFilieres().subscribe();

    const request = http.expectOne((req) => req.url === '/api/catalog/filieres');
    expect(request.request.method).toBe('GET');
    expect(request.request.params.get('size')).toBe('100');
    request.flush({ content: [], totalElements: 0, totalPages: 0, number: 0, size: 100 });
  });

  it('charge le détail d’une filière via /api/catalog/filieres/{id}', () => {
    service.filiere(7).subscribe((detail) => expect(detail.formations).toEqual([]));

    const request = http.expectOne('/api/catalog/filieres/7');
    expect(request.request.method).toBe('GET');
    request.flush(filiereDetail);
  });

  it('crée une filière via /api/catalog/admin/filieres', () => {
    const corps: FiliereAdminRequest = { nom: 'Génie informatique', ecoleId: 1, domaines: ['ia', 'data'] };

    service.creerFiliere(corps).subscribe();

    const request = http.expectOne('/api/catalog/admin/filieres');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual(corps);
    request.flush(filiereDetail);
  });

  it('modifie une filière par son identifiant', () => {
    const corps: FiliereAdminRequest = { nom: 'Génie logiciel', ecoleId: 1, domaines: ['dev'] };

    service.modifierFiliere(7, corps).subscribe();

    const request = http.expectOne('/api/catalog/admin/filieres/7');
    expect(request.request.method).toBe('PUT');
    expect(request.request.body).toEqual(corps);
    request.flush({ ...filiereDetail, nom: 'Génie logiciel', domaines: ['dev'] });
  });

  it('supprime une filière par son identifiant', () => {
    service.supprimerFiliere(7).subscribe();

    const request = http.expectOne('/api/catalog/admin/filieres/7');
    expect(request.request.method).toBe('DELETE');
    request.flush(null, { status: 204, statusText: 'No Content' });
  });

  it('crée une formation dans une filière', () => {
    const corps: FormationAdminRequest = {
      nom: 'Cycle ingénieur',
      niveau: 'Cycle ingénieur',
      duree: 5,
      description: 'Formation d’ingénieur',
      alternance: false,
    };

    service.creerFormation(7, corps).subscribe((creee) => expect(creee.id).toBe(3));

    const request = http.expectOne('/api/catalog/admin/filieres/7/formations');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual(corps);
    request.flush(formation);
  });

  it('modifie une formation par son identifiant', () => {
    const corps: FormationAdminRequest = {
      nom: 'Cycle ingénieur en alternance',
      niveau: 'Cycle ingénieur',
      duree: 5,
      description: null,
      alternance: true,
    };

    service.modifierFormation(3, corps).subscribe();

    const request = http.expectOne('/api/catalog/admin/formations/3');
    expect(request.request.method).toBe('PUT');
    expect(request.request.body).toEqual(corps);
    request.flush({ ...formation, ...corps });
  });

  it('supprime une formation par son identifiant', () => {
    service.supprimerFormation(3).subscribe();

    const request = http.expectOne('/api/catalog/admin/formations/3');
    expect(request.request.method).toBe('DELETE');
    request.flush(null, { status: 204, statusText: 'No Content' });
  });

  it('enregistre le critère d’admission d’une formation', () => {
    const corps: CritereAdmissionAdminRequest = { moyenneMin: 13.5, matieresCle: ['Mathématiques', 'Physique'] };

    service.enregistrerCritere(3, corps).subscribe((critere) => {
      expect(critere.moyenneMin).toBe(13.5);
    });

    const request = http.expectOne('/api/catalog/admin/formations/3/critere-admission');
    expect(request.request.method).toBe('PUT');
    expect(request.request.body).toEqual(corps);
    request.flush({ moyenneMin: 13.5, matieresCle: ['Mathématiques', 'Physique'] });
  });

  it('supprime le critère d’admission d’une formation', () => {
    service.supprimerCritere(3).subscribe();

    const request = http.expectOne('/api/catalog/admin/formations/3/critere-admission');
    expect(request.request.method).toBe('DELETE');
    request.flush(null, { status: 204, statusText: 'No Content' });
  });
});
