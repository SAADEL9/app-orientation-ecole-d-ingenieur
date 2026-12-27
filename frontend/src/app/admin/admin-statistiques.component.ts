import { Component, DestroyRef, inject } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
  AdminStatistiquesService,
  RepartitionDomaine,
  StatistiquesCatalogue,
  StatistiquesRecommandation,
  StatistiquesUtilisateurs,
} from './admin-statistiques.service';
import { messageErreurAdmin } from './admin-errors';
import { libelleDomaine as libelleDomaineCatalogue } from './domaines-admin';

interface LigneRepartition {
  libelle: string;
  valeur: number;
}

@Component({
  selector: 'app-admin-statistiques',
  standalone: true,
  template: `
    <section class="admin-card">
      <header class="card-head">
        <div>
          <h2>Statistiques</h2>
          <p class="hint">Vue d'ensemble des comptes, du catalogue et de l'activité questionnaire.</p>
        </div>
      </header>

      <div class="blocs">
        <section class="bloc" id="bloc-utilisateurs" aria-labelledby="titre-utilisateurs">
          <h3 id="titre-utilisateurs">Utilisateurs</h3>
          @if (chargementUtilisateurs) {
            <p class="etat" role="status">Chargement des statistiques utilisateurs.</p>
          } @else if (erreurUtilisateurs) {
            <div class="etat-erreur">
              <p class="erreur" role="alert" aria-live="assertive">{{ erreurUtilisateurs }}</p>
              <button
                type="button"
                class="btn outline small"
                (click)="chargerUtilisateurs()"
                aria-label="Réessayer les statistiques utilisateurs"
              >
                Réessayer
              </button>
            </div>
          } @else {
            @if (utilisateurs; as u) {
              <div class="cartes">
                <div class="carte"><strong>{{ nombre(u.totalUtilisateurs) }}</strong><span>Comptes au total</span></div>
                <div class="carte"><strong>{{ nombre(u.etudiants) }}</strong><span>Étudiants</span></div>
                <div class="carte"><strong>{{ nombre(u.admins) }}</strong><span>Admins</span></div>
                <div class="carte"><strong>{{ nombre(u.comptesActifs) }}</strong><span>Comptes actifs</span></div>
                <div class="carte"><strong>{{ nombre(u.comptesDesactives) }}</strong><span>Comptes désactivés</span></div>
                <div class="carte"><strong>{{ nombre(u.nouveaux7Jours) }}</strong><span>Nouveaux (7 jours)</span></div>
                <div class="carte"><strong>{{ nombre(u.nouveaux30Jours) }}</strong><span>Nouveaux (30 jours)</span></div>
              </div>

              <div class="repartitions">
                <div class="repartition">
                  <h4>Rôles</h4>
                  @for (ligne of repartitionRoles(u); track ligne.libelle) {
                    <div class="barre">
                      <div class="barre-tete"><span>{{ ligne.libelle }}</span><span>{{ nombre(ligne.valeur) }}</span></div>
                      <div class="barre-piste" aria-hidden="true">
                        <span class="barre-remplissage" [style.width.%]="largeur(ligne.valeur, u.totalUtilisateurs)"></span>
                      </div>
                    </div>
                  }
                </div>
                <div class="repartition">
                  <h4>Statut des comptes</h4>
                  @for (ligne of repartitionStatuts(u); track ligne.libelle) {
                    <div class="barre">
                      <div class="barre-tete"><span>{{ ligne.libelle }}</span><span>{{ nombre(ligne.valeur) }}</span></div>
                      <div class="barre-piste" aria-hidden="true">
                        <span class="barre-remplissage" [style.width.%]="largeur(ligne.valeur, u.totalUtilisateurs)"></span>
                      </div>
                    </div>
                  }
                </div>
              </div>
            }
          }
        </section>

        <section class="bloc" id="bloc-catalogue" aria-labelledby="titre-catalogue">
          <h3 id="titre-catalogue">Catalogue</h3>
          @if (chargementCatalogue) {
            <p class="etat" role="status">Chargement des statistiques du catalogue.</p>
          } @else if (erreurCatalogue) {
            <div class="etat-erreur">
              <p class="erreur" role="alert" aria-live="assertive">{{ erreurCatalogue }}</p>
              <button
                type="button"
                class="btn outline small"
                (click)="chargerCatalogue()"
                aria-label="Réessayer les statistiques du catalogue"
              >
                Réessayer
              </button>
            </div>
          } @else {
            @if (catalogue; as c) {
              <div class="cartes">
                <div class="carte"><strong>{{ nombre(c.totalEcoles) }}</strong><span>Écoles</span></div>
                <div class="carte"><strong>{{ nombre(c.ecolesPubliques) }}</strong><span>Écoles publiques</span></div>
                <div class="carte"><strong>{{ nombre(c.ecolesPrivees) }}</strong><span>Écoles privées</span></div>
                <div class="carte"><strong>{{ nombre(c.totalFilieres) }}</strong><span>Filières</span></div>
                <div class="carte"><strong>{{ nombre(c.totalFormations) }}</strong><span>Formations</span></div>
                <div class="carte"><strong>{{ nombre(c.formationsAvecCritere) }}</strong><span>Formations avec critère</span></div>
              </div>

              <div class="repartitions">
                <div class="repartition">
                  <h4>Statut des écoles</h4>
                  @for (ligne of repartitionEcoles(c); track ligne.libelle) {
                    <div class="barre">
                      <div class="barre-tete"><span>{{ ligne.libelle }}</span><span>{{ nombre(ligne.valeur) }}</span></div>
                      <div class="barre-piste" aria-hidden="true">
                        <span class="barre-remplissage" [style.width.%]="largeur(ligne.valeur, c.totalEcoles)"></span>
                      </div>
                    </div>
                  }
                </div>

                <div class="repartition">
                  <h4>Domaines des filières</h4>
                  @if (c.repartitionDomaines.length === 0) {
                    <p class="vide">Aucune filière référencée.</p>
                  } @else {
                    @for (ligne of c.repartitionDomaines; track ligne.domaine) {
                      <div class="barre">
                        <div class="barre-tete">
                          <span>{{ libelleDomaine(ligne.domaine) }}</span><span>{{ nombre(ligne.filieres) }}</span>
                        </div>
                        <div class="barre-piste" aria-hidden="true">
                          <span
                            class="barre-remplissage"
                            [style.width.%]="largeur(ligne.filieres, totalDomaines(c.repartitionDomaines))"
                          ></span>
                        </div>
                      </div>
                    }
                  }
                </div>

                <div class="repartition">
                  <h4>Écoles par ville</h4>
                  @if (c.repartitionVilles.length === 0) {
                    <p class="vide">Aucune école référencée.</p>
                  } @else {
                    @for (ligne of c.repartitionVilles; track ligne.ville) {
                      <div class="barre">
                        <div class="barre-tete"><span>{{ ligne.ville }}</span><span>{{ nombre(ligne.ecoles) }}</span></div>
                        <div class="barre-piste" aria-hidden="true">
                          <span class="barre-remplissage" [style.width.%]="largeur(ligne.ecoles, c.totalEcoles)"></span>
                        </div>
                      </div>
                    }
                  }
                </div>
              </div>
            }
          }
        </section>

        <section class="bloc" id="bloc-activite" aria-labelledby="titre-activite">
          <h3 id="titre-activite">Activité questionnaire</h3>
          @if (chargementRecommandation) {
            <p class="etat" role="status">Chargement des statistiques d'activité.</p>
          } @else if (erreurRecommandation) {
            <div class="etat-erreur">
              <p class="erreur" role="alert" aria-live="assertive">{{ erreurRecommandation }}</p>
              <button
                type="button"
                class="btn outline small"
                (click)="chargerRecommandation()"
                aria-label="Réessayer les statistiques d'activité"
              >
                Réessayer
              </button>
            </div>
          } @else {
            @if (recommandation; as r) {
              <div class="cartes">
                <div class="carte"><strong>{{ nombre(r.totalSoumissions) }}</strong><span>Soumissions</span></div>
                <div class="carte">
                  <strong>{{ nombre(r.utilisateursAyantSoumis) }}</strong><span>Utilisateurs ayant répondu</span>
                </div>
                <div class="carte"><strong>{{ nombre(r.soumissions7Jours) }}</strong><span>Soumissions (7 jours)</span></div>
                <div class="carte"><strong>{{ nombre(r.soumissions30Jours) }}</strong><span>Soumissions (30 jours)</span></div>
                <div class="carte">
                  <strong>{{ nombre(r.ponderationsPersonnalisees) }}</strong><span>Pondérations personnalisées</span>
                </div>
                <div class="carte">
                  <strong class="date">{{ formaterDate(r.derniereSoumission) }}</strong><span>Dernière soumission</span>
                </div>
              </div>
              <p class="note">Compteurs agrégés uniquement : aucune donnée personnelle n'est exposée.</p>
            }
          }
        </section>
      </div>
    </section>
  `,
  styles: [
    `
      .admin-card { background: var(--surface); border: 1px solid var(--line); border-radius: var(--radius); padding: 24px; }
      h2 { margin: 0 0 4px; font-size: 22px; }
      .hint { margin: 0; color: var(--muted); font-size: 14px; }
      .blocs { display: flex; flex-direction: column; gap: 22px; margin-top: 20px; }
      .bloc { border: 1px solid var(--line); border-radius: 12px; padding: 18px; }
      h3 { margin: 0 0 12px; font-size: 18px; color: var(--navy); }
      h4 { margin: 0 0 10px; font-size: 13px; text-transform: uppercase; letter-spacing: .04em; color: var(--muted); }
      .cartes { display: grid; grid-template-columns: repeat(auto-fit, minmax(150px, 1fr)); gap: 10px; }
      .carte { display: flex; flex-direction: column; gap: 3px; padding: 12px 14px; border: 1px solid var(--line); border-radius: 10px; background: #f8fafd; }
      .carte strong { font-size: 22px; letter-spacing: -.02em; color: var(--navy); }
      .carte strong.date { font-size: 15px; line-height: 1.9; }
      .carte span { font-size: 12.5px; color: var(--muted); }
      .repartitions { display: grid; grid-template-columns: repeat(auto-fit, minmax(230px, 1fr)); gap: 18px; margin-top: 18px; }
      .barre + .barre { margin-top: 10px; }
      .barre-tete { display: flex; justify-content: space-between; gap: 10px; font-size: 13px; margin-bottom: 4px; }
      .barre-tete span:last-child { color: var(--muted); font-variant-numeric: tabular-nums; }
      .barre-piste { height: 8px; border-radius: 999px; background: #e8eef8; overflow: hidden; }
      .barre-remplissage { display: block; height: 100%; border-radius: 999px; background: linear-gradient(90deg, var(--teal), var(--navy)); }
      .etat, .vide, .note { margin: 4px 0 0; color: var(--muted); font-size: 13.5px; }
      .etat-erreur { display: flex; flex-wrap: wrap; align-items: center; gap: 10px; }
      .erreur { margin: 0; color: #b00020; font-size: 14px; }
      .btn.small { padding: 8px 12px; font-size: 13px; border-radius: 9px; }
      @media (max-width: 620px) { .admin-card { padding: 16px; } .bloc { padding: 14px; } }
    `,
  ],
})
export class AdminStatistiquesComponent {
  private readonly service = inject(AdminStatistiquesService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly formateurNombre = new Intl.NumberFormat('fr-FR');

  utilisateurs: StatistiquesUtilisateurs | null = null;
  chargementUtilisateurs = false;
  erreurUtilisateurs = '';
  catalogue: StatistiquesCatalogue | null = null;
  chargementCatalogue = false;
  erreurCatalogue = '';
  recommandation: StatistiquesRecommandation | null = null;
  chargementRecommandation = false;
  erreurRecommandation = '';

  constructor() {
    this.chargerUtilisateurs();
    this.chargerCatalogue();
    this.chargerRecommandation();
  }

  chargerUtilisateurs(): void {
    this.chargementUtilisateurs = true;
    this.erreurUtilisateurs = '';
    this.service
      .utilisateurs()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((resultat) => {
        if (resultat.donnees) {
          this.utilisateurs = resultat.donnees;
        } else {
          this.utilisateurs = null;
          this.erreurUtilisateurs = messageErreurAdmin(
            resultat.erreur,
            'Impossible de charger les statistiques utilisateurs.',
          );
        }
        this.chargementUtilisateurs = false;
      });
  }

  chargerCatalogue(): void {
    this.chargementCatalogue = true;
    this.erreurCatalogue = '';
    this.service
      .catalogue()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((resultat) => {
        if (resultat.donnees) {
          this.catalogue = resultat.donnees;
        } else {
          this.catalogue = null;
          this.erreurCatalogue = messageErreurAdmin(
            resultat.erreur,
            'Impossible de charger les statistiques du catalogue.',
          );
        }
        this.chargementCatalogue = false;
      });
  }

  chargerRecommandation(): void {
    this.chargementRecommandation = true;
    this.erreurRecommandation = '';
    this.service
      .recommandation()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((resultat) => {
        if (resultat.donnees) {
          this.recommandation = resultat.donnees;
        } else {
          this.recommandation = null;
          this.erreurRecommandation = messageErreurAdmin(
            resultat.erreur,
            "Impossible de charger les statistiques d'activité.",
          );
        }
        this.chargementRecommandation = false;
      });
  }

  nombre(valeur: number): string {
    return this.formateurNombre.format(valeur ?? 0);
  }

  largeur(valeur: number, total: number): number {
    if (!Number.isFinite(total) || total <= 0) {
      return 0;
    }
    return Math.max(0, Math.min(100, Math.round((valeur / total) * 100)));
  }

  totalDomaines(domaines: RepartitionDomaine[]): number {
    return domaines.reduce((somme, domaine) => somme + (domaine.filieres ?? 0), 0);
  }

  repartitionRoles(u: StatistiquesUtilisateurs): LigneRepartition[] {
    return [
      { libelle: 'Étudiants', valeur: u.etudiants },
      { libelle: 'Admins', valeur: u.admins },
    ];
  }

  repartitionStatuts(u: StatistiquesUtilisateurs): LigneRepartition[] {
    return [
      { libelle: 'Actifs', valeur: u.comptesActifs },
      { libelle: 'Désactivés', valeur: u.comptesDesactives },
    ];
  }

  repartitionEcoles(c: StatistiquesCatalogue): LigneRepartition[] {
    return [
      { libelle: 'Publiques', valeur: c.ecolesPubliques },
      { libelle: 'Privées', valeur: c.ecolesPrivees },
    ];
  }

  libelleDomaine(code: string): string {
    return libelleDomaineCatalogue(code);
  }

  formaterDate(iso: string | null): string {
    if (!iso) {
      return 'Aucune soumission';
    }
    const date = new Date(iso);
    if (Number.isNaN(date.getTime())) {
      return 'Aucune soumission';
    }
    const jour = date.toLocaleDateString('fr-FR', { timeZone: 'UTC' });
    const heure = date.toLocaleTimeString('fr-FR', { timeZone: 'UTC', hour: '2-digit', minute: '2-digit' });
    return `${jour} à ${heure}`;
  }
}
