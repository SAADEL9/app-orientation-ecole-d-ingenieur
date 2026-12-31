import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { AdminRagService, DocumentRag } from './admin-rag.service';

describe('AdminRagService', () => {
  let service: AdminRagService;
  let http: HttpTestingController;

  const reponse: DocumentRag = {
    doc_id: 'd1',
    title: 'Guide',
    source: 'https://exemple.test/guide',
    version: '2026.1',
    indexed_at: '2026-12-30T10:00:00Z',
    school: 'EFIT',
    program: null,
    level: null,
    chunks: 3,
    created: true,
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(AdminRagService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('envoie un multipart avec les champs obligatoires et les options remplies', () => {
    service
      .importer({
        file: new File(['contenu'], 'guide.pdf'),
        title: 'Guide',
        source: 'https://exemple.test/guide',
        version: '2026.1',
        school: ' EFIT ',
        program: '',
        level: undefined,
      })
      .subscribe();

    const requete = http.expectOne('/api/coach/admin/documents/import');
    expect(requete.request.method).toBe('POST');
    const body = requete.request.body as FormData;
    expect((body.get('file') as File).name).toBe('guide.pdf');
    expect(body.get('title')).toBe('Guide');
    expect(body.get('source')).toBe('https://exemple.test/guide');
    expect(body.get('version')).toBe('2026.1');
    expect(body.get('school')).toBe('EFIT');
    expect(body.has('program')).toBeFalse();
    expect(body.has('level')).toBeFalse();
    requete.flush(reponse);
  });
});
