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
          <p class="eyebrow">Vue d'ensemble</p>
          <h2>Statistiques</h2>
          <p class="hint">Vue d'ensemble des comptes, du catalogue et de l'activité questionnaire.</p>
        </div>
        <button type="button" class="btn outline small" (click)="actualiser()">Actualiser</button>
      </header>

      <div class="blocs">
        <section class="bloc" id="bloc-utilisateurs" aria-labelledby="titre-utilisateurs">
          <header class="bloc-head">
            <span class="bloc-icone" aria-hidden="true">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                <path d="M16 20v-1.5a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4V20" /><circle cx="9" cy="7" r="3.2" />
                <path d="M22 20v-1.5a4 4 0 0 0-3-3.87" /><path d="M16.5 4.1a3.2 3.2 0 0 1 0 5.8" />
              </svg>
            </span>
            <div>
              <h3 id="titre-utilisateurs">Utilisateurs</h3>
              <p class="bloc-sous">Comptes, rôles et inscriptions récentes</p>
            </div>
          </header>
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
              <div class="kpis">
                <article class="kpi kpi-navy">
                  <span class="kpi-label">Comptes au total</span>
                  <strong>{{ nombre(u.totalUtilisateurs) }}</strong>
                  <span class="kpi-meta">Tous rôles confondus</span>
                </article>
                <article class="kpi kpi-teal">
                  <span class="kpi-label">Étudiants</span>
                  <strong>{{ nombre(u.etudiants) }}</strong>
                  <span class="kpi-meta">{{ pourcentage(u.etudiants, u.totalUtilisateurs) }} % des comptes</span>
                </article>
                <article class="kpi kpi-indigo">
                  <span class="kpi-label">Admins</span>
                  <strong>{{ nombre(u.admins) }}</strong>
                  <span class="kpi-meta">{{ pourcentage(u.admins, u.totalUtilisateurs) }} % des comptes</span>
                </article>
                <article class="kpi kpi-green">
                  <span class="kpi-label">Comptes actifs</span>
                  <strong>{{ nombre(u.comptesActifs) }}</strong>
                  <span class="kpi-meta">{{ pourcentage(u.comptesActifs, u.totalUtilisateurs) }} % des comptes</span>
                </article>
                <article class="kpi kpi-rose">
                  <span class="kpi-label">Comptes désactivés</span>
                  <strong>{{ nombre(u.comptesDesactives) }}</strong>
                  <span class="kpi-meta">{{ pourcentage(u.comptesDesactives, u.totalUtilisateurs) }} % des comptes</span>
                </article>
                <article class="kpi kpi-amber">
                  <span class="kpi-label">Nouveaux (7 jours)</span>
                  <strong>{{ nombre(u.nouveaux7Jours) }}</strong>
                  <span class="kpi-meta">Inscriptions récentes</span>
                </article>
                <article class="kpi kpi-teal">
                  <span class="kpi-label">Nouveaux (30 jours)</span>
                  <strong>{{ nombre(u.nouveaux30Jours) }}</strong>
                  <span class="kpi-meta">Sur 30 jours</span>
                </article>
              </div>

              <div class="repartitions">
                <div class="panneau">
                  <h4>Rôles</h4>
                  <div class="donut-range">
                    <div
                      class="donut"
                      [style.background]="styleDonut(u.etudiants, u.totalUtilisateurs)"
                      role="img"
                      [attr.aria-label]="legendeDonut('Étudiants', u.etudiants, u.totalUtilisateurs)"
                    >
                      <span>{{ pourcentage(u.etudiants, u.totalUtilisateurs) }}%</span>
                    </div>
                    <ul class="legende">
                      <li><i class="puce puce-teal"></i><span>Étudiants</span><strong>{{ nombre(u.etudiants) }}</strong></li>
                      <li><i class="puce puce-navy"></i><span>Admins</span><strong>{{ nombre(u.admins) }}</strong></li>
                    </ul>
                  </div>
                </div>
                <div class="panneau">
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
                <div class="panneau">
                  <h4>Nouveaux comptes</h4>
                  <div class="barre">
                    <div class="barre-tete"><span>7 derniers jours</span><span>{{ nombre(u.nouveaux7Jours) }}</span></div>
                    <div class="barre-piste" aria-hidden="true">
                      <span
                        class="barre-remplissage"
                        [style.width.%]="largeurRelative(u.nouveaux7Jours, u.nouveaux30Jours)"
                      ></span>
                    </div>
                  </div>
                  <div class="barre">
                    <div class="barre-tete"><span>30 derniers jours</span><span>{{ nombre(u.nouveaux30Jours) }}</span></div>
                    <div class="barre-piste" aria-hidden="true">
                      <span
                        class="barre-remplissage"
                        [style.width.%]="largeurRelative(u.nouveaux30Jours, u.nouveaux30Jours)"
                      ></span>
                    </div>
                  </div>
                </div>
              </div>
            }
          }
        </section>

        <section class="bloc" id="bloc-catalogue" aria-labelledby="titre-catalogue">
          <header class="bloc-head">
            <span class="bloc-icone" aria-hidden="true">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                <path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20" />
                <path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2Z" />
              </svg>
            </span>
            <div>
              <h3 id="titre-catalogue">Catalogue</h3>
              <p class="bloc-sous">Écoles, filières et formations référencées</p>
            </div>
          </header>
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
              <div class="kpis">
                <article class="kpi kpi-navy">
                  <span class="kpi-label">Écoles</span>
                  <strong>{{ nombre(c.totalEcoles) }}</strong>
                  <span class="kpi-meta">Établissements référencés</span>
                </article>
                <article class="kpi kpi-teal">
                  <span class="kpi-label">Écoles publiques</span>
                  <strong>{{ nombre(c.ecolesPubliques) }}</strong>
                  <span class="kpi-meta">{{ pourcentage(c.ecolesPubliques, c.totalEcoles) }} % des écoles</span>
                </article>
                <article class="kpi kpi-indigo">
                  <span class="kpi-label">Écoles privées</span>
                  <strong>{{ nombre(c.ecolesPrivees) }}</strong>
                  <span class="kpi-meta">{{ pourcentage(c.ecolesPrivees, c.totalEcoles) }} % des écoles</span>
                </article>
                <article class="kpi kpi-green">
                  <span class="kpi-label">Filières</span>
                  <strong>{{ nombre(c.totalFilieres) }}</strong>
                  <span class="kpi-meta">Parcours disponibles</span>
                </article>
                <article class="kpi kpi-amber">
                  <span class="kpi-label">Formations</span>
                  <strong>{{ nombre(c.totalFormations) }}</strong>
                  <span class="kpi-meta">Offres de formation</span>
                </article>
                <article class="kpi kpi-rose">
                  <span class="kpi-label">Formations avec critère</span>
                  <strong>{{ nombre(c.formationsAvecCritere) }}</strong>
                  <span class="kpi-meta">{{ pourcentage(c.formationsAvecCritere, c.totalFormations) }} % des formations</span>
                </article>
              </div>

              <div class="repartitions">
                <div class="panneau">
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

                <div class="panneau">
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

                <div class="panneau">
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
          <header class="bloc-head">
            <span class="bloc-icone" aria-hidden="true">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                <path d="M3 3v18h18" /><path d="m7 14 4-4 3 3 5-6" />
              </svg>
            </span>
            <div>
              <h3 id="titre-activite">Activité questionnaire</h3>
              <p class="bloc-sous">Participation et volume de soumissions</p>
            </div>
          </header>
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
              <div class="kpis">
                <article class="kpi kpi-navy">
                  <span class="kpi-label">Soumissions</span>
                  <strong>{{ nombre(r.totalSoumissions) }}</strong>
                  <span class="kpi-meta">Total enregistré</span>
                </article>
                <article class="kpi kpi-teal">
                  <span class="kpi-label">Utilisateurs ayant répondu</span>
                  <strong>{{ nombre(r.utilisateursAyantSoumis) }}</strong>
                  <span class="kpi-meta">Comptes distincts</span>
                </article>
                <article class="kpi kpi-green">
                  <span class="kpi-label">Soumissions (7 jours)</span>
                  <strong>{{ nombre(r.soumissions7Jours) }}</strong>
                  <span class="kpi-meta">Cette semaine</span>
                </article>
                <article class="kpi kpi-indigo">
                  <span class="kpi-label">Soumissions (30 jours)</span>
                  <strong>{{ nombre(r.soumissions30Jours) }}</strong>
                  <span class="kpi-meta">Ce mois</span>
                </article>
                <article class="kpi kpi-amber">
                  <span class="kpi-label">Pondérations personnalisées</span>
                  <strong>{{ nombre(r.ponderationsPersonnalisees) }}</strong>
                  <span class="kpi-meta">Questionnaires ajustés</span>
                </article>
                <article class="kpi kpi-rose">
                  <span class="kpi-label">Dernière soumission</span>
                  <strong class="date">{{ formaterDate(r.derniereSoumission) }}</strong>
                  <span class="kpi-meta">Dernière activité</span>
                </article>
              </div>

              <div class="repartitions">
                <div class="panneau">
                  <h4>Rythme des soumissions</h4>
                  <div class="barre">
                    <div class="barre-tete"><span>7 derniers jours</span><span>{{ nombre(r.soumissions7Jours) }}</span></div>
                    <div class="barre-piste" aria-hidden="true">
                      <span
                        class="barre-remplissage"
                        [style.width.%]="largeur(r.soumissions7Jours, r.totalSoumissions)"
                      ></span>
                    </div>
                  </div>
                  <div class="barre">
                    <div class="barre-tete"><span>30 derniers jours</span><span>{{ nombre(r.soumissions30Jours) }}</span></div>
                    <div class="barre-piste" aria-hidden="true">
                      <span
                        class="barre-remplissage"
                        [style.width.%]="largeur(r.soumissions30Jours, r.totalSoumissions)"
                      ></span>
                    </div>
                  </div>
                  <div class="barre">
                    <div class="barre-tete"><span>Total</span><span>{{ nombre(r.totalSoumissions) }}</span></div>
                    <div class="barre-piste" aria-hidden="true">
                      <span class="barre-remplissage" [style.width.%]="largeur(r.totalSoumissions, r.totalSoumissions)"></span>
                    </div>
                  </div>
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
      .admin-card {
        background: var(--surface); border: 1px solid var(--line); border-radius: var(--radius); padding: 26px;
        box-shadow: 0 12px 30px -28px rgba(14, 31, 77, .45);
      }
      .card-head { display: flex; flex-wrap: wrap; align-items: flex-start; justify-content: space-between; gap: 14px; }
      .eyebrow { margin: 0 0 4px; color: var(--teal-dark); font-size: 11px; font-weight: 700; letter-spacing: .1em; text-transform: uppercase; }
      h2 { margin: 0 0 4px; font-size: 24px; letter-spacing: -.02em; }
      .hint { margin: 0; color: var(--muted); font-size: 14px; }
      .blocs { display: flex; flex-direction: column; gap: 20px; margin-top: 22px; }
      .bloc { border: 1px solid var(--line); border-radius: 16px; padding: 20px; background: linear-gradient(180deg, #fbfcff 0%, #fff 48%); }
      .bloc-head { display: flex; align-items: center; gap: 12px; margin-bottom: 16px; }
      .bloc-icone {
        width: 40px; height: 40px; border-radius: 12px; display: grid; place-items: center; flex: none;
        background: #eaf7fb; color: var(--teal-dark);
      }
      .bloc-icone svg { width: 20px; height: 20px; }
      h3 { margin: 0; font-size: 17px; color: var(--navy); }
      .bloc-sous { margin: 2px 0 0; font-size: 12.5px; color: var(--muted); }
      h4 { margin: 0 0 12px; font-size: 12px; text-transform: uppercase; letter-spacing: .06em; color: var(--muted); }
      .kpis { display: grid; grid-template-columns: repeat(auto-fit, minmax(160px, 1fr)); gap: 12px; }
      .kpi {
        position: relative; overflow: hidden; display: flex; flex-direction: column; gap: 4px;
        padding: 15px 16px 14px 19px; border: 1px solid var(--line); border-radius: 14px; background: #fff;
        box-shadow: 0 1px 2px rgba(14, 31, 77, .04);
      }
      .kpi::before { content: ''; position: absolute; left: 0; top: 0; bottom: 0; width: 4px; background: var(--accent, var(--teal)); }
      .kpi-navy { --accent: var(--navy); }
      .kpi-teal { --accent: var(--teal); }
      .kpi-indigo { --accent: #4f5bd5; }
      .kpi-green { --accent: #1f9d6b; }
      .kpi-rose { --accent: #c2415d; }
      .kpi-amber { --accent: #c98a12; }
      .kpi-label { font-size: 12.5px; font-weight: 600; color: var(--muted); }
      .kpi strong { font-size: 26px; letter-spacing: -.03em; color: var(--navy); line-height: 1.15; font-variant-numeric: tabular-nums; }
      .kpi strong.date { font-size: 15px; line-height: 1.6; letter-spacing: -.01em; }
      .kpi-meta { font-size: 11.5px; color: var(--muted); opacity: .9; }
      .repartitions { display: grid; grid-template-columns: repeat(auto-fit, minmax(230px, 1fr)); gap: 14px; margin-top: 16px; }
      .panneau { border: 1px solid var(--line); border-radius: 12px; padding: 14px 16px; background: #fff; }
      .donut-range { display: flex; align-items: center; gap: 18px; flex-wrap: wrap; }
      .donut {
        position: relative; width: 112px; height: 112px; border-radius: 50%; display: grid; place-items: center; flex: none;
      }
      .donut::after { content: ''; position: absolute; inset: 13px; border-radius: 50%; background: #fff; }
      .donut span { position: relative; z-index: 1; font-size: 20px; font-weight: 800; color: var(--navy); letter-spacing: -.02em; }
      .legende { list-style: none; margin: 0; padding: 0; display: flex; flex-direction: column; gap: 8px; font-size: 13px; flex: 1; min-width: 130px; }
      .legende li { display: flex; align-items: center; gap: 8px; color: var(--muted); }
      .legende strong { margin-left: auto; color: var(--navy); font-variant-numeric: tabular-nums; }
      .puce { width: 9px; height: 9px; border-radius: 3px; flex: none; }
      .puce-teal { background: var(--teal); }
      .puce-navy { background: var(--navy); }
      .barre + .barre { margin-top: 10px; }
      .barre-tete { display: flex; justify-content: space-between; gap: 10px; font-size: 13px; margin-bottom: 5px; }
      .barre-tete span:last-child { color: var(--navy); font-weight: 600; font-variant-numeric: tabular-nums; }
      .barre-piste { height: 9px; border-radius: 999px; background: #e9eff9; overflow: hidden; }
      .barre-remplissage {
        display: block; height: 100%; border-radius: 999px;
        background: linear-gradient(90deg, var(--teal), var(--navy)); transition: width .4s ease;
      }
      .etat, .vide, .note { margin: 4px 0 0; color: var(--muted); font-size: 13.5px; }
      .etat-erreur { display: flex; flex-wrap: wrap; align-items: center; gap: 10px; }
      .erreur { margin: 0; color: #b00020; font-size: 14px; }
      .btn.small { padding: 8px 12px; font-size: 13px; border-radius: 9px; }
      @media (max-width: 620px) {
        .admin-card { padding: 16px; }
        .bloc { padding: 14px; }
      }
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
    this.actualiser();
  }

  actualiser(): void {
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

  largeurRelative(valeur: number, maximum: number): number {
    return this.largeur(valeur, maximum || 1);
  }

  pourcentage(valeur: number, total: number): number {
    return this.largeur(valeur, total);
  }

  styleDonut(valeur: number, total: number): string {
    const p = this.pourcentage(valeur, total);
    return `conic-gradient(var(--teal) 0% ${p}%, #e9eff9 ${p}% 100%)`;
  }

  legendeDonut(libelle: string, valeur: number, total: number): string {
    return `${libelle} : ${this.nombre(valeur)} sur ${this.nombre(total)} (${this.pourcentage(valeur, total)} %)`;
  }

  totalDomaines(domaines: RepartitionDomaine[]): number {
    return domaines.reduce((somme, domaine) => somme + (domaine.filieres ?? 0), 0);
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
