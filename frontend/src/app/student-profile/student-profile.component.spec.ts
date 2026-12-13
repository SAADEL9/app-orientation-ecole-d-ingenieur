import { TestBed } from '@angular/core/testing';
import { HttpErrorResponse } from '@angular/common/http';
import { of, throwError } from 'rxjs';
import { fr } from '../i18n/fr';
import { StudentProfileComponent } from './student-profile.component';
import { StudentProfileService } from './student-profile.service';

describe('StudentProfileComponent', () => {
  let service: jasmine.SpyObj<StudentProfileService>;

  const profil = {
    niveauEtudes: 'Bac+2',
    typeBacOuDiplome: 'Bac sciences maths',
    moyenne: 15.5,
    ville: 'Rabat',
    complet: true,
    modifieLe: '2026-12-13T10:00:00Z',
  };

  beforeEach(async () => {
    service = jasmine.createSpyObj<StudentProfileService>('StudentProfileService', [
      'charger',
      'enregistrer',
    ]);
    service.charger.and.returnValue(of(profil));
    service.enregistrer.and.returnValue(of(profil));

    await TestBed.configureTestingModule({
      imports: [StudentProfileComponent],
      providers: [{ provide: StudentProfileService, useValue: service }],
    }).compileComponents();
  });

  function creer() {
    const fixture = TestBed.createComponent(StudentProfileComponent);
    fixture.detectChanges();
    return fixture;
  }

  it('charge le profil et préremplit le formulaire', () => {
    const fixture = creer();
    const composant = fixture.componentInstance;

    expect(service.charger).toHaveBeenCalled();
    expect(composant.form.value.niveauEtudes).toBe('Bac+2');
    expect(composant.form.value.moyenne).toBe(15.5);
    expect(composant.complet()).toBeTrue();
  });

  it('refuse une moyenne hors de l’intervalle 0–20', () => {
    const fixture = creer();
    const composant = fixture.componentInstance;

    composant.form.patchValue({ moyenne: 21 });
    expect(composant.form.valid).toBeFalse();

    composant.submit();

    expect(composant.form.get('moyenne')?.touched).toBeTrue();
    expect(service.enregistrer).not.toHaveBeenCalled();
  });

  it('enregistre un formulaire valide', () => {
    const fixture = creer();
    const composant = fixture.componentInstance;

    composant.form.patchValue({ moyenne: 16.25, ville: 'Casablanca' });
    composant.submit();

    expect(service.enregistrer).toHaveBeenCalledWith({
      niveauEtudes: 'Bac+2',
      typeBacOuDiplome: 'Bac sciences maths',
      moyenne: 16.25,
      ville: 'Casablanca',
    });
    expect(composant.success()).toBeTrue();
  });

  it('affiche le message adapté quand l’accès est refusé', () => {
    const fixture = creer();
    const composant = fixture.componentInstance;
    service.enregistrer.and.returnValue(
      throwError(() => new HttpErrorResponse({ status: 403 }))
    );

    composant.submit();

    expect(composant.error()).toBe(fr.common.forbidden);
    expect(composant.saving()).toBeFalse();
  });
});
