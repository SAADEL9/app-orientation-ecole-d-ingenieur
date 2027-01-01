import { HttpErrorResponse } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';
import { AdminDocumentsComponent } from './admin-documents.component';
import { AdminRagService, DocumentRag } from './admin-rag.service';

describe('AdminDocumentsComponent', () => {
  let fixture: ComponentFixture<AdminDocumentsComponent>;
  let composant: AdminDocumentsComponent;
  let service: jasmine.SpyObj<AdminRagService>;

  const reponse: DocumentRag = {
    doc_id: 'd1',
    title: 'Guide EFIT',
    source: 'https://exemple.test/guide',
    version: '2026.1',
    indexed_at: '2026-12-30T10:00:00Z',
    school: null,
    program: null,
    level: null,
    chunks: 4,
    created: true,
  };

  function preparer(): void {
    service = jasmine.createSpyObj<AdminRagService>('AdminRagService', ['importer']);
    service.importer.and.returnValue(of(reponse));
    TestBed.configureTestingModule({
      imports: [AdminDocumentsComponent],
      providers: [{ provide: AdminRagService, useValue: service }],
    });
    fixture = TestBed.createComponent(AdminDocumentsComponent);
    composant = fixture.componentInstance;
    fixture.detectChanges();
  }

  function remplir(): void {
    composant.fichier = new File(['contenu'], 'guide.pdf');
    composant.titre = ' Guide EFIT ';
    composant.source = 'https://exemple.test/guide';
    composant.version = '2026.1';
    composant.ecole = 'EFIT';
  }

  it('refuse un envoi sans fichier ou avec un format non pris en charge', () => {
    preparer();
    composant.importer();
    expect(composant.erreur).toContain('Choisissez un fichier');

    composant.fichier = new File(['contenu'], 'guide.docx');
    composant.importer();
    expect(composant.erreur).toContain('Format non pris en charge');
    expect(service.importer).not.toHaveBeenCalled();
  });

  it('envoie le document et affiche le résultat', () => {
    preparer();
    remplir();
    composant.importer();
    fixture.detectChanges();

    expect(service.importer).toHaveBeenCalledWith(
      jasmine.objectContaining({
        title: 'Guide EFIT',
        source: 'https://exemple.test/guide',
        version: '2026.1',
        school: 'EFIT',
      }),
    );
    const texte = (fixture.nativeElement as HTMLElement).textContent ?? '';
    expect(texte).toContain('Document importé');
    expect(texte).toContain('4 passage(s) indexé(s)');
    expect(composant.fichier).toBeNull();
    expect(composant.titre).toBe('');
  });

  it('affiche le message d’erreur du service', () => {
    preparer();
    service.importer.and.returnValue(
      throwError(
        () => new HttpErrorResponse({ status: 415, error: { detail: 'Format non pris en charge.' } }),
      ),
    );
    remplir();
    composant.importer();
    fixture.detectChanges();

    expect(composant.erreur).toContain('Format non pris en charge.');
    expect(composant.envoi).toBeFalse();
  });
});
