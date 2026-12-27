import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { AdminFilieresComponent } from './admin-filieres.component';
import { FiliereAdmin, FiliereAdminDetail } from './admin-catalogue.service';
import { EcoleResume } from '../catalog/catalog.models';

describe('AdminFilieresComponent', () => {
  let http: HttpTestingController;

  const ecole: EcoleResume = {
    id: 10,
    nom: 'ENSIAS',
    statut: 'PUBLIC',
    ville: 'Rabat',
    typeConcours: 'Concours',
    fraisScolaire: 0,
  };

  function filiere(overrides: Partial<FiliereAdmin> = {}): FiliereAdmin {
    return {
      id: 1,
      nom: 'Génie informatique',
      ecole,
      domaines: ['ia', 'data'],
      ...overrides,
    };
  }

  function detail(filiere: FiliereAdmin, nbFormations = 0): FiliereAdminDetail {
    return {
      ...filiere,
      formations: Array.from({ length: nbFormations }, (_, index) => ({
        id: index + 1,
        nom: `Formation ${index + 1}`,
        niveau: null,
        duree: null,
        description: null,
        critere: null,
        alternance: false,
      })),
    };
  }

  function page<T>(content: T[]) {
    return { content, totalElements: content.length, totalPages: 1, number: 0, size: 100 };
  }

  function texte(fixture: ComponentFixture<AdminFilieresComponent>): string {
    return ((fixture.nativeElement as HTMLElement).textContent ?? '').replace(/[\u00a0\u202f]/g, ' ');
  }

  function bouton(fixture: ComponentFixture<AdminFilieresComponent>, label: string): HTMLButtonElement {
    const button = Array.from((fixture.nativeElement as HTMLElement).querySelectorAll('button'))
      .find((candidat) => candidat.textContent?.trim().includes(label));
    expect(button).withContext(label).toBeDefined();
    return button as HTMLButtonElement;
  }

  async function stable(fixture: ComponentFixture<AdminFilieresComponent>): Promise<void> {
    for (let i = 0; i < 5; i++) {
      await Promise.resolve();
    }
    await fixture.whenStable();
    fixture.detectChanges();
    for (let i = 0; i < 5; i++) {
      await Promise.resolve();
    }
    fixture.detectChanges();
  }

  async function saisir(
    fixture: ComponentFixture<AdminFilieresComponent>,
    selecteur: string,
    valeur: string,
  ): Promise<void> {
    const champ = (fixture.nativeElement as HTMLElement).querySelector(selecteur) as
      | HTMLInputElement
      | HTMLSelectElement;
    expect(champ).withContext(selecteur).not.toBeNull();
    champ.value = valeur;
    champ.dispatchEvent(new Event('input'));
    champ.dispatchEvent(new Event('change'));
    fixture.detectChanges();
    await stable(fixture);
  }

  async function cocher(
    fixture: ComponentFixture<AdminFilieresComponent>,
    code: string,
    coche: boolean,
  ): Promise<void> {
    const champ = (fixture.nativeElement as HTMLElement).querySelector(`#domaine-${code}`) as HTMLInputElement;
    expect(champ).withContext(code).not.toBeNull();
    champ.checked = coche;
    champ.dispatchEvent(new Event('change'));
    fixture.detectChanges();
    await stable(fixture);
  }

  async function creer(
    filieres: FiliereAdmin[] = [filiere()],
    ecoles: EcoleResume[] = [ecole],
    nbFormations: Record<number, number> = {},
  ): Promise<ComponentFixture<AdminFilieresComponent>> {
    TestBed.configureTestingModule({
      imports: [AdminFilieresComponent],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    http = TestBed.inject(HttpTestingController);
    const fixture = TestBed.createComponent(AdminFilieresComponent);
    fixture.detectChanges();
    http.expectOne((req) => req.url === '/api/catalog/ecoles' && req.params.get('size') === '100')
      .flush(page(ecoles));
    http.expectOne((req) => req.url === '/api/catalog/filieres' && req.params.get('size') === '100')
      .flush(page(filieres));
    await stable(fixture);
    for (const item of filieres) {
      http.expectOne(`/api/catalog/filieres/${item.id}`)
        .flush(detail(item, nbFormations[item.id] ?? 0));
    }
    await stable(fixture);
    return fixture;
  }

  afterEach(() => http?.verify());

  it('affiche la liste des filières avec école, domaines et nombre de formations', async () => {
    const fixture = await creer(
      [
        filiere(),
        filiere({ id: 2, nom: 'Génie civil', domaines: ['genie_civil'], ecole: { ...ecole, id: 11, nom: 'EHTP' } }),
      ],
      [ecole],
      { 1: 2, 2: 0 },
    );

    const lignes = (fixture.nativeElement as HTMLElement).querySelectorAll('tbody tr');
    expect(lignes.length).toBe(2);
    expect(texte(fixture)).toContain('Génie informatique');
    expect(texte(fixture)).toContain('ENSIAS');
    expect(texte(fixture)).toContain('Intelligence artificielle');
    expect(texte(fixture)).toContain('Data et Big Data');
    expect(texte(fixture)).toContain('Génie civil');
    expect(texte(fixture)).toContain('EHTP');
    const cellules = lignes[0].querySelectorAll('td');
    expect(cellules[3].textContent?.trim()).toBe('2');
    expect(lignes[1].querySelectorAll('td')[3].textContent?.trim()).toBe('0');
    expect((fixture.nativeElement as HTMLElement).querySelector('a[href="/admin/catalogue/filieres/1"]')).not.toBeNull();
  });

  it('affiche un état vide explicite', async () => {
    const fixture = await creer([]);

    expect(texte(fixture)).toContain('Aucune filière enregistrée');
    expect((fixture.nativeElement as HTMLElement).querySelector('table')).toBeNull();
  });

  it('crée une filière avec ses domaines puis recharge la liste', async () => {
    const fixture = await creer([], [ecole]);
    bouton(fixture, 'Ajouter une filière').click();
    await stable(fixture);

    await saisir(fixture, '#filiere-nom', '  Génie logiciel  ');
    await saisir(fixture, '#filiere-ecole', '10');
    await cocher(fixture, 'dev', true);
    await cocher(fixture, 'ia', true);
    bouton(fixture, 'Créer la filière').click();

    const creation = http.expectOne('/api/catalog/admin/filieres');
    expect(creation.request.method).toBe('POST');
    expect(creation.request.body).toEqual({
      nom: 'Génie logiciel',
      ecoleId: 10,
      domaines: ['dev', 'ia'],
    });
    creation.flush(detail(filiere({ id: 20, nom: 'Génie logiciel', domaines: ['dev', 'ia'] }), 0));
    await stable(fixture);

    http.expectOne((req) => req.url === '/api/catalog/ecoles').flush(page([ecole]));
    http.expectOne((req) => req.url === '/api/catalog/filieres')
      .flush(page([filiere({ id: 20, nom: 'Génie logiciel', domaines: ['dev', 'ia'] })]));
    await stable(fixture);
    http.expectOne('/api/catalog/filieres/20')
      .flush(detail(filiere({ id: 20, nom: 'Génie logiciel', domaines: ['dev', 'ia'] }), 0));
    await stable(fixture);

    expect(texte(fixture)).toContain('Filière créée avec succès.');
    expect(texte(fixture)).toContain('Génie logiciel');
    expect(texte(fixture)).not.toContain('Nouvelle filière');
  });

  it('modifie une filière existante avec un PUT', async () => {
    const fixture = await creer([filiere()]);
    bouton(fixture, 'Modifier').click();
    await stable(fixture);

    const nom = (fixture.nativeElement as HTMLElement).querySelector<HTMLInputElement>('#filiere-nom');
    expect(nom?.value).toBe('Génie informatique');
    expect((fixture.nativeElement as HTMLElement).querySelector<HTMLInputElement>('#domaine-ia')?.checked).toBeTrue();
    await saisir(fixture, '#filiere-nom', 'Génie informatique et IA');
    await cocher(fixture, 'data', false);
    await cocher(fixture, 'dev', true);
    bouton(fixture, 'Enregistrer').click();

    const modification = http.expectOne('/api/catalog/admin/filieres/1');
    expect(modification.request.method).toBe('PUT');
    expect(modification.request.body).toEqual({
      nom: 'Génie informatique et IA',
      ecoleId: 10,
      domaines: ['ia', 'dev'],
    });
    modification.flush(detail(filiere({ nom: 'Génie informatique et IA', domaines: ['ia', 'dev'] })));
    await stable(fixture);

    http.expectOne((req) => req.url === '/api/catalog/ecoles').flush(page([ecole]));
    http.expectOne((req) => req.url === '/api/catalog/filieres')
      .flush(page([filiere({ nom: 'Génie informatique et IA', domaines: ['ia', 'dev'] })]));
    await stable(fixture);
    http.expectOne('/api/catalog/filieres/1')
      .flush(detail(filiere({ nom: 'Génie informatique et IA', domaines: ['ia', 'dev'] })));
    await stable(fixture);

    expect(texte(fixture)).toContain('Filière modifiée avec succès.');
  });

  it('refuse côté client une filière sans nom ou sans domaine', async () => {
    const fixture = await creer([]);
    bouton(fixture, 'Ajouter une filière').click();
    await stable(fixture);

    bouton(fixture, 'Créer la filière').click();
    await stable(fixture);
    expect(texte(fixture)).toContain('Le nom de la filière est obligatoire.');

    await saisir(fixture, '#filiere-nom', 'Génie logiciel');
    await saisir(fixture, '#filiere-ecole', '10');
    bouton(fixture, 'Créer la filière').click();
    await stable(fixture);
    expect(texte(fixture)).toContain('Sélectionnez au moins un domaine.');
    http.expectNone('/api/catalog/admin/filieres');
  });

  it('affiche l’erreur 409 FILIERE_NON_VIDE lors d’une suppression bloquée', async () => {
    const fixture = await creer([filiere()]);
    bouton(fixture, 'Supprimer').click();
    await stable(fixture);

    expect(texte(fixture)).toContain('Supprimer « Génie informatique » ?');
    bouton(fixture, 'Confirmer').click();
    const suppression = http.expectOne('/api/catalog/admin/filieres/1');
    expect(suppression.request.method).toBe('DELETE');
    suppression.flush(
      { code: 'FILIERE_NON_VIDE', detail: 'Impossible de supprimer la filière 1.' },
      { status: 409, statusText: 'Conflict' },
    );
    await stable(fixture);

    expect(texte(fixture)).toContain('elle contient encore des formations');
    expect(texte(fixture)).toContain('Génie informatique');
    http.expectNone((req) => req.url === '/api/catalog/filieres');
  });

  it('supprime une filière sans formation puis recharge la liste', async () => {
    const fixture = await creer([filiere()]);
    bouton(fixture, 'Supprimer').click();
    await stable(fixture);
    bouton(fixture, 'Confirmer').click();

    http.expectOne('/api/catalog/admin/filieres/1')
      .flush(null, { status: 204, statusText: 'No Content' });
    await stable(fixture);

    http.expectOne((req) => req.url === '/api/catalog/ecoles').flush(page([ecole]));
    http.expectOne((req) => req.url === '/api/catalog/filieres').flush(page([]));
    await stable(fixture);

    expect(texte(fixture)).toContain('Filière « Génie informatique » supprimée.');
    expect(texte(fixture)).toContain('Aucune filière enregistrée');
  });

  it('affiche une erreur de chargement et permet de réessayer', async () => {
    TestBed.configureTestingModule({
      imports: [AdminFilieresComponent],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    http = TestBed.inject(HttpTestingController);
    const fixture = TestBed.createComponent(AdminFilieresComponent);
    fixture.detectChanges();

    expect(texte(fixture)).toContain('Chargement des filières');
    http.expectOne((req) => req.url === '/api/catalog/ecoles').flush(page([ecole]));
    http.expectOne((req) => req.url === '/api/catalog/filieres')
      .flush({}, { status: 500, statusText: 'Server Error' });
    await stable(fixture);

    expect(texte(fixture)).toContain('Impossible de charger les filières.');
    bouton(fixture, 'Réessayer').click();
    http.expectOne((req) => req.url === '/api/catalog/ecoles').flush(page([ecole]));
    http.expectOne((req) => req.url === '/api/catalog/filieres').flush(page([filiere()]));
    await stable(fixture);
    http.expectOne('/api/catalog/filieres/1').flush(detail(filiere(), 1));
    await stable(fixture);

    expect(texte(fixture)).toContain('Génie informatique');
  });

  it('affiche un tiret quand le nombre de formations n’a pas pu être chargé', async () => {
    TestBed.configureTestingModule({
      imports: [AdminFilieresComponent],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    http = TestBed.inject(HttpTestingController);
    const fixture = TestBed.createComponent(AdminFilieresComponent);
    fixture.detectChanges();
    http.expectOne((req) => req.url === '/api/catalog/ecoles').flush(page([ecole]));
    http.expectOne((req) => req.url === '/api/catalog/filieres').flush(page([filiere()]));
    await stable(fixture);
    http.expectOne('/api/catalog/filieres/1').flush({}, { status: 500, statusText: 'Server Error' });
    await stable(fixture);

    const cellules = (fixture.nativeElement as HTMLElement).querySelectorAll('tbody tr td');
    expect(cellules[3].textContent?.trim()).toBe('—');
  });
});
