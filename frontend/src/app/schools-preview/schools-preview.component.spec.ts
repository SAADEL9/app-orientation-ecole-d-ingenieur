import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { SchoolsPreviewComponent } from './schools-preview.component';

describe('SchoolsPreviewComponent', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [SchoolsPreviewComponent],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('renders the schools returned by the catalogue', () => {
    const fixture = TestBed.createComponent(SchoolsPreviewComponent);
    fixture.detectChanges();

    http.expectOne((req) => req.url === '/api/catalog/ecoles').flush({
      content: [{ id: 1, nom: 'École A', statut: 'PUBLIC', ville: 'Rabat', typeConcours: 'Concours', fraisScolaire: 1000 }],
      totalElements: 1, totalPages: 1, number: 0, size: 3,
    });
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelectorAll('article.school').length).toBe(1);
    expect(fixture.nativeElement.textContent).toContain('École A');
  });

  it('renders no cards when the API fails', () => {
    const fixture = TestBed.createComponent(SchoolsPreviewComponent);
    fixture.detectChanges();

    http.expectOne((req) => req.url === '/api/catalog/ecoles').flush({}, { status: 500, statusText: 'Server Error' });
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelectorAll('article.school').length).toBe(0);
  });
});
