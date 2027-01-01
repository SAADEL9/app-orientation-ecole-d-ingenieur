import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import {
  AdminCatalogueService,
  CritereAdmissionAdminRequest,
  FiliereAdminDetail,
  FormationAdmin,
  FormationAdminRequest,
} from './admin-catalogue.service';
import { messageErreurAdmin } from './admin-errors';
import { libelleDomaine, MATIERES_SUGGESTIONS } from './domaines-admin';

interface FormulaireFormation {
  nom: string;
  niveau: string;
  duree: number | null;
  description: string;
  alternance: boolean;
}

interface FormulaireCritere {
  moyenneMin: number | null;
  matieresCle: string[];
}

@Component({
  selector: 'app-admin-filiere-detail',
  standalone: true,
  imports: [FormsModule, RouterLink],
  template: `
    <section class="admin-card">
      <a class="retour" routerLink="/admin/catalogue/filieres">← Retour aux filières</a>

      <p class="succes" role="status" aria-live="polite">{{ succes }}</p>
      <p class="erreur" role="alert" aria-live="assertive">{{ erreur }}</p>

      @if (loading && !filiere) {
        <p class="etat">Chargement de la filière…</p>
      } @else if (erreur && !filiere) {
        <div class="etat">
          <button type="button" class="btn outline" (click)="charger()">Réessayer</button>
        </div>
      } @else if (filiere) {
        <header class="head">
          <div>
            <h2>{{ filiere.nom }}</h2>
            <p class="hint">{{ filiere.ecole.nom }} — {{ filiere.ecole.ville }}</p>
            <div class="badges">
              @for (domaine of filiere.domaines; track domaine) {
                <span class="badge">{{ libelleDomaine(domaine) }}</span>
              }
            </div>
          </div>
          <button type="button" class="btn primary" (click)="ouvrirCreationFormation()" [disabled]="formationEnCours || critereEnCours">
            Ajouter une formation
          </button>
        </header>

        @if (formationVisible) {
          <form class="form" (ngSubmit)="enregistrerFormation()" novalidate>
            <h3>{{ formationEditionId === null ? 'Nouvelle formation' : 'Modifier la formation' }}</h3>
            <div class="grid">
              <div class="champ">
                <label for="formation-nom">Nom *</label>
                <input id="formation-nom" name="nom" type="text" maxlength="150" [(ngModel)]="formationForm.nom" required />
              </div>
              <div class="champ">
                <label for="formation-niveau">Niveau</label>
                <input id="formation-niveau" name="niveau" type="text" maxlength="100" [(ngModel)]="formationForm.niveau" />
              </div>
              <div class="champ">
                <label for="formation-duree">Durée (années)</label>
                <input id="formation-duree" name="duree" type="number" min="1" step="1" [(ngModel)]="formationForm.duree" />
              </div>
              <div class="champ">
                <label for="formation-description">Description</label>
                <textarea id="formation-description" name="description" rows="3" maxlength="2000" [(ngModel)]="formationForm.description"></textarea>
              </div>
            </div>
            <label class="case" for="formation-alternance">
              <input id="formation-alternance" name="alternance" type="checkbox" [(ngModel)]="formationForm.alternance" />
              <span>Formation proposée en alternance</span>
            </label>
            <p class="erreur" role="alert" aria-live="assertive">{{ erreurFormation }}</p>
            <div class="actions">
              <button type="submit" class="btn primary" [disabled]="formationEnCours">
                {{ formationEnCours ? 'Enregistrement…' : (formationEditionId === null ? 'Créer la formation' : 'Enregistrer') }}
              </button>
              <button type="button" class="btn ghost" (click)="annulerFormation()" [disabled]="formationEnCours">Annuler</button>
            </div>
          </form>
        }

        <p class="erreur" role="alert" aria-live="assertive">{{ erreurSuppressionFormation }}</p>

        @if (filiere.formations.length === 0) {
          <p class="etat">Aucune formation enregistrée pour cette filière.</p>
        } @else {
          @for (formation of filiere.formations; track formation.id) {
            <article class="formation">
              <header class="formation-head">
                <div>
                  <h3>{{ formation.nom }}</h3>
                  <p class="meta">
                    @if (formation.niveau) { <span>{{ formation.niveau }}</span> }
                    @if (formation.duree) { <span>{{ formation.duree }} an(s)</span> }
                    @if (formation.alternance) { <span class="badge">Alternance</span> }
                  </p>
                  @if (formation.description) {
                    <p class="description">{{ formation.description }}</p>
                  }
                </div>
                <div class="formation-actions">
                  @if (confirmationFormationId === formation.id) {
                    <div class="confirmation" role="group" [attr.aria-label]="'Confirmer la suppression de ' + formation.nom">
                      <span>Supprimer « {{ formation.nom }} » ?</span>
                      <button type="button" class="btn danger small" (click)="confirmerSuppressionFormation(formation)" [disabled]="suppressionFormationEnCours">
                        {{ suppressionFormationEnCours ? 'Suppression…' : 'Confirmer' }}
                      </button>
                      <button type="button" class="btn ghost small" (click)="annulerSuppressionFormation()" [disabled]="suppressionFormationEnCours">Annuler</button>
                    </div>
                  } @else {
                    <button type="button" class="btn ghost small" (click)="ouvrirEditionFormation(formation)" [disabled]="formationEnCours || critereEnCours">Modifier</button>
                    <button type="button" class="btn ghost small danger-texte" (click)="demanderSuppressionFormation(formation)" [disabled]="formationEnCours || critereEnCours">Supprimer</button>
                  }
                </div>
              </header>

              <div class="critere">
                @if (formation.critere) {
                  <p>
                    <strong>Critère d'admission :</strong>
                    @if (formation.critere.moyenneMin !== null && formation.critere.moyenneMin !== undefined) {
                      moyenne minimale {{ formation.critere.moyenneMin }}/20
                    } @else {
                      moyenne minimale non définie
                    }
                  </p>
                  <p>
                    <strong>Matières clés :</strong>
                    @if (formation.critere.matieresCle.length) {
                      {{ formation.critere.matieresCle.join(', ') }}
                    } @else {
                      aucune
                    }
                  </p>
                } @else {
                  <p>Aucun critère d'admission défini.</p>
                }

                <p class="erreur" role="alert" aria-live="assertive">{{ erreurSuppressionCritere }}</p>

                <div class="critere-actions">
                  @if (critereVisible && critereFormationId === formation.id) {
                    <form class="critere-form" (ngSubmit)="enregistrerCritere(formation)" novalidate>
                      <div class="champ champ-inline">
                        <label [for]="'critere-moyenne-' + formation.id">Moyenne minimale (0 à 20)</label>
                        <input [id]="'critere-moyenne-' + formation.id" name="moyenneMin" type="number" min="0" max="20" step="0.01" [(ngModel)]="critereForm.moyenneMin" />
                      </div>
                      <div class="matieres">
                        <span class="matieres-label">Matières clés</span>
                        <div class="chips">
                          @for (matiere of critereForm.matieresCle; track matiere) {
                            <span class="chip">
                              {{ matiere }}
                              <button type="button" class="chip-remove" [attr.aria-label]="'Retirer ' + matiere" (click)="retirerMatiere(matiere)">×</button>
                            </span>
                          }
                          @if (critereForm.matieresCle.length === 0) {
                            <span class="hint">Aucune matière sélectionnée.</span>
                          }
                        </div>
                        <div class="matiere-ajout">
                          <label class="sr-only" [for]="'critere-matiere-' + formation.id">Ajouter une matière clé</label>
                          <input [id]="'critere-matiere-' + formation.id" name="nouvelleMatiere" type="text" maxlength="60" placeholder="Ex. Mathématiques" [(ngModel)]="nouvelleMatiere" />
                          <button type="button" class="btn ghost small" (click)="ajouterMatiere()">Ajouter</button>
                        </div>
                        @if (suggestionsDisponibles.length) {
                          <div class="suggestions">
                            <span class="hint">Suggestions :</span>
                            @for (suggestion of suggestionsDisponibles; track suggestion) {
                              <button type="button" class="btn ghost small" (click)="ajouterSuggestion(suggestion)">{{ suggestion }}</button>
                            }
                          </div>
                        }
                      </div>
                      <p class="erreur" role="alert" aria-live="assertive">{{ erreurCritere }}</p>
                      <div class="actions">
                        <button type="submit" class="btn primary small" [disabled]="critereEnCours">
                          {{ critereEnCours ? 'Enregistrement…' : "Enregistrer le critère" }}
                        </button>
                        <button type="button" class="btn ghost small" (click)="annulerCritere()" [disabled]="critereEnCours">Annuler</button>
                      </div>
                    </form>
                  } @else if (formation.critere) {
                    <button type="button" class="btn ghost small" (click)="ouvrirCritere(formation)" [disabled]="formationEnCours || critereEnCours">Modifier le critère</button>
                    @if (confirmationCritereFormationId === formation.id) {
                      <div class="confirmation" role="group" [attr.aria-label]="'Confirmer la suppression du critère de ' + formation.nom">
                        <span>Supprimer le critère ?</span>
                        <button type="button" class="btn danger small" (click)="confirmerSuppressionCritere(formation)" [disabled]="suppressionCritereEnCours">
                          {{ suppressionCritereEnCours ? 'Suppression…' : 'Confirmer' }}
                        </button>
                        <button type="button" class="btn ghost small" (click)="annulerSuppressionCritere()" [disabled]="suppressionCritereEnCours">Annuler</button>
                      </div>
                    } @else {
                      <button type="button" class="btn ghost small danger-texte" (click)="demanderSuppressionCritere(formation)" [disabled]="formationEnCours || critereEnCours">Supprimer le critère</button>
                    }
                  } @else {
                    <button type="button" class="btn ghost small" (click)="ouvrirCritere(formation)" [disabled]="formationEnCours || critereEnCours">Définir le critère</button>
                  }
                </div>
              </div>
            </article>
          }
        }
      }
    </section>
  `,
  styles: [
    `
      .admin-card { background: var(--surface); border: 1px solid var(--line); border-radius: var(--radius); padding: 24px; }
      .retour { display: inline-block; margin-bottom: 12px; color: var(--teal-dark); font-weight: 600; font-size: 14px; }
      .head { display: flex; flex-wrap: wrap; align-items: flex-start; justify-content: space-between; gap: 14px; margin-top: 6px; }
      h2 { margin: 0 0 4px; font-size: 22px; }
      h3 { margin: 0; font-size: 17px; }
      .hint { margin: 0; color: var(--muted); font-size: 14px; }
      .succes { margin: 12px 0 0; color: #136a52; font-size: 14px; font-weight: 600; }
      .succes:empty, .erreur:empty { display: none; }
      .erreur { margin: 10px 0 0; color: #b00020; font-size: 14px; }
      .badges { display: flex; flex-wrap: wrap; gap: 6px; margin-top: 8px; }
      .badge { padding: 3px 8px; border-radius: 999px; background: #eaf7fb; color: var(--teal-dark); font-size: 12px; font-weight: 600; }
      .form, .critere-form { margin-top: 16px; padding: 16px; border: 1px solid var(--line); border-radius: 12px; background: #f8faff; }
      .grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(210px, 1fr)); gap: 12px; margin-top: 12px; }
      .champ { display: flex; flex-direction: column; gap: 6px; }
      .champ-inline { max-width: 260px; }
      label { font-size: 13px; font-weight: 600; color: var(--muted); }
      input[type='text'], input[type='number'], textarea, select { padding: 9px 11px; border: 1px solid var(--line); border-radius: 10px; font: inherit; background: #fff; color: var(--text); }
      textarea { resize: vertical; }
      .case { display: flex; align-items: center; gap: 8px; margin-top: 12px; color: var(--text); font-weight: 500; }
      .actions, .formation-actions, .critere-actions { display: flex; flex-wrap: wrap; align-items: center; gap: 8px; margin-top: 10px; }
      .btn.small { padding: 8px 12px; font-size: 13px; border-radius: 9px; }
      .btn.danger { background: #b00020; color: #fff; }
      .danger-texte { color: #b00020; }
      .formation { margin-top: 18px; padding: 16px; border: 1px solid var(--line); border-radius: 12px; }
      .formation-head { display: flex; flex-wrap: wrap; align-items: flex-start; justify-content: space-between; gap: 10px; }
      .formation-actions { margin-top: 0; }
      .meta { display: flex; flex-wrap: wrap; align-items: center; gap: 8px; margin: 4px 0 0; color: var(--muted); font-size: 13px; }
      .description { margin: 8px 0 0; font-size: 14px; color: var(--muted); }
      .critere { margin-top: 12px; padding-top: 12px; border-top: 1px dashed var(--line); font-size: 14px; }
      .critere p { margin: 4px 0; }
      .matieres { margin-top: 10px; }
      .matieres-label { display: block; font-size: 13px; font-weight: 600; color: var(--muted); margin-bottom: 6px; }
      .chips { display: flex; flex-wrap: wrap; gap: 6px; margin-bottom: 8px; }
      .chip { display: inline-flex; align-items: center; gap: 4px; padding: 3px 8px; border-radius: 999px; background: var(--mint); color: var(--navy); font-size: 13px; font-weight: 600; }
      .chip-remove { border: 0; background: transparent; color: var(--navy); font-size: 15px; line-height: 1; padding: 0 2px; }
      .matiere-ajout { display: flex; gap: 8px; flex-wrap: wrap; }
      .suggestions { display: flex; flex-wrap: wrap; align-items: center; gap: 6px; margin-top: 8px; }
      .confirmation { display: flex; flex-wrap: wrap; align-items: center; gap: 8px; font-size: 13px; }
      .etat { margin: 18px 0 0; color: var(--muted); }
      .sr-only { position: absolute; width: 1px; height: 1px; padding: 0; margin: -1px; overflow: hidden; clip: rect(0, 0, 0, 0); white-space: nowrap; border: 0; }
    `,
  ],
})
export class AdminFiliereDetailComponent implements OnInit {
  private readonly service = inject(AdminCatalogueService);
  private readonly route = inject(ActivatedRoute);

  readonly libelleDomaine = libelleDomaine;

  filiereId: number | null = null;
  filiere: FiliereAdminDetail | null = null;
  loading = true;
  erreur = '';
  succes = '';

  formationVisible = false;
  formationEditionId: number | null = null;
  formationForm: FormulaireFormation = formationVide();
  formationEnCours = false;
  erreurFormation = '';
  confirmationFormationId: number | null = null;
  suppressionFormationEnCours = false;
  erreurSuppressionFormation = '';

  critereVisible = false;
  critereFormationId: number | null = null;
  critereForm: FormulaireCritere = critereVide();
  nouvelleMatiere = '';
  critereEnCours = false;
  erreurCritere = '';
  confirmationCritereFormationId: number | null = null;
  suppressionCritereEnCours = false;
  erreurSuppressionCritere = '';

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    if (!Number.isInteger(id) || id <= 0) {
      this.loading = false;
      this.erreur = 'Identifiant de filière invalide.';
      return;
    }
    this.filiereId = id;
    void this.charger();
  }

  get suggestionsDisponibles(): string[] {
    return MATIERES_SUGGESTIONS.filter((suggestion) => !this.critereForm.matieresCle.includes(suggestion));
  }

  async charger(): Promise<void> {
    if (this.filiereId === null) {
      return;
    }
    this.loading = true;
    this.erreur = '';
    try {
      this.filiere = await firstValueFrom(this.service.filiere(this.filiereId));
    } catch (error) {
      this.filiere = null;
      this.erreur = messageErreurAdmin(error, 'Impossible de charger la filière.');
    } finally {
      this.loading = false;
    }
  }

  ouvrirCreationFormation(): void {
    this.formationEditionId = null;
    this.formationForm = formationVide();
    this.formationVisible = true;
    this.erreurFormation = '';
    this.confirmationFormationId = null;
    this.erreurSuppressionFormation = '';
    this.fermerCritere();
    this.succes = '';
  }

  ouvrirEditionFormation(formation: FormationAdmin): void {
    this.formationEditionId = formation.id;
    this.formationForm = {
      nom: formation.nom,
      niveau: formation.niveau ?? '',
      duree: formation.duree,
      description: formation.description ?? '',
      alternance: formation.alternance === true,
    };
    this.formationVisible = true;
    this.erreurFormation = '';
    this.confirmationFormationId = null;
    this.erreurSuppressionFormation = '';
    this.fermerCritere();
    this.succes = '';
  }

  annulerFormation(): void {
    this.formationVisible = false;
    this.formationEditionId = null;
    this.formationForm = formationVide();
    this.erreurFormation = '';
  }

  async enregistrerFormation(): Promise<void> {
    if (this.filiereId === null) {
      return;
    }
    this.erreurFormation = '';
    this.succes = '';
    const validation = this.validerFormation();
    if (validation) {
      this.erreurFormation = validation;
      return;
    }
    this.formationEnCours = true;
    const requete = this.versRequeteFormation();
    try {
      if (this.formationEditionId === null) {
        await firstValueFrom(this.service.creerFormation(this.filiereId, requete));
        this.succes = 'Formation créée avec succès.';
      } else {
        await firstValueFrom(this.service.modifierFormation(this.formationEditionId, requete));
        this.succes = 'Formation modifiée avec succès.';
      }
      this.formationVisible = false;
      this.formationEditionId = null;
      await this.charger();
    } catch (error) {
      this.erreurFormation = messageErreurAdmin(error, "Impossible d'enregistrer la formation.");
    } finally {
      this.formationEnCours = false;
    }
  }

  demanderSuppressionFormation(formation: FormationAdmin): void {
    this.confirmationFormationId = formation.id;
    this.erreurSuppressionFormation = '';
    this.succes = '';
  }

  annulerSuppressionFormation(): void {
    this.confirmationFormationId = null;
    this.erreurSuppressionFormation = '';
  }

  async confirmerSuppressionFormation(formation: FormationAdmin): Promise<void> {
    this.suppressionFormationEnCours = true;
    this.erreurSuppressionFormation = '';
    this.succes = '';
    try {
      await firstValueFrom(this.service.supprimerFormation(formation.id));
      this.confirmationFormationId = null;
      if (this.critereFormationId === formation.id) {
        this.fermerCritere();
      }
      if (this.formationEditionId === formation.id) {
        this.annulerFormation();
      }
      this.succes = `Formation « ${formation.nom} » supprimée.`;
      await this.charger();
    } catch (error) {
      this.erreurSuppressionFormation = messageErreurAdmin(error, 'Impossible de supprimer cette formation.');
    } finally {
      this.suppressionFormationEnCours = false;
    }
  }

  ouvrirCritere(formation: FormationAdmin): void {
    this.critereFormationId = formation.id;
    this.critereForm = {
      moyenneMin: formation.critere?.moyenneMin ?? null,
      matieresCle: [...(formation.critere?.matieresCle ?? [])],
    };
    this.nouvelleMatiere = '';
    this.critereVisible = true;
    this.erreurCritere = '';
    this.confirmationCritereFormationId = null;
    this.erreurSuppressionCritere = '';
    this.formationVisible = false;
    this.erreurFormation = '';
    this.succes = '';
  }

  fermerCritere(): void {
    this.critereVisible = false;
    this.critereFormationId = null;
    this.critereForm = critereVide();
    this.nouvelleMatiere = '';
    this.erreurCritere = '';
    this.confirmationCritereFormationId = null;
    this.erreurSuppressionCritere = '';
  }

  annulerCritere(): void {
    this.fermerCritere();
  }

  ajouterMatiere(): void {
    this.erreurCritere = '';
    const matiere = this.nouvelleMatiere.trim();
    if (!matiere) {
      this.erreurCritere = 'La matière clé ne peut pas être vide.';
      return;
    }
    if (matiere.length > 60) {
      this.erreurCritere = 'Une matière clé ne doit pas dépasser 60 caractères.';
      return;
    }
    if (this.critereForm.matieresCle.includes(matiere)) {
      this.erreurCritere = 'Cette matière clé est déjà présente.';
      return;
    }
    if (this.critereForm.matieresCle.length >= 10) {
      this.erreurCritere = '10 matières clés au maximum.';
      return;
    }
    this.critereForm.matieresCle = [...this.critereForm.matieresCle, matiere];
    this.nouvelleMatiere = '';
  }

  ajouterSuggestion(matiere: string): void {
    this.erreurCritere = '';
    if (this.critereForm.matieresCle.includes(matiere)) {
      return;
    }
    if (this.critereForm.matieresCle.length >= 10) {
      this.erreurCritere = '10 matières clés au maximum.';
      return;
    }
    this.critereForm.matieresCle = [...this.critereForm.matieresCle, matiere];
  }

  retirerMatiere(matiere: string): void {
    this.critereForm.matieresCle = this.critereForm.matieresCle.filter((candidate) => candidate !== matiere);
    this.erreurCritere = '';
  }

  async enregistrerCritere(formation: FormationAdmin): Promise<void> {
    this.erreurCritere = '';
    this.succes = '';
    const validation = this.validerCritere();
    if (validation) {
      this.erreurCritere = validation;
      return;
    }
    this.critereEnCours = true;
    const requete: CritereAdmissionAdminRequest = {
      moyenneMin: this.critereForm.moyenneMin === null || this.critereForm.moyenneMin === undefined
        ? null
        : Number(this.critereForm.moyenneMin),
      matieresCle: [...this.critereForm.matieresCle],
    };
    try {
      await firstValueFrom(this.service.enregistrerCritere(formation.id, requete));
      this.fermerCritere();
      this.succes = "Critère d'admission enregistré.";
      await this.charger();
    } catch (error) {
      this.erreurCritere = messageErreurAdmin(error, "Impossible d'enregistrer le critère d'admission.");
    } finally {
      this.critereEnCours = false;
    }
  }

  demanderSuppressionCritere(formation: FormationAdmin): void {
    this.confirmationCritereFormationId = formation.id;
    this.erreurSuppressionCritere = '';
    this.succes = '';
  }

  annulerSuppressionCritere(): void {
    this.confirmationCritereFormationId = null;
    this.erreurSuppressionCritere = '';
  }

  async confirmerSuppressionCritere(formation: FormationAdmin): Promise<void> {
    this.suppressionCritereEnCours = true;
    this.erreurSuppressionCritere = '';
    this.succes = '';
    try {
      await firstValueFrom(this.service.supprimerCritere(formation.id));
      this.confirmationCritereFormationId = null;
      if (this.critereFormationId === formation.id) {
        this.fermerCritere();
      }
      this.succes = "Critère d'admission supprimé.";
      await this.charger();
    } catch (error) {
      this.erreurSuppressionCritere = messageErreurAdmin(error, "Impossible de supprimer le critère d'admission.");
    } finally {
      this.suppressionCritereEnCours = false;
    }
  }

  private validerFormation(): string {
    if (!this.formationForm.nom?.trim()) {
      return 'Le nom de la formation est obligatoire.';
    }
    if (this.formationForm.nom.trim().length > 150) {
      return 'Le nom ne doit pas dépasser 150 caractères.';
    }
    if ((this.formationForm.niveau ?? '').trim().length > 100) {
      return 'Le niveau ne doit pas dépasser 100 caractères.';
    }
    const duree = this.formationForm.duree;
    if (duree !== null && duree !== undefined && (!Number.isInteger(Number(duree)) || Number(duree) < 1)) {
      return 'La durée doit être un nombre entier strictement positif.';
    }
    if ((this.formationForm.description ?? '').trim().length > 2000) {
      return 'La description ne doit pas dépasser 2000 caractères.';
    }
    return '';
  }

  private validerCritere(): string {
    const moyenne = this.critereForm.moyenneMin;
    if (moyenne !== null && moyenne !== undefined) {
      const valeur = Number(moyenne);
      if (!Number.isFinite(valeur) || valeur < 0 || valeur > 20) {
        return 'La moyenne minimale doit être comprise entre 0 et 20.';
      }
    }
    if (this.critereForm.matieresCle.length > 10) {
      return '10 matières clés au maximum.';
    }
    if (this.critereForm.matieresCle.some((matiere) => !matiere.trim() || matiere.trim().length > 60)) {
      return 'Chaque matière clé doit contenir entre 1 et 60 caractères.';
    }
    return '';
  }

  private versRequeteFormation(): FormationAdminRequest {
    const niveau = (this.formationForm.niveau ?? '').trim();
    const description = (this.formationForm.description ?? '').trim();
    const duree = this.formationForm.duree;
    return {
      nom: this.formationForm.nom.trim(),
      niveau: niveau ? niveau : null,
      duree: duree === null || duree === undefined ? null : Number(duree),
      description: description ? description : null,
      alternance: this.formationForm.alternance === true,
    };
  }
}

function formationVide(): FormulaireFormation {
  return { nom: '', niveau: '', duree: null, description: '', alternance: false };
}

function critereVide(): FormulaireCritere {
  return { moyenneMin: null, matieresCle: [] };
}
