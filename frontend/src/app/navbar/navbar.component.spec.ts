import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { AuthService, Role, User } from '../auth/auth.service';
import { NavbarComponent } from './navbar.component';

function configurer(role: Role | null): { fixture: ComponentFixture<NavbarComponent>; hote: HTMLElement } {
  const utilisateur: User | null = role
    ? { id: 'u1', email: 'test@example.com', name: 'Test', role, actif: true }
    : null;
  const auth = {
    isAuthenticated: !!role,
    isAdmin: role === 'ADMIN',
    isStudent: role === 'STUDENT',
    currentUser: utilisateur,
    logout: () => of(null),
  };
  TestBed.configureTestingModule({
    imports: [NavbarComponent],
    providers: [provideRouter([]), { provide: AuthService, useValue: auth }],
  });
  const fixture = TestBed.createComponent(NavbarComponent);
  fixture.detectChanges();
  return { fixture, hote: fixture.nativeElement as HTMLElement };
}

function liens(hote: HTMLElement): string[] {
  return Array.from(hote.querySelectorAll('a[href]')).map((a) => a.getAttribute('href') ?? '');
}

describe('NavbarComponent — séparation des espaces (modèle B)', () => {
  it('un administrateur ne voit pas les liens de l’espace étudiant', () => {
    const { hote } = configurer('ADMIN');
    const hrefs = liens(hote);

    expect(hrefs).toContain('/admin');
    expect(hrefs).toContain('/profile');
    expect(hrefs).not.toContain('/questionnaire');
    expect(hrefs).not.toContain('/recommandations');
    expect(hrefs).not.toContain('/mon-profil');
    expect(hote.querySelector('a.user')?.getAttribute('href')).toBe('/profile');
  });

  it('un étudiant voit les liens de son espace et pas le lien Admin', () => {
    const { hote } = configurer('STUDENT');
    const hrefs = liens(hote);

    expect(hrefs).toContain('/questionnaire');
    expect(hrefs).toContain('/recommandations');
    expect(hrefs).toContain('/mon-profil');
    expect(hrefs).not.toContain('/admin');
    expect(hote.querySelector('a.user')?.getAttribute('href')).toBe('/mon-profil');
  });

  it('un visiteur ne voit ni les liens étudiant ni le lien Admin', () => {
    const { hote } = configurer(null);
    const hrefs = liens(hote);

    expect(hrefs).not.toContain('/questionnaire');
    expect(hrefs).not.toContain('/recommandations');
    expect(hrefs).not.toContain('/mon-profil');
    expect(hrefs).not.toContain('/admin');
    expect(hrefs).toContain('/login');
    expect(hrefs).toContain('/register');
  });
});
