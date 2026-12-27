import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Page } from '../admin/admin.models';
import { AuthService, User } from './auth.service';

describe('AuthService — endpoints admin', () => {
  let service: AuthService;
  let http: HttpTestingController;

  const alice: User = {
    id: 'u1',
    email: 'alice@example.com',
    name: 'Alice',
    role: 'STUDENT',
    actif: true,
    provider: 'LOCAL',
    createdAt: '2026-01-02T10:15:30Z',
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(AuthService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('users envoie la pagination par défaut et omet recherche/role vides', () => {
    const page: Page<User> = {
      content: [alice],
      totalElements: 1,
      totalPages: 1,
      number: 0,
      size: 20,
    };

    let resultat: Page<User> | undefined;
    service.users({ recherche: '   ', role: '' }).subscribe((p) => (resultat = p));

    const requete = http.expectOne((req) => req.url === '/api/auth/users');
    expect(requete.request.method).toBe('GET');
    expect(requete.request.withCredentials).toBeTrue();
    expect(requete.request.params.get('page')).toBe('0');
    expect(requete.request.params.get('size')).toBe('20');
    expect(requete.request.params.has('recherche')).toBeFalse();
    expect(requete.request.params.has('role')).toBeFalse();
    requete.flush(page);

    expect(resultat).toEqual(page);
  });

  it('users transmet recherche, rôle et pagination', () => {
    service.users({ recherche: '  alice  ', role: 'ADMIN', page: 2, size: 10 }).subscribe();

    const requete = http.expectOne((req) => req.url === '/api/auth/users');
    expect(requete.request.params.get('recherche')).toBe('alice');
    expect(requete.request.params.get('role')).toBe('ADMIN');
    expect(requete.request.params.get('page')).toBe('2');
    expect(requete.request.params.get('size')).toBe('10');
    requete.flush({ content: [], totalElements: 0, totalPages: 0, number: 2, size: 10 });
  });

  it('user charge le détail d’un utilisateur', () => {
    let recu: User | undefined;
    service.user('u1').subscribe((u) => (recu = u));

    const requete = http.expectOne('/api/auth/users/u1');
    expect(requete.request.method).toBe('GET');
    requete.flush(alice);

    expect(recu?.actif).toBeTrue();
    expect(recu?.provider).toBe('LOCAL');
  });

  it('setRole envoie un PATCH du rôle', () => {
    let recu: User | undefined;
    service.setRole('u1', 'ADMIN').subscribe((u) => (recu = u));

    const requete = http.expectOne('/api/auth/users/u1/role');
    expect(requete.request.method).toBe('PATCH');
    expect(requete.request.body).toEqual({ role: 'ADMIN' });
    requete.flush({ ...alice, role: 'ADMIN' });

    expect(recu?.role).toBe('ADMIN');
  });

  it('setStatut envoie un PATCH du statut actif', () => {
    let recu: User | undefined;
    service.setStatut('u1', false).subscribe((u) => (recu = u));

    const requete = http.expectOne('/api/auth/users/u1/statut');
    expect(requete.request.method).toBe('PATCH');
    expect(requete.request.body).toEqual({ actif: false });
    requete.flush({ ...alice, actif: false });

    expect(recu?.actif).toBeFalse();
  });
});
