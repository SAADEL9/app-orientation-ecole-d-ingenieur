import { TestBed } from '@angular/core/testing';
import { HttpErrorResponse } from '@angular/common/http';
import { of, throwError } from 'rxjs';
import { fr } from '../i18n/fr';
import { AuthService } from '../auth/auth.service';
import { StudentProfileComponent } from './student-profile.component';
import { StudentProfileService } from './student-profile.service';
import { FiliereBac, ReleveNotesService } from './releve-notes.service';

describe('StudentProfileComponent', () => {
  let profilService: jasmine.SpyObj<StudentProfileService>;
  let releveService: jasmine.SpyObj<ReleveNotesService>;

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
  const filieres: FiliereBac[] = [
    { code: '2BAC-SMA', nom: 'Sciences Mathématiques A (SMA)', niveau: 'DEUXIEME_BAC', matieres: [
      { code: 'MATH', nom: 'Mathématiques', categorie: 'MATHEMATIQUES', evaluation: 'EXAMEN_NATIONAL', coefficient: 1 },
      { code: 'PC', nom: 'Physique-Chimie', categorie: 'PHYSIQUE_CHIMIE', evaluation: 'EXAMEN_NATIONAL', coefficient: 1 },
    ] },
    { code: '2BAC-SMB', nom: 'Sciences Mathématiques B (SMB)', niveau: 'DEUXIEME_BAC', matieres: [
      { code: 'MATH', nom: 'Mathématiques', categorie: 'MATHEMATIQUES', evaluation: 'EXAMEN_NATIONAL', coefficient: 1 },
      { code: 'SI', nom: "Sciences de l'ingénieur", categorie: 'SCIENCES_INGENIEUR', evaluation: 'EXAMEN_NATIONAL', coefficient: 1 },
    ] },
  ];

  beforeEach(async () => {
    profilService = jasmine.createSpyObj<StudentProfileService>('StudentProfileService', [
      'charger',
      'enregistrer',
    ]);
    profilService.charger.and.returnValue(of(profil));
    profilService.enregistrer.and.returnValue(of(profil));

    releveService = jasmine.createSpyObj<ReleveNotesService>('ReleveNotesService', [
      'filieres',
      'lister',
      'resume',
      'enregistrer',
      'supprimer',
    ]);
    releveService.filieres.and.returnValue(of(filieres));
    releveService.lister.and.returnValue(of([]));
    releveService.resume.and.returnValue(of({ moyenneGenerale: null, moyennePremiereBac: null, moyenneDeuxiemeBac: null, progression: null, moyennesParCategorie: [], meilleuresMatieres: [] }));

    await TestBed.configureTestingModule({
      imports: [StudentProfileComponent],
      providers: [
        {
          provide: AuthService,
          useValue: {
            currentUser: {
              id: 'u1',
              email: 'etudiant@example.com',
              name: 'Amine El Idrissi',
              role: 'STUDENT',
              actif: true,
              provider: 'LOCAL',
              createdAt: '2026-01-15T10:00:00Z',
            },
          },
        },
        { provide: StudentProfileService, useValue: profilService },
        { provide: ReleveNotesService, useValue: releveService },
      ],
    }).compileComponents();
  });

  function creer() {
    const fixture = TestBed.createComponent(StudentProfileComponent);
    fixture.detectChanges();
    return fixture;
  }

  it('affiche les informations en lecture seule par défaut', () => {
    const fixture = creer();
    const texte = fixture.nativeElement.textContent as string;

    expect(profilService.charger).toHaveBeenCalled();
    expect(fixture.componentInstance.edition()).toBeFalse();
    expect(texte).toContain('Sciences Mathématiques A');
    expect(texte).toContain('2024');
    expect(texte).toContain('Très bien');
    expect(texte).toContain('16,50 / 20');
    expect(texte).toContain('15,75 / 20');
    expect(texte).toContain('17,25 / 20');
    expect(texte).toContain('Rabat');
    expect(texte).toContain('15,50');
    expect(texte).toContain(fr.profile.actions.edit);
  });

  it('affiche le formulaire après un clic sur Modifier', () => {
    const fixture = creer();
    const composant = fixture.componentInstance;

    composant.ouvrirEdition();
    fixture.detectChanges();

    expect(composant.edition()).toBeTrue();
    expect(fixture.nativeElement.querySelector('form')).not.toBeNull();
  });

  it('propose les types de bac dans une liste déroulante', () => {
    const fixture = creer();
    const composant = fixture.componentInstance;

    composant.ouvrirEdition();
    fixture.detectChanges();

    const select = fixture.nativeElement.querySelector('select') as HTMLSelectElement;
    const options = Array.from(select.options).map((option) => option.value);

    expect(options).toContain('Sciences Mathématiques A');
    expect(options).toContain('Sciences et Technologies');
    expect(options).toContain('Sciences Agronomiques');
    expect(options).not.toContain('Sciences Économiques');
    expect(options).not.toContain('Lettres');
  });

  it('affiche automatiquement les matières correspondant au type choisi', () => {
    const fixture = creer();
    const composant = fixture.componentInstance;
    composant.ouvrirEdition();
    composant.form.controls.typeBacOuDiplome.setValue('Sciences Mathématiques B');
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain("Sciences de l'ingénieur");
    expect(fixture.nativeElement.textContent).not.toContain('Physique-Chimie');
  });

  it('refuse un champ obligatoire vide', () => {
    const fixture = creer();
    const composant = fixture.componentInstance;

    composant.ouvrirEdition();
    composant.form.patchValue({ typeBacOuDiplome: '' });
    composant.submit();

    expect(composant.form.get('typeBacOuDiplome')?.touched).toBeTrue();
    expect(profilService.enregistrer).not.toHaveBeenCalled();
  });

  it('enregistre un formulaire valide sans envoyer de moyenne', () => {
    const fixture = creer();
    const composant = fixture.componentInstance;

    composant.ouvrirEdition();
    composant.form.patchValue({ ville: 'Casablanca' });
    composant.submit();

    expect(profilService.enregistrer).toHaveBeenCalledWith({
      typeBacOuDiplome: 'Sciences Mathématiques A',
      ville: 'Casablanca',
      anneeBac: 2024,
      mentionBac: 'Très bien',
      moyenneBac: 16.5,
      moyenneExamenRegional: 15.75,
      moyenneExamenNational: 17.25,
    });
    expect(composant.edition()).toBeFalse();
    expect(composant.success()).toBeTrue();
  });

  it('refuse une moyenne hors de 0 et 20', () => {
    const fixture = creer();
    const composant = fixture.componentInstance;

    composant.ouvrirEdition();
    composant.form.patchValue({ moyenneExamenNational: 25 });
    composant.submit();

    expect(composant.form.get('moyenneExamenNational')?.touched).toBeTrue();
    expect(profilService.enregistrer).not.toHaveBeenCalled();
  });

  it('affiche un état vide quand le profil est absent', () => {
    profilService.charger.and.returnValue(
      of({
        typeBacOuDiplome: null,
        anneeBac: null,
        mentionBac: null,
        moyenneBac: null,
        moyenneExamenRegional: null,
        moyenneExamenNational: null,
        moyenne: null,
        ville: null,
        complet: false,
        modifieLe: null,
      })
    );
    const fixture = creer();
    const texte = fixture.nativeElement.textContent as string;

    expect(texte).toContain(fr.profile.empty);
    expect(texte).toContain(fr.profile.emptyCta);
  });

  it('affiche le message adapté quand l’accès est refusé', () => {
    const fixture = creer();
    const composant = fixture.componentInstance;
    profilService.enregistrer.and.returnValue(
      throwError(() => new HttpErrorResponse({ status: 403 }))
    );

    composant.ouvrirEdition();
    composant.submit();

    expect(composant.error()).toBe(fr.common.forbidden);
    expect(composant.saving()).toBeFalse();
  });

  it('affiche les informations complètes du compte', () => {
    const fixture = creer();
    const texte = fixture.nativeElement.textContent as string;

    expect(texte).toContain('Amine El Idrissi');
    expect(texte).toContain('etudiant@example.com');
    expect(texte).toContain(fr.profile.roles.student);
    expect(texte).toContain(fr.profile.providers.local);
    expect(texte).toContain('15 janvier 2026');
    expect(texte).toContain(fr.profile.status.actif);
  });
});
