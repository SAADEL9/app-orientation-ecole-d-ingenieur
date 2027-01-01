import { TestBed } from '@angular/core/testing';
import { provideRouter, Router, UrlTree } from '@angular/router';
import { Observable, of, throwError } from 'rxjs';
import { adminGuard, studentGuard } from './auth.guard';
import { AuthService } from './auth.service';

interface EtatAuth {
  isAuthenticated: boolean;
  isAdmin: boolean;
  isStudent: boolean;
  refresh: jasmine.Spy;
}

function configurer(etat: Partial<EtatAuth> = {}): EtatAuth {
  const auth: EtatAuth = {
    isAuthenticated: false,
    isAdmin: false,
    isStudent: false,
    refresh: jasmine.createSpy('refresh').and.returnValue(throwError(() => new Error('no session'))),
    ...etat,
  };
  TestBed.configureTestingModule({
    providers: [provideRouter([]), { provide: AuthService, useValue: auth }],
  });
  return auth;
}

function executer(guard: typeof studentGuard | typeof adminGuard) {
  return TestBed.runInInjectionContext(() => guard({} as never, {} as never));
}

function url(resultat: unknown): string {
  const router = TestBed.inject(Router);
  return router.serializeUrl(resultat as UrlTree);
}

function resoudre(resultat: unknown): unknown {
  let valeur: unknown;
  (resultat as Observable<unknown>).subscribe((v) => (valeur = v));
  return valeur;
}

describe('studentGuard — espace étudiant (modèle B)', () => {
  it('laisse passer un étudiant connecté sans tenter de rafraîchir la session', () => {
    const auth = configurer({ isAuthenticated: true, isStudent: true });

    expect(executer(studentGuard)).toBeTrue();
    expect(auth.refresh).not.toHaveBeenCalled();
  });

  it('redirige un administrateur connecté vers l’espace admin', () => {
    const auth = configurer({ isAuthenticated: true, isAdmin: true });

    expect(url(executer(studentGuard))).toBe('/admin');
    expect(auth.refresh).not.toHaveBeenCalled();
  });

  it('restaure la session depuis le cookie et laisse passer un étudiant', () => {
    const auth = configurer();
    auth.refresh.and.callFake(() => {
      auth.isAuthenticated = true;
      auth.isStudent = true;
      return of(undefined);
    });

    let resultat: unknown;
    (executer(studentGuard) as Observable<unknown>).subscribe((valeur) => (resultat = valeur));

    expect(auth.refresh).toHaveBeenCalled();
    expect(resultat).toBeTrue();
  });

  it('redirige un administrateur restauré vers l’espace admin', () => {
    const auth = configurer();
    auth.refresh.and.callFake(() => {
      auth.isAuthenticated = true;
      auth.isAdmin = true;
      return of(undefined);
    });

    expect(url(resoudre(executer(studentGuard)))).toBe('/admin');
  });

  it('redirige un visiteur sans session vers la connexion', () => {
    configurer();

    expect(url(resoudre(executer(studentGuard)))).toBe('/login');
  });
});

describe('adminGuard — espace admin', () => {
  it('laisse passer un administrateur connecté', () => {
    configurer({ isAuthenticated: true, isAdmin: true });

    expect(executer(adminGuard)).toBeTrue();
  });

  it('redirige un étudiant connecté vers l’accueil', () => {
    configurer({ isAuthenticated: true, isStudent: true });

    expect(url(executer(adminGuard))).toBe('/');
  });

  it('redirige un visiteur sans session vers la connexion', () => {
    configurer();

    expect(url(resoudre(executer(adminGuard)))).toBe('/login');
  });
});
