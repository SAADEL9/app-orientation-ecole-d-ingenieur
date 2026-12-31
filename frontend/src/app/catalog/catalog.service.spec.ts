import { TestBed } from '@angular/core/testing';
import { HttpErrorResponse, provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { CatalogService } from './catalog.service';

describe('CatalogService', () => {
  let service: CatalogService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(CatalogService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('loads schools with only populated filters and pagination', () => {
    service.ecoles({
      nom: ' emsi ',
      statut: 'PUBLIC',
      ville: ' Rabat ',
      filiere: '',
      fraisMax: 45000,
      page: 1,
      size: 20,
      sort: 'nom,asc',
    }).subscribe();

    const request = http.expectOne((req) => req.url === '/api/catalog/ecoles');
    expect(request.request.params.get('nom')).toBe('emsi');
    expect(request.request.params.get('statut')).toBe('PUBLIC');
    expect(request.request.params.get('ville')).toBe('Rabat');
    expect(request.request.params.get('fraisMax')).toBe('45000');
    expect(request.request.params.get('page')).toBe('1');
    expect(request.request.params.has('filiere')).toBeFalse();
    expect(request.request.params.get('sort')).toBe('nom,asc');
    request.flush({ content: [], totalElements: 0, totalPages: 0, number: 1, size: 20 });
  });

  it('sends comparison identifiers as a comma-separated parameter', () => {
    service.comparerFilieres([7, 2, 9]).subscribe();

    const request = http.expectOne((req) => req.url === '/api/catalog/filieres/comparaison');
    expect(request.request.params.get('ids')).toBe('7,2,9');
    request.flush({ filieres: [] });
  });

  it('loads an individual school by id', () => {
    service.ecole(12).subscribe();

    const request = http.expectOne('/api/catalog/ecoles/12');
    request.flush({
      id: 12, nom: 'École exemple', statut: 'PUBLIC', ville: 'Rabat',
      typeConcours: null, fraisScolaire: null, filieres: [],
    });
  });

  it('loads programs with the school filters and pagination', () => {
    service.filieres({ statut: 'PRIVE', ville: 'Rabat', page: 2, size: 50 }).subscribe();

    const request = http.expectOne((request) => request.url === '/api/catalog/filieres');
    expect(request.request.params.get('statut')).toBe('PRIVE');
    expect(request.request.params.get('ville')).toBe('Rabat');
    expect(request.request.params.get('page')).toBe('2');
    expect(request.request.params.get('size')).toBe('50');
    expect(request.request.params.has('fraisMax')).toBeFalse();
    expect(request.request.params.has('sort')).toBeFalse();
    request.flush({ content: [], totalElements: 0, totalPages: 0, number: 2, size: 50 });
  });

  it('omits blank filters and empty pagination parameters', () => {
    service.ecoles({ nom: '   ', ville: '   ', filiere: ' génie ', fraisMax: '', niveau: '' }).subscribe();

    const request = http.expectOne((request) => request.url === '/api/catalog/ecoles');
    expect(request.request.params.has('nom')).toBeFalse();
    expect(request.request.params.has('ville')).toBeFalse();
    expect(request.request.params.has('niveau')).toBeFalse();
    expect(request.request.params.has('fraisMax')).toBeFalse();
    expect(request.request.params.has('page')).toBeFalse();
    expect(request.request.params.has('size')).toBeFalse();
    expect(request.request.params.get('filiere')).toBe('génie');
    request.flush({ content: [], totalElements: 0, totalPages: 0, number: 0, size: 20 });
  });

  it('keeps the zero value of fraisMax', () => {
    service.ecoles({ fraisMax: 0 }).subscribe();

    const request = http.expectOne((request) => request.url === '/api/catalog/ecoles');
    expect(request.request.params.get('fraisMax')).toBe('0');
    request.flush({ content: [], totalElements: 0, totalPages: 0, number: 0, size: 20 });
  });

  it('loads an individual program by id', () => {
    service.filiere(7).subscribe();

    const request = http.expectOne((request) => request.url === '/api/catalog/filieres/7');
    request.flush({
      id: 7, nom: 'Génie civil',
      ecole: { id: 2, nom: 'École BTP', statut: 'PUBLIC', ville: 'Rabat', typeConcours: null, fraisScolaire: 0 },
      formations: [],
    });
    expect(request.request.method).toBe('GET');
  });

  it('compares schools with a comma-separated identifier list', () => {
    service.comparerEcoles([2, 1]).subscribe();

    const request = http.expectOne((request) => request.url === '/api/catalog/ecoles/comparaison');
    expect(request.request.params.get('ids')).toBe('2,1');
    request.flush({ ecoles: [] });
  });

  it('propagates HTTP errors to the caller', () => {
    let received: HttpErrorResponse | undefined;
    service.ecole(99).subscribe({ error: (error: HttpErrorResponse) => (received = error) });

    http.expectOne((request) => request.url === '/api/catalog/ecoles/99').flush({}, { status: 500, statusText: 'Server Error' });

    expect(received?.status).toBe(500);
  });
});
