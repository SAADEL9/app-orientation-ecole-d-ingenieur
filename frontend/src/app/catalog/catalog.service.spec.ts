import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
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
      statut: 'PUBLIC',
      ville: ' Rabat ',
      filiere: '',
      fraisMax: 45000,
      page: 1,
      size: 20,
      sort: 'nom,asc',
    }).subscribe();

    const request = http.expectOne((req) => req.url === '/api/catalog/ecoles');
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
});
