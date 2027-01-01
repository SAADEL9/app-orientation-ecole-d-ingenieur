import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { AdminEcolesComponent } from './admin-ecoles.component';
import { EcoleAdmin } from './admin-catalogue.service';

describe('AdminEcolesComponent', () => {
  let http: HttpTestingController;

  function ecole(overrides: Partial<EcoleAdmin> = {}): EcoleAdmin {
    return {
      id: 1,
      nom: 'ENSIAS',
      statut: 'PUBLIC',
      ville: 'Rabat',
      typeConcours: 'Concours',
      fraisScolaire: 12000,
      ...overrides,
    };
  }

  function page(content: EcoleAdmin[]) {
    return {
      content,
      totalElements: content.length,
      totalPages: 1,
      number: 0,
      size: 100,
    };
  }

  function texte(fixture: ComponentFixture<AdminEcolesComponent>): string {
    return ((fixture.nativeElement as HTMLElement).textContent ?? '').replace(/[\u00a0\u202f]/g, ' ');
  }

  function bouton(fixture: ComponentFixture<AdminEcolesComponent>, label: string): HTMLButtonElement {
    const button = Array.from((fixture.nativeElement as HTMLElement).querySelectorAll('button'))
      .find((candidat) => candidat.textContent?.trim().includes(label));
    expect(button).withContext(label).toBeDefined();
    return button as HTMLButtonElement;
  }

  async function stable(fixture: ComponentFixture<AdminEcolesComponent>): Promise<void> {
    await fixture.whenStable();
    fixture.detectChanges();
  }

  async function saisir(
    fixture: ComponentFixture<AdminEcolesComponent>,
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

  async function creer(ecoles: EcoleAdmin[] = [ecole()]): Promise<ComponentFixture<AdminEcolesComponent>> {
    TestBed.configureTestingModule({
      imports: [AdminEcolesComponent],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
    const fixture = TestBed.createComponent(AdminEcolesComponent);
    fixture.detectChanges();
    const requete = http.expectOne((req) => req.url === '/api/catalog/ecoles');
    expect(requete.request.params.get('size')).toBe('100');
    requete.flush(page(ecoles));
    await stable(fixture);
    return fixture;
  }

  afterEach(() => http?.verify());

  it('affiche la liste des écoles chargée avec size=100', async () => {
    const fixture = await creer([
      ecole(),
      ecole({ id: 2, nom: 'EMSI', statut: 'PRIVE', ville: 'Casablanca', typeConcours: null, fraisScolaire: 45000 }),
    ]);

    const lignes = (fixture.nativeElement as HTMLElement).querySelectorAll('tbody tr');
    expect(lignes.length).toBe(2);
    expect(texte(fixture)).toContain('ENSIAS');
    expect(texte(fixture)).toContain('Public');
    expect(texte(fixture)).toContain('EMSI');
    expect(texte(fixture)).toContain('Privé');
    expect(texte(fixture)).toContain('45 000 DH');
    expect(texte(fixture)).toContain('—');
  });

  it('affiche un état vide explicite', async () => {
    const fixture = await creer([]);

    expect(texte(fixture)).toContain('Aucune école enregistrée');
    expect((fixture.nativeElement as HTMLElement).querySelector('table')).toBeNull();
  });

  it('crée une école puis recharge la liste', async () => {
    const fixture = await creer([]);
    bouton(fixture, 'Ajouter une école').click();
    await stable(fixture);

    await saisir(fixture, '#ecole-nom', '  ENSA  ');
    await saisir(fixture, '#ecole-statut', 'PUBLIC');
    await saisir(fixture, '#ecole-ville', 'Rabat');
    await saisir(fixture, '#ecole-concours', 'Concours');
    await saisir(fixture, '#ecole-frais', '0');
    bouton(fixture, "Créer l'école").click();

    const creation = http.expectOne('/api/catalog/admin/ecoles');
    expect(creation.request.method).toBe('POST');
    expect(creation.request.body).toEqual({
      nom: 'ENSA',
      statut: 'PUBLIC',
      ville: 'Rabat',
      typeConcours: 'Concours',
      fraisScolaire: 0,
    });
    creation.flush({ ...ecole({ id: 10, nom: 'ENSA', fraisScolaire: 0 }), filieres: [] });
    await stable(fixture);

    const rechargement = http.expectOne((req) => req.url === '/api/catalog/ecoles');
    rechargement.flush(page([ecole({ id: 10, nom: 'ENSA', fraisScolaire: 0 })]));
    await stable(fixture);

    expect(texte(fixture)).toContain('École créée avec succès.');
    expect(texte(fixture)).toContain('ENSA');
    expect(texte(fixture)).not.toContain('Nouvelle école');
  });

  it('modifie une école existante avec un PUT', async () => {
    const fixture = await creer([ecole()]);
    bouton(fixture, 'Modifier').click();
    await stable(fixture);

    expect((fixture.nativeElement as HTMLElement).querySelector<HTMLInputElement>('#ecole-nom')?.value)
      .toBe('ENSIAS');
    await saisir(fixture, '#ecole-nom', 'ENSIAS Rabat');
    await saisir(fixture, '#ecole-concours', '');
    bouton(fixture, 'Enregistrer').click();

    const modification = http.expectOne('/api/catalog/admin/ecoles/1');
    expect(modification.request.method).toBe('PUT');
    expect(modification.request.body).toEqual({
      nom: 'ENSIAS Rabat',
      statut: 'PUBLIC',
      ville: 'Rabat',
      typeConcours: null,
      fraisScolaire: 12000,
    });
    modification.flush({ ...ecole({ nom: 'ENSIAS Rabat', typeConcours: null }), filieres: [] });
    await stable(fixture);

    http.expectOne((req) => req.url === '/api/catalog/ecoles')
      .flush(page([ecole({ nom: 'ENSIAS Rabat', typeConcours: null })]));
    await stable(fixture);

    expect(texte(fixture)).toContain('École modifiée avec succès.');
    expect(texte(fixture)).toContain('ENSIAS Rabat');
  });

  it('refuse côté client un formulaire vide sans appeler l’API', async () => {
    const fixture = await creer([]);
    bouton(fixture, 'Ajouter une école').click();
    await stable(fixture);

    bouton(fixture, "Créer l'école").click();
    await stable(fixture);

    expect(texte(fixture)).toContain("Le nom de l'école est obligatoire.");
    http.expectNone('/api/catalog/admin/ecoles');
  });

  it('affiche l’erreur 409 ECOLE_NON_VIDE lors d’une suppression bloquée', async () => {
    const fixture = await creer([ecole()]);
    bouton(fixture, 'Supprimer').click();
    await stable(fixture);

    expect(texte(fixture)).toContain('Supprimer « ENSIAS » ?');
    bouton(fixture, 'Confirmer').click();
    const suppression = http.expectOne('/api/catalog/admin/ecoles/1');
    expect(suppression.request.method).toBe('DELETE');
    suppression.flush(
      { code: 'ECOLE_NON_VIDE', detail: 'Impossible de supprimer l’école 1.' },
      { status: 409, statusText: 'Conflict' },
    );
    await stable(fixture);

    expect(texte(fixture)).toContain('elle contient encore des filières');
    expect(texte(fixture)).toContain('ENSIAS');
    http.expectNone((req) => req.url === '/api/catalog/ecoles');
  });

  it('supprime une école sans filière puis recharge la liste', async () => {
    const fixture = await creer([ecole()]);
    bouton(fixture, 'Supprimer').click();
    await stable(fixture);
    bouton(fixture, 'Confirmer').click();

    http.expectOne('/api/catalog/admin/ecoles/1')
      .flush(null, { status: 204, statusText: 'No Content' });
    await stable(fixture);

    http.expectOne((req) => req.url === '/api/catalog/ecoles').flush(page([]));
    await stable(fixture);

    expect(texte(fixture)).toContain('École « ENSIAS » supprimée.');
    expect(texte(fixture)).toContain('Aucune école enregistrée');
  });

  it('affiche une erreur de chargement et permet de réessayer', async () => {
    TestBed.configureTestingModule({
      imports: [AdminEcolesComponent],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
    const fixture = TestBed.createComponent(AdminEcolesComponent);
    fixture.detectChanges();

    expect(texte(fixture)).toContain('Chargement des écoles');
    http.expectOne((req) => req.url === '/api/catalog/ecoles')
      .flush({}, { status: 500, statusText: 'Server Error' });
    await stable(fixture);

    expect(texte(fixture)).toContain('Impossible de charger les écoles.');
    bouton(fixture, 'Réessayer').click();
    http.expectOne((req) => req.url === '/api/catalog/ecoles').flush(page([ecole()]));
    await stable(fixture);

    expect(texte(fixture)).toContain('ENSIAS');
  });
});
