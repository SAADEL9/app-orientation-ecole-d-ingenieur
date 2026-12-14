import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { StudentProfileService } from './student-profile.service';

describe('StudentProfileService', () => {
  let service: StudentProfileService;
  let http: HttpTestingController;

  const profil = {
    typeBacOuDiplome: 'Sciences Mathématiques A',
    anneeBac: 2024,
    mentionBac: 'Très bien',
    moyenneBac: 16.5,
    moyenneExamenRegional: 15.75,
    moyenneExamenNational: 17.25,
    moyenne: 15.5,
    ville: 'Rabat',
    complet: true,
    modifieLe: '2026-12-13T10:00:00Z',
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(StudentProfileService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('charge le profil depuis /api/profile', () => {
    let recu: unknown;
    service.charger().subscribe((valeur) => (recu = valeur));

    const requete = http.expectOne('/api/profile');
    expect(requete.request.method).toBe('GET');
    requete.flush(profil);

    expect(recu).toEqual(profil);
  });

  it('enregistre le profil avec PUT et le corps attendu', () => {
    const payload = {
      typeBacOuDiplome: 'Sciences Mathématiques A',
      ville: 'Rabat',
      anneeBac: 2024,
      mentionBac: 'Très bien',
      moyenneBac: 16.5,
      moyenneExamenRegional: 15.75,
      moyenneExamenNational: 17.25,
    };

    service.enregistrer(payload).subscribe();

    const requete = http.expectOne('/api/profile');
    expect(requete.request.method).toBe('PUT');
    expect(requete.request.body).toEqual(payload);
    requete.flush(profil);
  });
});
