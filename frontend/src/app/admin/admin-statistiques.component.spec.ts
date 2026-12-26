import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { AdminStatistiquesComponent } from './admin-statistiques.component';
import { StatistiquesCatalogue, StatistiquesRecommandation, StatistiquesUtilisateurs } from './admin-statistiques.service';

describe('AdminStatistiquesComponent', () => {
  let fixture: ComponentFixture<AdminStatistiquesComponent>;
  let http: HttpTestingController;

  const utilisateurs: StatistiquesUtilisateurs = {
    totalUtilisateurs: 1234,
    etudiants: 1000,
    admins: 234,
    comptesActifs: 1200,
    comptesDesactives: 34,
    nouveaux7Jours: 12,
    nouveaux30Jours: 120,
  };

  const catalogue: StatistiquesCatalogue = {
    totalEcoles: 5,
    ecolesPubliques: 3,
    ecolesPrivees: 2,
    totalFilieres: 9,
    totalFormations: 14,
    formationsAvecCritere: 6,
    repartitionVilles: [
      { ville: 'Casablanca', ecoles: 2 },
      { ville: 'Rabat', ecoles: 2 },
      { ville: 'Fès', ecoles: 1 },
    ],
    repartitionDomaines: [
      { domaine: 'ia', filieres: 2 },
      { domaine: 'cyber', filieres: 2 },
      { domaine: 'dev', filieres: 1 },
    ],
  };

  const recommandation: StatistiquesRecommandation = {
    totalSoumissions: 20,
    utilisateursAyantSoumis: 12,
    soumissions7Jours: 3,
    soumissions30Jours: 9,
    ponderationsPersonnalisees: 4,
    derniereSoumission: '2026-03-14T09:30:00Z',
  };

  function element(): HTMLElement {
    return fixture.nativeElement as HTMLElement;
  }

  function normaliser(valeur: string | null | undefined): string {
    return (valeur ?? '').replace(/[\u00a0\u202f]/g, ' ');
  }

  function texte(): string {
    return normaliser(element().textContent);
  }

  function texteDe(el: HTMLElement): string {
    return normaliser(el.textContent);
  }

  function bloc(id: string): HTMLElement {
    const section = element().querySelector<HTMLElement>(`#${id}`);
    expect(section).withContext(id).not.toBeNull();
    return section!;
  }

  async function stable(): Promise<void> {
    for (let i = 0; i < 5; i++) {
      await Promise.resolve();
    }
    await fixture.whenStable();
    fixture.detectChanges();
  }

  function creer(): void {
    TestBed.configureTestingModule({
      imports: [AdminStatistiquesComponent],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(AdminStatistiquesComponent);
    fixture.detectChanges();
  }

  function repondreTout(
    donnees: {
      utilisateurs?: StatistiquesUtilisateurs;
      catalogue?: StatistiquesCatalogue;
      recommandation?: StatistiquesRecommandation;
    } = {},
  ): void {
    http.expectOne('/api/auth/statistiques').flush(donnees.utilisateurs ?? utilisateurs);
    http.expectOne('/api/catalog/admin/statistiques').flush(donnees.catalogue ?? catalogue);
    http.expectOne('/api/recommendation/admin/statistiques').flush(donnees.recommandation ?? recommandation);
  }

  afterEach(() => http.verify());

  it('charge les trois blocs en parallèle et affiche les compteurs et répartitions', async () => {
    creer();

    expect(texte()).toContain('Chargement des statistiques utilisateurs.');
    expect(texte()).toContain('Chargement des statistiques du catalogue.');
    expect(texte()).toContain("Chargement des statistiques d'activité.");

    repondreTout();
    await stable();

    expect(bloc('bloc-utilisateurs').querySelector('h3')?.textContent).toContain('Utilisateurs');
    expect(bloc('bloc-catalogue').querySelector('h3')?.textContent).toContain('Catalogue');
    expect(bloc('bloc-activite').querySelector('h3')?.textContent).toContain('Activité questionnaire');

    expect(texte()).toContain('1 234');
    expect(texte()).toContain('Comptes au total');
    expect(texte()).toContain('Étudiants');
    expect(texte()).toContain('Admins');
    expect(texte()).toContain('Comptes actifs');
    expect(texte()).toContain('Comptes désactivés');
    expect(texte()).toContain('Nouveaux (7 jours)');
    expect(texte()).toContain('Nouveaux (30 jours)');
    expect(texte()).toContain('1 200');
    expect(texte()).toContain('34');

    expect(texte()).toContain('Écoles publiques');
    expect(texte()).toContain('Écoles privées');
    expect(texte()).toContain('Filières');
    expect(texte()).toContain('Formations avec critère');
    expect(texte()).toContain('Intelligence artificielle');
    expect(texte()).toContain('Cybersécurité');
    expect(texte()).toContain('Développement logiciel');
    expect(texte()).toContain('Casablanca');
    expect(texte()).toContain('Rabat');
    expect(texte()).toContain('Fès');

    const barreIa = Array.from(element().querySelectorAll<HTMLElement>('.barre'))
      .find((barre) => barre.textContent?.includes('Intelligence artificielle'));
    expect(barreIa).toBeDefined();
    const remplissage = barreIa!.querySelector<HTMLElement>('.barre-remplissage');
    expect(remplissage?.style.width).toBe('40%');
    expect(barreIa!.querySelector('.barre-piste')?.getAttribute('aria-hidden')).toBe('true');

    expect(texte()).toContain('Soumissions');
    expect(texte()).toContain('Utilisateurs ayant répondu');
    expect(texte()).toContain('Soumissions (7 jours)');
    expect(texte()).toContain('Soumissions (30 jours)');
    expect(texte()).toContain('Pondérations personnalisées');
    expect(texte()).toContain('Dernière soumission');
    expect(texte()).toContain('14/03/2026');
    expect(texte()).toContain('09:30');
  });

  it('garde les autres blocs visibles quand un service échoue et permet de réessayer', async () => {
    creer();

    http.expectOne('/api/auth/statistiques').flush(
      { code: 'INDISPONIBLE' },
      { status: 503, statusText: 'Service Unavailable' },
    );
    http.expectOne('/api/catalog/admin/statistiques').flush(catalogue);
    http.expectOne('/api/recommendation/admin/statistiques').flush(recommandation);
    await stable();

    const blocUtilisateurs = bloc('bloc-utilisateurs');
    const alerte = blocUtilisateurs.querySelector('.erreur');
    expect(alerte?.getAttribute('role')).toBe('alert');
    expect(alerte?.getAttribute('aria-live')).toBe('assertive');
    expect(blocUtilisateurs.textContent).toContain('Impossible de charger les statistiques utilisateurs.');
    expect(texteDe(bloc('bloc-catalogue'))).toContain('Intelligence artificielle');
    expect(texteDe(bloc('bloc-activite'))).toContain('Soumissions');
    expect(texteDe(bloc('bloc-activite'))).toContain('09:30');

    const reessayer = blocUtilisateurs.querySelector<HTMLButtonElement>(
      'button[aria-label="Réessayer les statistiques utilisateurs"]',
    );
    expect(reessayer).not.toBeNull();
    reessayer!.click();
    fixture.detectChanges();

    expect(texteDe(bloc('bloc-utilisateurs'))).toContain('Chargement des statistiques utilisateurs.');
    http.expectOne('/api/auth/statistiques').flush(utilisateurs);
    await stable();

    expect(texteDe(bloc('bloc-utilisateurs'))).toContain('Comptes au total');
    expect(texteDe(bloc('bloc-utilisateurs'))).toContain('1 234');
    expect(texteDe(bloc('bloc-catalogue'))).toContain('Écoles');
    expect(texteDe(bloc('bloc-activite'))).toContain('Pondérations personnalisées');
  });

  it('affiche les états vides et « Aucune soumission » sans dernière soumission', async () => {
    creer();

    repondreTout({
      catalogue: {
        ...catalogue,
        repartitionVilles: [],
        repartitionDomaines: [],
      },
      recommandation: {
        totalSoumissions: 0,
        utilisateursAyantSoumis: 0,
        soumissions7Jours: 0,
        soumissions30Jours: 0,
        ponderationsPersonnalisees: 0,
        derniereSoumission: null,
      },
    });
    await stable();

    expect(texteDe(bloc('bloc-catalogue'))).toContain('Aucune école référencée.');
    expect(texteDe(bloc('bloc-catalogue'))).toContain('Aucune filière référencée.');
    expect(texteDe(bloc('bloc-activite'))).toContain('Aucune soumission');
  });

  it('affiche une erreur indépendante pour le catalogue et l’activité', async () => {
    creer();

    http.expectOne('/api/auth/statistiques').flush(utilisateurs);
    http.expectOne('/api/catalog/admin/statistiques').flush(
      {},
      { status: 503, statusText: 'Service Unavailable' },
    );
    http.expectOne('/api/recommendation/admin/statistiques').flush(
      {},
      { status: 503, statusText: 'Service Unavailable' },
    );
    await stable();

    expect(texteDe(bloc('bloc-utilisateurs'))).toContain('Comptes au total');
    expect(texteDe(bloc('bloc-catalogue'))).toContain('Impossible de charger les statistiques du catalogue.');
    expect(texteDe(bloc('bloc-activite'))).toContain("Impossible de charger les statistiques d'activité.");
    expect(bloc('bloc-catalogue').querySelector('button[aria-label="Réessayer les statistiques du catalogue"]')).not.toBeNull();
    expect(bloc('bloc-activite').querySelector("button[aria-label=\"Réessayer les statistiques d'activité\"]")).not.toBeNull();
  });
});
