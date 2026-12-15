import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, provideRouter } from '@angular/router';
import { CatalogDetailComponent } from './catalog-detail.component';
import { CatalogKind, Formation } from './catalog.models';
import { createActivatedRouteStub, ecoleDetail, filiereDetail, matchesUrl } from './catalog-testing';

describe('CatalogDetailComponent', () => {
  let http: HttpTestingController;

  function setup(kind: CatalogKind, params: Record<string, string>): ComponentFixture<CatalogDetailComponent> {
    const route = createActivatedRouteStub({ data: { kind }, params });
    TestBed.configureTestingModule({
      imports: [CatalogDetailComponent],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        { provide: ActivatedRoute, useValue: route },
      ],
    });
    const fixture = TestBed.createComponent(CatalogDetailComponent);
    http = TestBed.inject(HttpTestingController);
    fixture.detectChanges();
    return fixture;
  }

  function text(fixture: ComponentFixture<CatalogDetailComponent>): string {
    return (fixture.nativeElement as HTMLElement).textContent ?? '';
  }

  const formation: Formation = {
    id: 10,
    nom: 'Cycle ingénieur',
    niveau: 'Cycle ingénieur',
    duree: 5,
    description: 'Formation d’ingénieur en informatique',
    critere: { moyenneMin: 13.5, matieresCle: ['Mathématiques', 'Physique'] },
  };

  afterEach(() => http?.verify());

  it('shows a loading state and the breadcrumb while fetching a school', () => {
    const fixture = setup('ecoles', { id: '1' });

    expect(text(fixture)).toContain('Chargement de la fiche');
    expect(text(fixture)).toContain('Catalogue');
    expect(text(fixture)).toContain('Écoles');

    http.expectOne(matchesUrl('/api/catalog/ecoles/1')).flush(ecoleDetail());
  });

  it('renders the school sheet with its programs, formations and criteria', () => {
    const fixture = setup('ecoles', { id: '1' });

    http.expectOne(matchesUrl('/api/catalog/ecoles/1')).flush(ecoleDetail({
      id: 1,
      nom: 'École fictive Atlas',
      filieres: [{ id: 3, nom: 'Génie informatique', formations: [formation] }],
    }));
    fixture.detectChanges();

    const content = text(fixture);
    expect(content).toContain('École fictive Atlas');
    expect(content).toContain('Génie informatique');
    expect(content).toContain('Cycle ingénieur');
    expect(content).toContain('13.5 / 20');
    expect(content).toContain('Mathématiques');

    const element = fixture.nativeElement as HTMLElement;
    expect(element.querySelector('.breadcrumb [aria-current="page"]')?.textContent).toContain('École fictive Atlas');
    expect(element.querySelector('a[href="/catalogue/filieres/3"]')).not.toBeNull();
  });

  it('renders a program sheet with a link to its parent school', () => {
    const fixture = setup('filieres', { id: '5' });

    http.expectOne(matchesUrl('/api/catalog/filieres/5')).flush(filiereDetail({
      id: 5,
      nom: 'Génie civil',
      ecole: { id: 2, nom: 'École BTP', statut: 'PUBLIC', ville: 'Rabat', typeConcours: null, fraisScolaire: 0 },
      formations: [formation],
    }));
    fixture.detectChanges();

    const content = text(fixture);
    expect(content).toContain('Génie civil');
    expect(content).toContain('École BTP');
    expect(content).toContain('Voir l’école');

    const element = fixture.nativeElement as HTMLElement;
    expect(element.querySelector('a[href="/catalogue/ecoles/2"]')).not.toBeNull();
    expect(element.querySelector('.breadcrumb [aria-current="page"]')?.textContent).toContain('Génie civil');
  });

  it('shows a readable not found state without a retry action', () => {
    const fixture = setup('ecoles', { id: '404' });

    http.expectOne(matchesUrl('/api/catalog/ecoles/404')).flush({ title: 'Not Found' }, { status: 404, statusText: 'Not Found' });
    fixture.detectChanges();

    expect(text(fixture)).toContain('Fiche introuvable');
    expect(text(fixture)).toContain('Revenir au catalogue');
    expect((fixture.nativeElement as HTMLElement).querySelector('button')).toBeNull();
  });

  it('treats an invalid identifier as not found without calling the API', () => {
    const fixture = setup('ecoles', { id: 'abc' });

    expect(text(fixture)).toContain('Fiche introuvable');
    expect(text(fixture)).toContain('invalide');
    http.expectNone(matchesUrl('/api/catalog/ecoles/NaN'));
  });

  it('keeps the filters aside and retries after a server error', () => {
    const fixture = setup('ecoles', { id: '2' });

    http.expectOne(matchesUrl('/api/catalog/ecoles/2')).flush({}, { status: 500, statusText: 'Server Error' });
    fixture.detectChanges();

    expect(text(fixture)).toContain('Impossible de charger cette fiche');
    const retry = (fixture.nativeElement as HTMLElement).querySelector<HTMLButtonElement>('.state-card button');
    expect(retry?.textContent).toContain('Réessayer');

    retry!.click();
    http.expectOne(matchesUrl('/api/catalog/ecoles/2')).flush(ecoleDetail({ id: 2, nom: 'École Relancée' }));
    fixture.detectChanges();

    expect(text(fixture)).toContain('École Relancée');
  });

  it('adds the current school to the comparison selection', () => {
    const fixture = setup('ecoles', { id: '1' });
    http.expectOne(matchesUrl('/api/catalog/ecoles/1')).flush(ecoleDetail({ id: 1 }));
    fixture.detectChanges();

    const button = (fixture.nativeElement as HTMLElement)
      .querySelectorAll<HTMLButtonElement>('.header-actions button')[0];
    button.click();
    fixture.detectChanges();

    expect(fixture.componentInstance.selection.contains('ecoles', 1)).toBeTrue();
    expect(text(fixture)).toContain('Retirer de la comparaison');
  });
});
