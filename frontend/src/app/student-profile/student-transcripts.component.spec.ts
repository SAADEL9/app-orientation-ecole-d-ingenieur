import { TestBed, fakeAsync, tick } from '@angular/core/testing';
import { of } from 'rxjs';
import { ReleveNotesService, FiliereBac } from './releve-notes.service';
import { StudentTranscriptsComponent } from './student-transcripts.component';

describe('StudentTranscriptsComponent', () => {
  let service: jasmine.SpyObj<ReleveNotesService>;
  const filieres: FiliereBac[] = [
    { code: '1BAC-SM', nom: 'Sciences Mathématiques', niveau: 'PREMIERE_BAC', matieres: [
      { code: 'MATH', nom: 'Mathématiques', categorie: 'MATHEMATIQUES', evaluation: 'CONTROLE_CONTINU', coefficient: 1 },
      { code: 'PC', nom: 'Physique-Chimie', categorie: 'PHYSIQUE_CHIMIE', evaluation: 'CONTROLE_CONTINU', coefficient: 1 },
      { code: 'FR', nom: 'Français', categorie: 'LANGUES', evaluation: 'EXAMEN_REGIONAL', coefficient: 1 },
    ] },
  ];
  const filieresDeuxieme: FiliereBac[] = [
    { code: '2BAC-SMA', nom: 'Sciences Mathématiques A', niveau: 'DEUXIEME_BAC', matieres: [
      { code: 'PC', nom: 'Physique-Chimie', categorie: 'PHYSIQUE_CHIMIE', evaluation: 'EXAMEN_NATIONAL', coefficient: 1 },
    ] },
  ];
  beforeEach(async () => {
    service = jasmine.createSpyObj<ReleveNotesService>('ReleveNotesService', ['filieres', 'lister', 'resume', 'enregistrer', 'supprimer']);
    service.filieres.and.returnValue(of(filieres)); service.lister.and.returnValue(of([])); service.resume.and.returnValue(of({ moyenneGenerale: null, moyennePremiereBac: null, moyenneDeuxiemeBac: null, progression: null, moyennesParCategorie: [], meilleuresMatieres: [] }));
    service.enregistrer.and.returnValue(of({ id: 'r1', anneeScolaire: '1ère année Bac', filiereCode: '1BAC-SM', moyenne: 16, notes: [] }));
    service.supprimer.and.returnValue(of(void 0));
    await TestBed.configureTestingModule({ imports: [StudentTranscriptsComponent], providers: [{ provide: ReleveNotesService, useValue: service }] }).compileComponents();
  });
  function creer() { const fixture = TestBed.createComponent(StudentTranscriptsComponent); fixture.detectChanges(); return fixture; }

  it('charge et affiche les filières ainsi que le résumé', () => {
    const fixture = creer();
    expect(service.lister).toHaveBeenCalled(); expect(service.resume).toHaveBeenCalled();
    expect(fixture.nativeElement.querySelector('.strand-picker select')).not.toBeNull();
    fixture.componentInstance.selectionnerTypeBac('Sciences Mathématiques');
    fixture.componentInstance.ajouter(); fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Sciences Mathématiques');
    expect(fixture.nativeElement.textContent).toContain('Mathématiques');
  });
  it('charge les matières de la filière sélectionnée et enregistre des notes structurées', () => {
    const fixture = creer(); const c = fixture.componentInstance;
    c.ajouter(); c.form.controls.filiereCode.setValue('1BAC-SM'); c.filiereChange();
    expect(c.notes.length).toBe(4);
    c.notes.at(0).patchValue({ note: 18 }); c.enregistrer();
    expect(service.enregistrer).toHaveBeenCalled();
    const payload = service.enregistrer.calls.mostRecent().args[0];
    expect(payload.filiereCode).toBe('1BAC-SM'); expect(payload.notes[0].matiereCode).toBe('MATH'); expect(payload.notes[0].note).toBe(18);
    expect(payload.notes[3].matiereCode).toBe('FR'); expect(payload.notes[3].typeEvaluation).toBe('EXAMEN_REGIONAL');
  });
  it('affiche le type de Bac choisi dans le profil', fakeAsync(() => {
    const fixture = creer();
    fixture.componentRef.setInput('typeBacSelectionne', 'Sciences Mathématiques');
    fixture.detectChanges();
    tick();
    fixture.detectChanges();
    const select = fixture.nativeElement.querySelector('.strand-picker select') as HTMLSelectElement;
    expect(select.value).toBe('Sciences Mathématiques');
  }));
  it('regroupe les notes du contrôle continu et les examens dans deux sections', () => {
    const fixture = creer(); const c = fixture.componentInstance;
    c.ajouter(); c.form.controls.filiereCode.setValue('1BAC-SM'); c.filiereChange(); fixture.detectChanges();
    const sections = [...fixture.nativeElement.querySelectorAll('.notes-section')] as HTMLElement[];
    expect(sections.map(s => s.querySelector('.notes-title')?.textContent?.trim())).toEqual(['Contrôle continu', 'Examens']);
    expect(sections[0].querySelectorAll('.note-row').length).toBe(3);
    expect(sections[1].querySelectorAll('.note-row').length).toBe(1);
    expect(c.lignesNotes(true).map(l => l.index)).toEqual([0, 1, 2]);
    expect(c.lignesNotes(false).map(l => l.index)).toEqual([3]);
  });
  it('prépare le contrôle continu et l’examen national pour les matières de deuxième Bac', () => {
    const c = creer().componentInstance;
    expect(c.evaluationsPour({ code: 'MATH', nom: 'Mathématiques', categorie: 'MATHEMATIQUES', evaluation: 'EXAMEN_NATIONAL', coefficient: 1 }))
      .toEqual(['CONTROLE_CONTINU', 'EXAMEN_NATIONAL']);
  });
  it('met à jour l’année du relevé lorsque le niveau change avant l’enregistrement', () => {
    service.filieres.and.callFake((niveau) => of(niveau === 'DEUXIEME_BAC' ? filieresDeuxieme : filieres));
    const c = creer().componentInstance;
    c.selectionnerTypeBac('Sciences Mathématiques');
    c.ajouter();
    expect(c.form.controls.niveau.value).toBe('PREMIERE_BAC');
    c.form.controls.niveau.setValue('DEUXIEME_BAC');
    c.niveauChange();
    expect(c.form.controls.filiereCode.value).toBe('');
    c.form.controls.filiereCode.setValue('2BAC-SMA');
    c.filiereChange();
    expect(c.notes.length).toBe(2);
    c.notes.at(1).patchValue({ note: 15 });
    c.enregistrer();
    const payload = service.enregistrer.calls.mostRecent().args[0];
    expect(payload.anneeScolaire).toBe('2ème année Bac');
    expect(payload.filiereCode).toBe('2BAC-SMA');
    expect(payload.notes[1].typeEvaluation).toBe('EXAMEN_NATIONAL');
  });
  it('rejette une note supérieure à 20', () => {
    const c = creer().componentInstance; c.ajouter(); c.form.controls.filiereCode.setValue('1BAC-SM'); c.filiereChange();
    c.notes.at(0).patchValue({ note: 21 }); c.enregistrer();
    expect(service.enregistrer).not.toHaveBeenCalled();
  });
});
