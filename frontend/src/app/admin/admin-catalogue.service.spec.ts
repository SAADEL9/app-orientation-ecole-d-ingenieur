import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { AdminCatalogueService } from './admin-catalogue.service';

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
});
