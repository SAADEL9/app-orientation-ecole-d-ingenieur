import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed, fakeAsync, tick } from '@angular/core/testing';
import { AuthService, User } from '../auth/auth.service';
import { AdminUtilisateursComponent } from './admin-utilisateurs.component';
import { Page } from './admin.models';

describe('AdminUtilisateursComponent', () => {
  let http: HttpTestingController;

  function utilisateur(overrides: Partial<User> = {}): User {
    return {
      id: 'u1',
      email: 'alice@example.com',
      name: 'Alice',
      role: 'STUDENT',
      actif: true,
      provider: 'LOCAL',
      createdAt: '2026-01-02T10:15:30Z',
      ...overrides,
    };
  }

  function page(content: User[], options: Partial<Page<User>> = {}): Page<User> {
    return {
      content,
      totalElements: content.length,
      totalPages: 1,
      number: 0,
      size: 10,
      ...options,
    };
  }

  function element(fixture: ComponentFixture<AdminUtilisateursComponent>): HTMLElement {
    return fixture.nativeElement as HTMLElement;
  }

  function texte(fixture: ComponentFixture<AdminUtilisateursComponent>): string {
    return (element(fixture).textContent ?? '').replace(/[\u00a0\u202f]/g, ' ');
  }

  function bouton(fixture: ComponentFixture<AdminUtilisateursComponent>, label: string): HTMLButtonElement {
    const button = Array.from(element(fixture).querySelectorAll('button'))
      .find((candidat) => candidat.textContent?.trim().includes(label));
    expect(button).withContext(label).toBeDefined();
    return button as HTMLButtonElement;
  }

  async function stable(fixture: ComponentFixture<AdminUtilisateursComponent>): Promise<void> {
    for (let i = 0; i < 5; i++) {
      await Promise.resolve();
    }
    await fixture.whenStable();
    fixture.detectChanges();
  }

  function configurer(courant?: User): void {
    TestBed.configureTestingModule({
      imports: [AdminUtilisateursComponent],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
    if (courant) {
      (TestBed.inject(AuthService) as unknown as { utilisateur: User | null }).utilisateur = courant;
    }
  }

  async function creer(
    contenu: User[] = [utilisateur()],
    options: { page?: Partial<Page<User>>; courant?: User } = {},
  ): Promise<ComponentFixture<AdminUtilisateursComponent>> {
    configurer(options.courant);
    const fixture = TestBed.createComponent(AdminUtilisateursComponent);
    fixture.detectChanges();
    const requete = http.expectOne((req) => req.url === '/api/auth/users');
    expect(requete.request.params.get('page')).toBe('0');
    expect(requete.request.params.get('size')).toBe('10');
    requete.flush(page(contenu, options.page));
    await stable(fixture);
    return fixture;
  }

  async function choisirRole(
    fixture: ComponentFixture<AdminUtilisateursComponent>,
    role: string,
  ): Promise<void> {
    const select = element(fixture).querySelector<HTMLSelectElement>('.role-select');
    expect(select).not.toBeNull();
    select!.value = role;
    select!.dispatchEvent(new Event('change'));
    fixture.detectChanges();
    await stable(fixture);
  }

  afterEach(() => http?.verify());

  it('charge et affiche les utilisateurs avec tous les champs et aria-live', async () => {
    const fixture = await creer(
      [
        utilisateur(),
        utilisateur({
          id: 'u2',
          name: 'Bob',
          email: 'bob@example.com',
          role: 'ADMIN',
          actif: false,
          provider: 'GOOGLE',
        }),
      ],
      { page: { totalPages: 2, totalElements: 12 } },
    );

    const lignes = element(fixture).querySelectorAll('tbody tr');
    expect(lignes.length).toBe(2);
    expect(texte(fixture)).toContain('Alice');
    expect(texte(fixture)).toContain('alice@example.com');
    expect(texte(fixture)).toContain('Local');
    expect(texte(fixture)).toContain('Étudiant');
    expect(texte(fixture)).toContain('Actif');
    expect(texte(fixture)).toContain('02/01/2026');
    expect(texte(fixture)).toContain('Bob');
    expect(texte(fixture)).toContain('Google');
    expect(texte(fixture)).toContain('Admin');
    expect(texte(fixture)).toContain('Inactif');
    expect(texte(fixture)).toContain('Page 1 / 2');
    expect(texte(fixture)).toContain('12 utilisateurs');
    expect(element(fixture).querySelector('.succes')?.getAttribute('aria-live')).toBe('polite');
    expect(element(fixture).querySelector('.erreur')?.getAttribute('aria-live')).toBe('assertive');
    expect(bouton(fixture, 'Précédent').disabled).toBeTrue();
    expect(bouton(fixture, 'Suivant').disabled).toBeFalse();
  });

  it('affiche un état vide explicite', async () => {
    const fixture = await creer([]);

    expect(texte(fixture)).toContain('Aucun utilisateur trouvé.');
    expect(element(fixture).querySelector('table')).toBeNull();
  });

  it('pagine avec les boutons Précédent et Suivant en conservant les filtres', async () => {
    const fixture = await creer([utilisateur()], { page: { totalPages: 2, totalElements: 11 } });

    bouton(fixture, 'Suivant').click();
    const pageSuivante = http.expectOne((req) => req.url === '/api/auth/users');
    expect(pageSuivante.request.params.get('page')).toBe('1');
    expect(pageSuivante.request.params.get('size')).toBe('10');
    pageSuivante.flush(
      page([utilisateur({ id: 'u11', name: 'Zoé' })], { number: 1, totalPages: 2, totalElements: 11 }),
    );
    await stable(fixture);

    expect(texte(fixture)).toContain('Page 2 / 2');
    expect(texte(fixture)).toContain('Zoé');
    expect(bouton(fixture, 'Suivant').disabled).toBeTrue();
    expect(bouton(fixture, 'Précédent').disabled).toBeFalse();

    bouton(fixture, 'Précédent').click();
    const retour = http.expectOne((req) => req.url === '/api/auth/users');
    expect(retour.request.params.get('page')).toBe('0');
    retour.flush(page([utilisateur()], { totalPages: 2, totalElements: 11 }));
    await stable(fixture);

    expect(texte(fixture)).toContain('Page 1 / 2');
  });

  it('applique le filtre de rôle et revient à la page 0', async () => {
    const fixture = await creer([utilisateur()], { page: { totalPages: 2, totalElements: 11 } });

    bouton(fixture, 'Suivant').click();
    http.expectOne((req) => req.url === '/api/auth/users')
      .flush(page([utilisateur()], { number: 1, totalPages: 2, totalElements: 11 }));
    await stable(fixture);

    const filtre = element(fixture).querySelector<HTMLSelectElement>('#users-role');
    expect(filtre).not.toBeNull();
    filtre!.value = 'ADMIN';
    filtre!.dispatchEvent(new Event('change'));
    fixture.detectChanges();

    const requete = http.expectOne((req) => req.url === '/api/auth/users');
    expect(requete.request.params.get('role')).toBe('ADMIN');
    expect(requete.request.params.get('page')).toBe('0');
    requete.flush(page([utilisateur({ id: 'u2', name: 'Bob', role: 'ADMIN', provider: 'GOOGLE' })], { totalElements: 1 }));
    await stable(fixture);

    expect(element(fixture).querySelectorAll('tbody tr').length).toBe(1);
    expect(texte(fixture)).toContain('Bob');
    expect(texte(fixture)).toContain('Page 1 / 1');

    filtre!.value = '';
    filtre!.dispatchEvent(new Event('change'));
    fixture.detectChanges();

    const sansFiltre = http.expectOne((req) => req.url === '/api/auth/users');
    expect(sansFiltre.request.params.has('role')).toBeFalse();
    sansFiltre.flush(page([utilisateur()]));
    await stable(fixture);
  });

  it('déclenche la recherche après 300 ms et annule la requête précédente', fakeAsync(() => {
    configurer();
    const fixture = TestBed.createComponent(AdminUtilisateursComponent);
    fixture.detectChanges();
    http.expectOne((req) => req.url === '/api/auth/users').flush(page([utilisateur()]));
    fixture.detectChanges();

    const recherche = element(fixture).querySelector<HTMLInputElement>('#users-recherche');
    expect(recherche).not.toBeNull();

    recherche!.value = 'ali';
    recherche!.dispatchEvent(new Event('input'));
    tick(299);
    http.expectNone((req) => req.url === '/api/auth/users');
    tick(1);
    const premiere = http.expectOne(
      (req) => req.url === '/api/auth/users' && req.params.get('recherche') === 'ali',
    );

    recherche!.value = 'alice';
    recherche!.dispatchEvent(new Event('input'));
    tick(299);
    http.expectNone((req) => req.url === '/api/auth/users' && req.params.get('recherche') === 'alice');
    tick(1);
    const seconde = http.expectOne(
      (req) => req.url === '/api/auth/users' && req.params.get('recherche') === 'alice',
    );
    expect(premiere.cancelled).toBeTrue();
    expect(seconde.request.params.get('page')).toBe('0');
    seconde.flush(page([utilisateur()]));
    fixture.detectChanges();

    expect(texte(fixture)).toContain('Alice');
  }));

  it('change un rôle après confirmation puis recharge la liste', async () => {
    const fixture = await creer([utilisateur()]);

    await choisirRole(fixture, 'ADMIN');
    expect(texte(fixture)).toContain('Passer Alice en Admin ?');
    http.expectNone((req) => req.url === '/api/auth/users/u1/role');

    bouton(fixture, 'Annuler').click();
    await stable(fixture);
    expect(texte(fixture)).not.toContain('Passer Alice en Admin ?');
    expect(element(fixture).querySelector<HTMLSelectElement>('.role-select')?.value).toBe('STUDENT');

    await choisirRole(fixture, 'ADMIN');
    bouton(fixture, 'Confirmer').click();
    const requete = http.expectOne('/api/auth/users/u1/role');
    expect(requete.request.method).toBe('PATCH');
    expect(requete.request.body).toEqual({ role: 'ADMIN' });
    requete.flush(utilisateur({ role: 'ADMIN' }));
    await stable(fixture);

    http.expectOne((req) => req.url === '/api/auth/users')
      .flush(page([utilisateur({ role: 'ADMIN' })]));
    await stable(fixture);

    expect(texte(fixture)).toContain('Rôle de Alice : Admin.');
    expect(texte(fixture)).toContain('Admin');
  });

  it('affiche le message serveur AUTO_MODIFICATION_INTERDITE sans recharger la liste', async () => {
    const fixture = await creer([utilisateur()]);

    await choisirRole(fixture, 'ADMIN');
    bouton(fixture, 'Confirmer').click();
    http.expectOne('/api/auth/users/u1/role').flush(
      { code: 'AUTO_MODIFICATION_INTERDITE', detail: 'Auto-modification interdite.' },
      { status: 400, statusText: 'Bad Request' },
    );
    await stable(fixture);

    expect(texte(fixture)).toContain('Vous ne pouvez pas modifier votre propre rôle');
    http.expectNone((req) => req.url === '/api/auth/users');
  });

  it('désactive puis réactive un compte après confirmation', async () => {
    const fixture = await creer([utilisateur()]);

    bouton(fixture, 'Désactiver').click();
    await stable(fixture);
    expect(texte(fixture)).toContain('Désactiver le compte de Alice ?');
    http.expectNone((req) => req.url === '/api/auth/users/u1/statut');

    bouton(fixture, 'Confirmer').click();
    const desactivation = http.expectOne('/api/auth/users/u1/statut');
    expect(desactivation.request.method).toBe('PATCH');
    expect(desactivation.request.body).toEqual({ actif: false });
    desactivation.flush(utilisateur({ actif: false }));
    await stable(fixture);

    http.expectOne((req) => req.url === '/api/auth/users')
      .flush(page([utilisateur({ actif: false })]));
    await stable(fixture);

    expect(texte(fixture)).toContain('Compte de Alice désactivé.');
    expect(texte(fixture)).toContain('Inactif');

    bouton(fixture, 'Activer').click();
    await stable(fixture);
    expect(texte(fixture)).toContain('Activer le compte de Alice ?');
    bouton(fixture, 'Confirmer').click();
    const activation = http.expectOne('/api/auth/users/u1/statut');
    expect(activation.request.method).toBe('PATCH');
    expect(activation.request.body).toEqual({ actif: true });
    activation.flush(utilisateur({ actif: true }));
    await stable(fixture);

    http.expectOne((req) => req.url === '/api/auth/users')
      .flush(page([utilisateur({ actif: true })]));
    await stable(fixture);

    expect(texte(fixture)).toContain('Compte de Alice activé.');
  });

  it('affiche DERNIER_ADMIN_ACTIF quand le serveur refuse la désactivation', async () => {
    const fixture = await creer([utilisateur({ id: 'u2', name: 'Bob', role: 'ADMIN' })]);

    bouton(fixture, 'Désactiver').click();
    await stable(fixture);
    bouton(fixture, 'Confirmer').click();
    http.expectOne('/api/auth/users/u2/statut').flush(
      { code: 'DERNIER_ADMIN_ACTIF', detail: 'Dernier administrateur actif.' },
      { status: 400, statusText: 'Bad Request' },
    );
    await stable(fixture);

    expect(texte(fixture)).toContain('dernier administrateur actif');
    http.expectNone((req) => req.url === '/api/auth/users');
  });

  it('désactive les contrôles du compte courant', async () => {
    const fixture = await creer([utilisateur()], { courant: utilisateur() });

    const select = element(fixture).querySelector<HTMLSelectElement>('.role-select');
    expect(select?.disabled).toBeTrue();
    expect(bouton(fixture, 'Désactiver').disabled).toBeTrue();
    expect(texte(fixture)).toContain('(vous)');
  });

  it('affiche une erreur de chargement, permet de réessayer et montre l’état chargement', async () => {
    configurer();
    const fixture = TestBed.createComponent(AdminUtilisateursComponent);
    fixture.detectChanges();

    expect(texte(fixture)).toContain('Chargement des utilisateurs.');
    http.expectOne((req) => req.url === '/api/auth/users')
      .flush({}, { status: 500, statusText: 'Server Error' });
    await stable(fixture);

    expect(texte(fixture)).toContain('Impossible de charger les utilisateurs.');
    bouton(fixture, 'Réessayer').click();
    http.expectOne((req) => req.url === '/api/auth/users').flush(page([utilisateur()]));
    await stable(fixture);

    expect(texte(fixture)).toContain('Alice');
  });
});
