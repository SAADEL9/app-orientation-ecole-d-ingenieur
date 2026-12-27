import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, provideRouter } from '@angular/router';
import { AdminFiliereDetailComponent } from './admin-filiere-detail.component';
import { FiliereAdminDetail, FormationAdmin } from './admin-catalogue.service';
import { createActivatedRouteStub } from '../catalog/catalog-testing';

describe('AdminFiliereDetailComponent', () => {
  let http: HttpTestingController;

  function formation(overrides: Partial<FormationAdmin> = {}): FormationAdmin {
    return {
      id: 3,
      nom: 'Cycle ingénieur',
      niveau: 'Cycle ingénieur',
      duree: 5,
      description: 'Formation d’ingénieur',
      critere: null,
      alternance: false,
      ...overrides,
    };
  }

  function detail(formations: FormationAdmin[] = [formation()]): FiliereAdminDetail {
    return {
      id: 1,
      nom: 'Génie informatique',
      ecole: {
        id: 10,
        nom: 'ENSIAS',
        statut: 'PUBLIC',
        ville: 'Rabat',
        typeConcours: 'Concours',
        fraisScolaire: 0,
      },
      domaines: ['ia', 'data'],
      formations,
    };
  }

  function texte(fixture: ComponentFixture<AdminFiliereDetailComponent>): string {
    return ((fixture.nativeElement as HTMLElement).textContent ?? '').replace(/[\u00a0\u202f]/g, ' ');
  }

  function boutonExact(fixture: ComponentFixture<AdminFiliereDetailComponent>, label: string): HTMLButtonElement {
    const button = Array.from((fixture.nativeElement as HTMLElement).querySelectorAll('button'))
      .find((candidat) => candidat.textContent?.trim() === label);
    expect(button).withContext(label).toBeDefined();
    return button as HTMLButtonElement;
  }

  function boutonAria(fixture: ComponentFixture<AdminFiliereDetailComponent>, label: string): HTMLButtonElement {
    const button = (fixture.nativeElement as HTMLElement)
      .querySelector(`button[aria-label="${label}"]`) as HTMLButtonElement | null;
    expect(button).withContext(label).not.toBeNull();
    return button as HTMLButtonElement;
  }

  async function stable(fixture: ComponentFixture<AdminFiliereDetailComponent>): Promise<void> {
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
    fixture: ComponentFixture<AdminFiliereDetailComponent>,
    selecteur: string,
    valeur: string,
  ): Promise<void> {
    const champ = (fixture.nativeElement as HTMLElement).querySelector(selecteur) as
      | HTMLInputElement
      | HTMLTextAreaElement;
    expect(champ).withContext(selecteur).not.toBeNull();
    champ.value = valeur;
    champ.dispatchEvent(new Event('input'));
    champ.dispatchEvent(new Event('change'));
    fixture.detectChanges();
    await stable(fixture);
  }

  async function cocher(
    fixture: ComponentFixture<AdminFiliereDetailComponent>,
    selecteur: string,
    coche: boolean,
  ): Promise<void> {
    const champ = (fixture.nativeElement as HTMLElement).querySelector(selecteur) as HTMLInputElement;
    expect(champ).withContext(selecteur).not.toBeNull();
    champ.checked = coche;
    champ.dispatchEvent(new Event('change'));
    fixture.detectChanges();
    await stable(fixture);
  }

  async function creer(formations: FormationAdmin[] = [formation()]): Promise<ComponentFixture<AdminFiliereDetailComponent>> {
    const route = createActivatedRouteStub({ params: { id: '1' } });
    TestBed.configureTestingModule({
      imports: [AdminFiliereDetailComponent],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        { provide: ActivatedRoute, useValue: route },
      ],
    });
    http = TestBed.inject(HttpTestingController);
    const fixture = TestBed.createComponent(AdminFiliereDetailComponent);
    fixture.detectChanges();
    const requete = http.expectOne('/api/catalog/filieres/1');
    expect(requete.request.method).toBe('GET');
    requete.flush(detail(formations));
    await stable(fixture);
    return fixture;
  }

  async function recharger(fixture: ComponentFixture<AdminFiliereDetailComponent>, formations: FormationAdmin[]): Promise<void> {
    await stable(fixture);
    http.expectOne('/api/catalog/filieres/1').flush(detail(formations));
    await stable(fixture);
  }

  afterEach(() => http?.verify());

  it('affiche la filière, ses formations et leurs critères', async () => {
    const fixture = await creer([
      formation({
        id: 3,
        nom: 'Cycle ingénieur',
        alternance: true,
        critere: { moyenneMin: 13.5, matieresCle: ['Mathématiques', 'Physique'] },
      }),
      formation({ id: 4, nom: 'Cycle préparatoire', duree: 2, niveau: 'Cycle préparatoire', description: null }),
    ]);

    expect(texte(fixture)).toContain('Génie informatique');
    expect(texte(fixture)).toContain('ENSIAS — Rabat');
    expect(texte(fixture)).toContain('Intelligence artificielle');
    expect(texte(fixture)).toContain('Data et Big Data');
    expect(texte(fixture)).toContain('Cycle ingénieur');
    expect(texte(fixture)).toContain('Alternance');
    expect(texte(fixture)).toContain('moyenne minimale 13.5/20');
    expect(texte(fixture)).toContain('Mathématiques, Physique');
    expect(texte(fixture)).toContain("Aucun critère d'admission défini.");
    expect(texte(fixture)).toContain('Définir le critère');
    expect(texte(fixture)).toContain('Cycle préparatoire');
    expect(texte(fixture)).toContain('2 an(s)');
  });

  it('affiche un état vide quand la filière n’a aucune formation', async () => {
    const fixture = await creer([]);

    expect(texte(fixture)).toContain('Aucune formation enregistrée');
    expect((fixture.nativeElement as HTMLElement).querySelector('.formation')).toBeNull();
  });

  it('crée une formation dans la filière puis recharge le détail', async () => {
    const fixture = await creer([]);
    boutonExact(fixture, 'Ajouter une formation').click();
    await stable(fixture);

    await saisir(fixture, '#formation-nom', '  Cycle préparatoire  ');
    await saisir(fixture, '#formation-niveau', 'Cycle préparatoire');
    await saisir(fixture, '#formation-duree', '2');
    await saisir(fixture, '#formation-description', '  Tronc commun scientifique  ');
    await cocher(fixture, '#formation-alternance', true);
    boutonExact(fixture, 'Créer la formation').click();

    const creation = http.expectOne('/api/catalog/admin/filieres/1/formations');
    expect(creation.request.method).toBe('POST');
    expect(creation.request.body).toEqual({
      nom: 'Cycle préparatoire',
      niveau: 'Cycle préparatoire',
      duree: 2,
      description: 'Tronc commun scientifique',
      alternance: true,
    });
    creation.flush(formation({ id: 9, nom: 'Cycle préparatoire', alternance: true }));
    await recharger(fixture, [formation({ id: 9, nom: 'Cycle préparatoire', alternance: true })]);

    expect(texte(fixture)).toContain('Formation créée avec succès.');
    expect(texte(fixture)).toContain('Cycle préparatoire');
    expect((fixture.nativeElement as HTMLElement).querySelector('#formation-nom')).toBeNull();
  });

  it('modifie une formation existante avec un PUT', async () => {
    const fixture = await creer([formation()]);
    boutonExact(fixture, 'Modifier').click();
    await stable(fixture);

    expect((fixture.nativeElement as HTMLElement).querySelector<HTMLInputElement>('#formation-nom')?.value)
      .toBe('Cycle ingénieur');
    expect((fixture.nativeElement as HTMLElement).querySelector<HTMLInputElement>('#formation-duree')?.value)
      .toBe('5');
    await saisir(fixture, '#formation-nom', 'Cycle ingénieur en alternance');
    await saisir(fixture, '#formation-description', '');
    await cocher(fixture, '#formation-alternance', true);
    boutonExact(fixture, 'Enregistrer').click();

    const modification = http.expectOne('/api/catalog/admin/formations/3');
    expect(modification.request.method).toBe('PUT');
    expect(modification.request.body).toEqual({
      nom: 'Cycle ingénieur en alternance',
      niveau: 'Cycle ingénieur',
      duree: 5,
      description: null,
      alternance: true,
    });
    modification.flush(formation({ nom: 'Cycle ingénieur en alternance', alternance: true }));
    await recharger(fixture, [formation({ nom: 'Cycle ingénieur en alternance', alternance: true })]);

    expect(texte(fixture)).toContain('Formation modifiée avec succès.');
    expect(texte(fixture)).toContain('Cycle ingénieur en alternance');
  });

  it('refuse côté client une formation sans nom ou avec une durée invalide', async () => {
    const fixture = await creer([]);
    boutonExact(fixture, 'Ajouter une formation').click();
    await stable(fixture);

    boutonExact(fixture, 'Créer la formation').click();
    await stable(fixture);
    expect(texte(fixture)).toContain('Le nom de la formation est obligatoire.');

    await saisir(fixture, '#formation-nom', 'Cycle préparatoire');
    await saisir(fixture, '#formation-duree', '0');
    boutonExact(fixture, 'Créer la formation').click();
    await stable(fixture);
    expect(texte(fixture)).toContain('La durée doit être un nombre entier strictement positif.');
    http.expectNone('/api/catalog/admin/filieres/1/formations');
  });

  it('supprime une formation après confirmation puis recharge le détail', async () => {
    const fixture = await creer([formation()]);
    boutonExact(fixture, 'Supprimer').click();
    await stable(fixture);
    expect(texte(fixture)).toContain('Supprimer « Cycle ingénieur » ?');
    boutonExact(fixture, 'Confirmer').click();

    const suppression = http.expectOne('/api/catalog/admin/formations/3');
    expect(suppression.request.method).toBe('DELETE');
    suppression.flush(null, { status: 204, statusText: 'No Content' });
    await recharger(fixture, []);

    expect(texte(fixture)).toContain('Formation « Cycle ingénieur » supprimée.');
    expect(texte(fixture)).toContain('Aucune formation enregistrée');
  });

  it('enregistre un critère d’admission avec suggestions, ajout et retrait de matières', async () => {
    const fixture = await creer([formation({ critere: null })]);
    boutonExact(fixture, 'Définir le critère').click();
    await stable(fixture);

    boutonExact(fixture, 'Mathématiques').click();
    await stable(fixture);
    await saisir(fixture, '#critere-matiere-3', 'Physique');
    boutonExact(fixture, 'Ajouter').click();
    await stable(fixture);
    await saisir(fixture, '#critere-matiere-3', 'Chimie');
    boutonExact(fixture, 'Ajouter').click();
    await stable(fixture);
    boutonAria(fixture, 'Retirer Mathématiques').click();
    await stable(fixture);
    await saisir(fixture, '#critere-moyenne-3', '13.5');
    boutonExact(fixture, 'Enregistrer le critère').click();

    const enregistrement = http.expectOne('/api/catalog/admin/formations/3/critere-admission');
    expect(enregistrement.request.method).toBe('PUT');
    expect(enregistrement.request.body).toEqual({
      moyenneMin: 13.5,
      matieresCle: ['Physique', 'Chimie'],
    });
    enregistrement.flush({ moyenneMin: 13.5, matieresCle: ['Physique', 'Chimie'] });
    await recharger(fixture, [
      formation({ critere: { moyenneMin: 13.5, matieresCle: ['Physique', 'Chimie'] } }),
    ]);

    expect(texte(fixture)).toContain("Critère d'admission enregistré.");
    expect(texte(fixture)).toContain('moyenne minimale 13.5/20');
    expect(texte(fixture)).toContain('Physique, Chimie');
  });

  it('préremplit le critère existant et rejette une moyenne hors bornes', async () => {
    const fixture = await creer([
      formation({ critere: { moyenneMin: 12, matieresCle: ['Mathématiques'] } }),
    ]);
    boutonExact(fixture, 'Modifier le critère').click();
    await stable(fixture);

    expect((fixture.nativeElement as HTMLElement).querySelector<HTMLInputElement>('#critere-moyenne-3')?.value)
      .toBe('12');
    expect(texte(fixture)).toContain('Mathématiques');
    await saisir(fixture, '#critere-moyenne-3', '25');
    boutonExact(fixture, 'Enregistrer le critère').click();
    await stable(fixture);

    expect(texte(fixture)).toContain('La moyenne minimale doit être comprise entre 0 et 20.');
    http.expectNone('/api/catalog/admin/formations/3/critere-admission');

    await saisir(fixture, '#critere-matiere-3', '   ');
    boutonExact(fixture, 'Ajouter').click();
    await stable(fixture);
    expect(texte(fixture)).toContain('La matière clé ne peut pas être vide.');
  });

  it('supprime le critère d’admission puis recharge le détail', async () => {
    const fixture = await creer([
      formation({ critere: { moyenneMin: 12, matieresCle: ['Mathématiques'] } }),
    ]);
    boutonExact(fixture, 'Supprimer le critère').click();
    await stable(fixture);
    boutonExact(fixture, 'Confirmer').click();

    const suppression = http.expectOne('/api/catalog/admin/formations/3/critere-admission');
    expect(suppression.request.method).toBe('DELETE');
    suppression.flush(null, { status: 204, statusText: 'No Content' });
    await recharger(fixture, [formation({ critere: null })]);

    expect(texte(fixture)).toContain("Critère d'admission supprimé.");
    expect(texte(fixture)).toContain("Aucun critère d'admission défini.");
  });

  it('affiche l’erreur 404 CRITERE_INTROUVABLE sans recharger', async () => {
    const fixture = await creer([
      formation({ critere: { moyenneMin: 12, matieresCle: [] } }),
    ]);
    boutonExact(fixture, 'Supprimer le critère').click();
    await stable(fixture);
    boutonExact(fixture, 'Confirmer').click();

    http.expectOne('/api/catalog/admin/formations/3/critere-admission').flush(
      { code: 'CRITERE_INTROUVABLE', detail: 'Aucun critère pour la formation 3.' },
      { status: 404, statusText: 'Not Found' },
    );
    await stable(fixture);

    expect(texte(fixture)).toContain("Cette formation n'a pas de critère d'admission à supprimer.");
    http.expectNone('/api/catalog/filieres/1');
  });

  it('affiche une erreur de chargement et permet de réessayer', async () => {
    TestBed.configureTestingModule({
      imports: [AdminFiliereDetailComponent],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        { provide: ActivatedRoute, useValue: createActivatedRouteStub({ params: { id: '1' } }) },
      ],
    });
    http = TestBed.inject(HttpTestingController);
    const fixture = TestBed.createComponent(AdminFiliereDetailComponent);
    fixture.detectChanges();

    expect(texte(fixture)).toContain('Chargement de la filière');
    http.expectOne('/api/catalog/filieres/1').flush({}, { status: 500, statusText: 'Server Error' });
    await stable(fixture);

    expect(texte(fixture)).toContain('Impossible de charger la filière.');
    boutonExact(fixture, 'Réessayer').click();
    http.expectOne('/api/catalog/filieres/1').flush(detail([formation()]));
    await stable(fixture);

    expect(texte(fixture)).toContain('Cycle ingénieur');
  });

  it('affiche le message serveur quand la filière est introuvable', async () => {
    TestBed.configureTestingModule({
      imports: [AdminFiliereDetailComponent],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        { provide: ActivatedRoute, useValue: createActivatedRouteStub({ params: { id: '999' } }) },
      ],
    });
    http = TestBed.inject(HttpTestingController);
    const fixture = TestBed.createComponent(AdminFiliereDetailComponent);
    fixture.detectChanges();
    http.expectOne('/api/catalog/filieres/999').flush(
      { code: 'RESSOURCE_INTROUVABLE', detail: 'Filière 999 introuvable.' },
      { status: 404, statusText: 'Not Found' },
    );
    await stable(fixture);

    expect(texte(fixture)).toContain('Filière 999 introuvable.');
  });
});
