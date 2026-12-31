import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, Router, provideRouter } from '@angular/router';
import { CatalogListComponent } from './catalog-list.component';
import { CatalogKind } from './catalog.models';
import {
  createActivatedRouteStub,
  ecoleResume,
  filiereResume,
  matchesUrl,
  pageResult,
} from './catalog-testing';

describe('CatalogListComponent', () => {
  let http: HttpTestingController;
  let router: Router;

  function setup(kind: CatalogKind, query: Record<string, string> = {}): ComponentFixture<CatalogListComponent> {
    const route = createActivatedRouteStub({ data: { kind }, query });
    TestBed.configureTestingModule({
      imports: [CatalogListComponent],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        { provide: ActivatedRoute, useValue: route },
      ],
    });
    const fixture = TestBed.createComponent(CatalogListComponent);
    http = TestBed.inject(HttpTestingController);
    router = TestBed.inject(Router);
    fixture.detectChanges();
    return fixture;
  }

  function text(fixture: ComponentFixture<CatalogListComponent>): string {
    return (fixture.nativeElement as HTMLElement).textContent ?? '';
  }

  afterEach(() => http?.verify());

  it('loads schools with the default pagination and renders the cards', () => {
    const fixture = setup('ecoles');

    expect(text(fixture)).toContain('Chargement du catalogue');
    const request = http.expectOne(matchesUrl('/api/catalog/ecoles'));
    expect(request.request.params.get('page')).toBe('0');
    expect(request.request.params.get('size')).toBe('20');
    expect(request.request.params.get('sort')).toBe('nom,asc');
    expect(request.request.params.has('statut')).toBeFalse();

    request.flush(pageResult(
      [ecoleResume({ id: 1, nom: 'École Atlas' }), ecoleResume({ id: 2, nom: 'École Oasis', ville: 'Rabat', statut: 'PUBLIC' })],
      { totalElements: 12, totalPages: 2 },
    ));
    fixture.detectChanges();

    expect(text(fixture)).toContain('École Atlas');
    expect(text(fixture)).toContain('École Oasis');
    expect(text(fixture)).toContain('12 résultats');
    expect(text(fixture)).toContain('Page 1 sur 2');
  });

  it('masque les filtres par défaut et les affiche avec le bouton', () => {
    const fixture = setup('ecoles');
    http.expectOne(matchesUrl('/api/catalog/ecoles')).flush(pageResult([ecoleResume()]));
    fixture.detectChanges();

    const el = fixture.nativeElement as HTMLElement;
    expect(el.querySelector('.filter-grid')).toBeNull();
    const bouton = el.querySelector<HTMLButtonElement>('.filter-toggle')!;
    expect(bouton.getAttribute('aria-expanded')).toBe('false');

    bouton.click();
    fixture.detectChanges();
    expect(el.querySelector('.filter-grid')).not.toBeNull();
    expect(bouton.getAttribute('aria-expanded')).toBe('true');

    bouton.click();
    fixture.detectChanges();
    expect(el.querySelector('.filter-grid')).toBeNull();
  });

  it('restores filters, page and page size from the URL', () => {
    const fixture = setup('ecoles', {
      nom: 'emsi',
      statut: 'PUBLIC',
      ville: 'Rabat',
      page: '1',
      size: '10',
      sort: 'fraisScolaire,asc',
    });

    const request = http.expectOne(matchesUrl('/api/catalog/ecoles'));
    expect(request.request.params.get('nom')).toBe('emsi');
    expect(request.request.params.get('statut')).toBe('PUBLIC');
    expect(request.request.params.get('ville')).toBe('Rabat');
    expect(request.request.params.get('page')).toBe('1');
    expect(request.request.params.get('size')).toBe('10');
    expect(request.request.params.get('sort')).toBe('fraisScolaire,asc');
    request.flush(pageResult([ecoleResume()], { number: 1, totalPages: 3, totalElements: 21, size: 10 }));
    fixture.detectChanges();

    const sizeSelect = (fixture.nativeElement as HTMLElement).querySelector<HTMLSelectElement>('.page-size select');
    expect(sizeSelect?.value).toBe('10');
    expect(text(fixture)).toContain('Page 2 sur 3');
    expect(fixture.componentInstance.pageSize).toBe(10);
    expect((fixture.nativeElement as HTMLElement).querySelector('.filter-grid')).not.toBeNull();
    expect((fixture.nativeElement as HTMLElement).querySelector('.filter-count')?.textContent).toContain('2');
  });

  it('sends the search bar term as the nom query parameter', () => {
    const fixture = setup('ecoles');
    http.expectOne(matchesUrl('/api/catalog/ecoles')).flush(pageResult([]));
    fixture.detectChanges();

    const navigate = spyOn(router, 'navigate').and.returnValue(Promise.resolve(true));
    const input = (fixture.nativeElement as HTMLElement).querySelector<HTMLInputElement>('.search-box input')!;
    input.value = '  emsi  ';
    input.dispatchEvent(new Event('input'));
    fixture.detectChanges();
    (fixture.nativeElement as HTMLElement).querySelector('form')!.dispatchEvent(new Event('submit'));

    expect(navigate).toHaveBeenCalledWith([], jasmine.objectContaining({
      queryParams: jasmine.objectContaining({ nom: 'emsi', page: 0, size: 20, sort: 'nom,asc' }),
    }));
  });

  it('navigates with normalized query parameters when filters are submitted', () => {
    const fixture = setup('ecoles');
    http.expectOne(matchesUrl('/api/catalog/ecoles')).flush(pageResult([], { totalPages: 0 }));
    fixture.detectChanges();

    const navigate = spyOn(router, 'navigate').and.returnValue(Promise.resolve(true));
    fixture.componentInstance.filtersForm.patchValue({
      statut: 'PUBLIC',
      ville: '  Rabat  ',
      filiere: '',
      fraisMax: 30000,
      niveau: '',
      sort: 'ville,asc',
    });
    (fixture.nativeElement as HTMLElement).querySelector('form')!.dispatchEvent(new Event('submit'));

    expect(navigate).toHaveBeenCalledWith([], jasmine.objectContaining({
      queryParams: {
        page: 0,
        size: 20,
        sort: 'ville,asc',
        statut: 'PUBLIC',
        ville: 'Rabat',
        fraisMax: 30000,
      },
    }));
  });

  it('shows the empty state and clears the filters on demand', () => {
    const fixture = setup('ecoles');
    http.expectOne(matchesUrl('/api/catalog/ecoles')).flush(pageResult([], { totalPages: 0 }));
    fixture.detectChanges();

    expect(text(fixture)).toContain('Aucun résultat pour ces critères');

    const navigate = spyOn(router, 'navigate').and.returnValue(Promise.resolve(true));
    const clear = (fixture.nativeElement as HTMLElement).querySelector<HTMLButtonElement>('.state-card button');
    clear!.click();

    expect(navigate).toHaveBeenCalledWith([], jasmine.objectContaining({
      queryParams: { page: 0, size: 20, sort: 'nom,asc' },
    }));
  });

  it('shows an error state and retries the request', () => {
    const fixture = setup('ecoles');
    http.expectOne(matchesUrl('/api/catalog/ecoles')).flush({}, { status: 500, statusText: 'Server Error' });
    fixture.detectChanges();

    expect(text(fixture)).toContain('Le catalogue est momentanément indisponible');

    (fixture.nativeElement as HTMLElement).querySelector<HTMLButtonElement>('.error-state button')!.click();
    const retry = http.expectOne(matchesUrl('/api/catalog/ecoles'));
    retry.flush(pageResult([ecoleResume({ nom: 'École Relancée' })]));
    fixture.detectChanges();

    expect(text(fixture)).toContain('École Relancée');
  });

  it('limits the comparison to three schools and opens the comparison', () => {
    const fixture = setup('ecoles');
    http.expectOne(matchesUrl('/api/catalog/ecoles')).flush(pageResult(
      [1, 2, 3, 4].map((id) => ecoleResume({ id, nom: `École ${id}` })),
    ));
    fixture.detectChanges();

    const buttons = Array.from(
      (fixture.nativeElement as HTMLElement).querySelectorAll<HTMLButtonElement>('.select-button'),
    );
    buttons[0].click();
    buttons[1].click();
    buttons[2].click();
    fixture.detectChanges();

    expect(text(fixture)).toContain('3/3 sélectionnés');
    expect(buttons[3].disabled).toBeTrue();

    const navigate = spyOn(router, 'navigate').and.returnValue(Promise.resolve(true));
    (fixture.nativeElement as HTMLElement).querySelector<HTMLButtonElement>('.compare-action button')!.click();
    expect(navigate).toHaveBeenCalledWith(['/catalogue/comparer', 'ecoles'], {
      queryParams: { ids: '1,2,3' },
    });

    buttons[0].click();
    fixture.detectChanges();
    expect(buttons[3].disabled).toBeFalse();
  });

  it('keeps filters when paginating', () => {
    const fixture = setup('ecoles', { statut: 'PUBLIC', ville: 'Rabat', page: '0', size: '10' });
    http.expectOne(matchesUrl('/api/catalog/ecoles')).flush(pageResult([ecoleResume()], { totalPages: 3, totalElements: 25 }));
    fixture.detectChanges();

    const navigate = spyOn(router, 'navigate').and.returnValue(Promise.resolve(true));
    const pagerButtons = (fixture.nativeElement as HTMLElement).querySelectorAll<HTMLButtonElement>('.pager button');
    pagerButtons[1].click();

    expect(navigate).toHaveBeenCalledWith([], jasmine.objectContaining({
      queryParams: jasmine.objectContaining({ statut: 'PUBLIC', ville: 'Rabat', page: 1 }),
    }));
  });

  it('changes the page size and returns to the first page', () => {
    const fixture = setup('ecoles', { page: '2', size: '10' });
    http.expectOne(matchesUrl('/api/catalog/ecoles')).flush(pageResult([ecoleResume()], { number: 2, totalPages: 6, totalElements: 60 }));
    fixture.detectChanges();

    const navigate = spyOn(router, 'navigate').and.returnValue(Promise.resolve(true));
    const sizeSelect = (fixture.nativeElement as HTMLElement).querySelector<HTMLSelectElement>('.page-size select')!;
    sizeSelect.value = '50';
    sizeSelect.dispatchEvent(new Event('change'));

    expect(navigate).toHaveBeenCalledWith([], jasmine.objectContaining({
      queryParams: jasmine.objectContaining({ page: 0, size: 50 }),
    }));
  });

  it('loads programs and shows the parent school information', () => {
    const fixture = setup('filieres', { ville: 'Rabat' });

    const request = http.expectOne(matchesUrl('/api/catalog/filieres'));
    expect(request.request.params.get('ville')).toBe('Rabat');
    request.flush(pageResult([
      filiereResume({ id: 7, nom: 'Génie biomédical', ecole: ecoleResume({ nom: 'École Santé', ville: 'Rabat', statut: 'PUBLIC' }) }),
    ]));
    fixture.detectChanges();

    expect(text(fixture)).toContain('Génie biomédical');
    expect(text(fixture)).toContain('École Santé');
    expect(text(fixture)).toContain('Publique');
    expect((fixture.nativeElement as HTMLElement).querySelector('a[href="/catalogue/filieres/7"]')).not.toBeNull();
  });
});
