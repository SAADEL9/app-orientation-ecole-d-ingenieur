import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ReleveNotesService } from './releve-notes.service';

describe('ReleveNotesService', () => {
  let service: ReleveNotesService;
  let http: HttpTestingController;
  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    service = TestBed.inject(ReleveNotesService); http = TestBed.inject(HttpTestingController);
  });
  afterEach(() => http.verify());

  it('charge le catalogue filtré au niveau demandé', () => {
    service.filieres('DEUXIEME_BAC').subscribe();
    const req = http.expectOne('/api/profile/catalogue/filieres?niveau=DEUXIEME_BAC');
    expect(req.request.method).toBe('GET'); req.flush([]);
  });
  it('charge les relevés et le résumé', () => {
    service.lister().subscribe(); service.resume().subscribe();
    http.expectOne('/api/profile/releves').flush([]);
    http.expectOne('/api/profile/releves/resume').flush({});
  });
  it('enregistre un relevé avec sa filière et ses codes matière', () => {
    const payload = { anneeScolaire: '1ère année Bac', filiereCode: '1BAC-SM', notes: [] };
    service.enregistrer(payload).subscribe();
    const req = http.expectOne('/api/profile/releves');
    expect(req.request.method).toBe('PUT'); expect(req.request.body).toEqual(payload); req.flush({});
  });
});
