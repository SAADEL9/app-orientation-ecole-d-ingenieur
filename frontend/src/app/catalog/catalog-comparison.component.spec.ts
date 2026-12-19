import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, Router, provideRouter } from '@angular/router';
import { CatalogComparisonComponent } from './catalog-comparison.component';
import { CatalogKind } from './catalog.models';
import { createActivatedRouteStub, ecoleDetail, filiereDetail, matchesUrl } from './catalog-testing';

describe('CatalogComparisonComponent', () => {
  let http: HttpTestingController;
  let router: Router;

  function setup(kind: CatalogKind, ids: string): ComponentFixture<CatalogComparisonComponent> {
    const route = createActivatedRouteStub({ data: { kind }, query: { ids } });
    TestBed.configureTestingModule({
      imports: [CatalogComparisonComponent],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        { provide: ActivatedRoute, useValue: route },
      ],
    });
    const fixture = TestBed.createComponent(CatalogComparisonComponent);
    http = TestBed.inject(HttpTestingController);
    router = TestBed.inject(Router);
    fixture.detectChanges();
    return fixture;
  }

  function text(fixture: ComponentFixture<CatalogComparisonComponent>): string {
    return (fixture.nativeElement as HTMLElement).textContent ?? '';
  }

  afterEach(() => http?.verify());

  it('refuses a comparison with fewer than two identifiers', () => {
    const fixture = setup('ecoles', '1');

    expect(text(fixture)).toContain('Choisis deux ou trois éléments distincts');
    expect(text(fixture)).toContain('Retourner au catalogue');
    http.expectNone(matchesUrl('/api/catalog/ecoles/comparaison'));
  });

  it('refuses duplicated identifiers', () => {
    const fixture = setup('filieres', '4,4');

    expect(text(fixture)).toContain('Choisis deux ou trois éléments distincts');
  });

  it('loads the schools in the order given by the URL', () => {
    const fixture = setup('ecoles', '2,1');

    const request = http.expectOne(matchesUrl('/api/catalog/ecoles/comparaison'));
    expect(request.request.params.get('ids')).toBe('2,1');
    request.flush({ ecoles: [ecoleDetail({ id: 2, nom: 'École Beta' }), ecoleDetail({ id: 1, nom: 'École Alpha' })] });
    fixture.detectChanges();

    const cards = (fixture.nativeElement as HTMLElement).querySelectorAll('.comparison-card');
    expect(cards.length).toBe(2);
    expect(cards[0].textContent).toContain('École Beta');
    expect(cards[1].textContent).toContain('École Alpha');
    expect(fixture.componentInstance.selection.ids('ecoles')).toEqual([2, 1]);
  });

  it('returns to the list when removing an item leaves too few elements', () => {
    const fixture = setup('ecoles', '1,2');
    http.expectOne(matchesUrl('/api/catalog/ecoles/comparaison')).flush({
      ecoles: [ecoleDetail({ id: 1 }), ecoleDetail({ id: 2 })],
    });
    fixture.detectChanges();

    const navigate = spyOn(router, 'navigate').and.returnValue(Promise.resolve(true));
    (fixture.nativeElement as HTMLElement).querySelector<HTMLButtonElement>('.remove')!.click();

    expect(fixture.componentInstance.selection.ids('ecoles')).toEqual([2]);
    expect(navigate).toHaveBeenCalledWith(['/catalogue', 'ecoles']);
  });

  it('keeps the identifiers in the URL when removing an item from a three-way comparison', () => {
    const fixture = setup('ecoles', '1,2,3');
    http.expectOne(matchesUrl('/api/catalog/ecoles/comparaison')).flush({
      ecoles: [ecoleDetail({ id: 1 }), ecoleDetail({ id: 2 }), ecoleDetail({ id: 3 })],
    });
    fixture.detectChanges();

    const navigate = spyOn(router, 'navigate').and.returnValue(Promise.resolve(true));
    (fixture.nativeElement as HTMLElement).querySelector<HTMLButtonElement>('.remove')!.click();

    expect(navigate).toHaveBeenCalledWith([], jasmine.objectContaining({
      queryParams: { ids: '2,3' },
    }));
  });

  it('offers a retry after a server error', () => {
    const fixture = setup('ecoles', '1,2');
    http.expectOne(matchesUrl('/api/catalog/ecoles/comparaison')).flush({}, { status: 500, statusText: 'Server Error' });
    fixture.detectChanges();

    expect(text(fixture)).toContain('Comparaison impossible');
    const retry = Array.from(
      (fixture.nativeElement as HTMLElement).querySelectorAll<HTMLButtonElement>('.state-card button'),
    ).find((button) => button.textContent?.includes('Réessayer'));
    expect(retry).toBeDefined();

    retry!.click();
    http.expectOne(matchesUrl('/api/catalog/ecoles/comparaison')).flush({
      ecoles: [ecoleDetail({ id: 1, nom: 'École Alpha' }), ecoleDetail({ id: 2, nom: 'École Beta' })],
    });
    fixture.detectChanges();

    expect(text(fixture)).toContain('École Alpha');
  });

  it('does not offer a retry when the backend rejects the identifiers', () => {
    const fixture = setup('ecoles', '1,2');
    http.expectOne(matchesUrl('/api/catalog/ecoles/comparaison')).flush(
      { title: 'Bad Request' },
      { status: 400, statusText: 'Bad Request' },
    );
    fixture.detectChanges();

    expect(text(fixture)).toContain('deux ou trois identifiants distincts');
    const buttons = Array.from(
      (fixture.nativeElement as HTMLElement).querySelectorAll<HTMLButtonElement>('.state-card button'),
    );
    expect(buttons.some((button) => button.textContent?.includes('Réessayer'))).toBeFalse();
  });

  it('compares programs with their formations and admission criteria', () => {
    const fixture = setup('filieres', '7,8');

    const request = http.expectOne(matchesUrl('/api/catalog/filieres/comparaison'));
    expect(request.request.params.get('ids')).toBe('7,8');
    request.flush({
      filieres: [
        filiereDetail({
          id: 7,
          nom: 'Génie biomédical',
          formations: [{ id: 20, nom: 'Cycle ingénieur', niveau: 'Cycle ingénieur', duree: 5, description: null, critere: { moyenneMin: 14, matieresCle: ['SVT'] } }],
        }),
        filiereDetail({ id: 8, nom: 'Génie civil', formations: [] }),
      ],
    });
    fixture.detectChanges();

    const content = text(fixture);
    expect(content).toContain('Génie biomédical');
    expect(content).toContain('Moyenne minimale : 14 / 20');
    expect(content).toContain('SVT');
    expect(content).toContain('Génie civil');
  });
});
