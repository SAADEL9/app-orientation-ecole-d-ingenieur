import { Component } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router, RouterOutlet } from '@angular/router';
import { AdminShellComponent } from './admin-shell.component';

@Component({
  standalone: true,
  template: '<p class="enfant">Utilisateurs</p>',
})
class EnfantTestComponent {}

@Component({
  standalone: true,
  imports: [RouterOutlet],
  template: '<router-outlet />',
})
class HoteTestComponent {}

describe('AdminShellComponent', () => {
  let fixture: ComponentFixture<HoteTestComponent>;
  let router: Router;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [HoteTestComponent],
      providers: [
        provideRouter([
          {
            path: 'admin',
            component: AdminShellComponent,
            children: [
              { path: 'utilisateurs', component: EnfantTestComponent },
              { path: 'catalogue/ecoles', component: EnfantTestComponent },
              { path: 'catalogue/filieres', component: EnfantTestComponent },
              { path: 'statistiques', component: EnfantTestComponent },
            ],
          },
        ]),
      ],
    }).compileComponents();
    router = TestBed.inject(Router);
    fixture = TestBed.createComponent(HoteTestComponent);
  });

  function element(): HTMLElement {
    return fixture.nativeElement as HTMLElement;
  }

  it('affiche le titre, les onglets et l’écran utilisateurs par défaut', async () => {
    await router.navigateByUrl('/admin/utilisateurs');
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();

    expect(element().textContent).toContain('Administration');
    expect(element().querySelector('.enfant')?.textContent).toContain('Utilisateurs');
    expect(element().querySelector('.admin-subtabs')).toBeNull();
    expect(element().querySelector('a[href="/admin/utilisateurs"]')?.classList).toContain('active');
    expect(element().querySelector('a[href="/admin/catalogue"]')).not.toBeNull();
    expect(element().querySelector('a[href="/admin/statistiques"]')?.textContent).toContain('Statistiques');
  });

  it('affiche les sous-onglets Écoles et Filières dans le catalogue', async () => {
    await router.navigateByUrl('/admin/catalogue/ecoles');
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();

    const sousOnglets = Array.from(element().querySelectorAll('.admin-subtabs a'))
      .map((lien) => lien.textContent?.trim());
    expect(sousOnglets).toEqual(['Écoles', 'Filières']);
    expect(element().querySelector('a[href="/admin/catalogue"]')?.classList).toContain('active');
    expect(element().querySelector('a[href="/admin/catalogue/ecoles"]')?.classList).toContain('active');
    expect(element().querySelector('a[href="/admin/catalogue/filieres"]')?.classList).not.toContain('active');
  });
});
