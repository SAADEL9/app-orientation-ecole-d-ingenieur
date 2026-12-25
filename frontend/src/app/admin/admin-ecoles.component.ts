import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { firstValueFrom } from 'rxjs';
import { StatutEcole } from '../catalog/catalog.models';
import { AdminCatalogueService, EcoleAdmin, EcoleAdminRequest } from './admin-catalogue.service';
import { messageErreurAdmin } from './admin-errors';

interface FormulaireEcole {
  nom: string;
  statut: StatutEcole;
  ville: string;
  typeConcours: string;
  fraisScolaire: number | null;
}

@Component({
  selector: 'app-admin-ecoles',
  standalone: true,
  imports: [FormsModule],
  template: `
    <section class="admin-card">
      <header class="card-head">
        <div>
          <h2>Écoles</h2>
          <p class="hint">Créer, modifier ou supprimer les écoles du catalogue.</p>
        </div>
        <button type="button" class="btn primary" (click)="ouvrirCreation()" [disabled]="enregistrement">
          Ajouter une école
        </button>
      </header>

      <p class="succes" role="status" aria-live="polite">{{ succes }}</p>
      <p class="erreur" role="alert" aria-live="assertive">{{ erreur }}</p>

      @if (formulaireVisible) {
        <form class="form" (ngSubmit)="enregistrer()" #f="ngForm" novalidate>
          <h3>{{ titreFormulaire }}</h3>
          <div class="grid">
            <div class="champ">
              <label for="ecole-nom">Nom *</label>
              <input id="ecole-nom" name="nom" type="text" maxlength="150" [(ngModel)]="form.nom" required />
            </div>
            <div class="champ">
              <label for="ecole-statut">Statut *</label>
              <select id="ecole-statut" name="statut" [(ngModel)]="form.statut" required>
                <option value="PUBLIC">Public</option>
                <option value="PRIVE">Privé</option>
              </select>
            </div>
            <div class="champ">
              <label for="ecole-ville">Ville *</label>
              <input id="ecole-ville" name="ville" type="text" maxlength="150" [(ngModel)]="form.ville" required />
            </div>
            <div class="champ">
              <label for="ecole-concours">Type de concours</label>
              <input id="ecole-concours" name="typeConcours" type="text" maxlength="100" [(ngModel)]="form.typeConcours" />
            </div>
            <div class="champ">
              <label for="ecole-frais">Frais de scolarité (DH)</label>
              <input id="ecole-frais" name="fraisScolaire" type="number" min="0" step="1" [(ngModel)]="form.fraisScolaire" />
            </div>
          </div>
          <p class="erreur" role="alert" aria-live="assertive">{{ erreurFormulaire }}</p>
          <div class="actions">
            <button type="submit" class="btn primary" [disabled]="enregistrement">
              {{ enregistrement ? 'Enregistrement…' : (editionId === null ? "Créer l'école" : 'Enregistrer') }}
            </button>
            <button type="button" class="btn ghost" (click)="annulerFormulaire()" [disabled]="enregistrement">Annuler</button>
          </div>
        </form>
      }

      <p class="erreur" role="alert" aria-live="assertive">{{ erreurSuppression }}</p>

      @if (loading) {
        <p class="etat">Chargement des écoles…</p>
      } @else if (erreur) {
        <div class="etat">
          <button type="button" class="btn outline" (click)="charger()">Réessayer</button>
        </div>
      } @else if (ecoles.length === 0) {
        <p class="etat">Aucune école enregistrée pour le moment.</p>
      } @else {
        <div class="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Nom</th>
                <th>Statut</th>
                <th>Ville</th>
                <th>Concours</th>
                <th>Frais</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              @for (ecole of ecoles; track ecole.id) {
                <tr>
                  <td>{{ ecole.nom }}</td>
                  <td>{{ libelleStatut(ecole.statut) }}</td>
                  <td>{{ ecole.ville }}</td>
                  <td>{{ ecole.typeConcours || '—' }}</td>
                  <td>{{ afficherFrais(ecole.fraisScolaire) }}</td>
                  <td class="cell-actions">
                    @if (confirmationId === ecole.id) {
                      <div class="confirmation" role="group" [attr.aria-label]="'Confirmer la suppression de ' + ecole.nom">
                        <span>Supprimer « {{ ecole.nom }} » ?</span>
                        <button type="button" class="btn danger small" (click)="confirmerSuppression(ecole)" [disabled]="suppressionEnCours">
                          {{ suppressionEnCours ? 'Suppression…' : 'Confirmer' }}
                        </button>
                        <button type="button" class="btn ghost small" (click)="annulerSuppression()" [disabled]="suppressionEnCours">Annuler</button>
                      </div>
                    } @else {
                      <button type="button" class="btn ghost small" (click)="ouvrirEdition(ecole)" [disabled]="enregistrement">Modifier</button>
                      <button type="button" class="btn ghost small danger-texte" (click)="demanderSuppression(ecole)" [disabled]="enregistrement">Supprimer</button>
                    }
                  </td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      }
    </section>
  `,
  styles: [
    `
      .admin-card { background: var(--surface); border: 1px solid var(--line); border-radius: var(--radius); padding: 24px; }
      .card-head { display: flex; flex-wrap: wrap; align-items: flex-start; justify-content: space-between; gap: 14px; }
      h2 { margin: 0 0 4px; font-size: 22px; }
      h3 { margin: 0 0 12px; font-size: 17px; }
      .hint { margin: 0; color: var(--muted); font-size: 14px; }
      .succes { margin: 12px 0 0; color: #136a52; font-size: 14px; font-weight: 600; }
      .succes:empty, .erreur:empty { display: none; }
      .erreur { margin: 12px 0 0; color: #b00020; font-size: 14px; }
      .form { margin-top: 18px; padding: 18px; border: 1px solid var(--line); border-radius: 12px; background: #f8faff; }
      .grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(210px, 1fr)); gap: 14px; }
      .champ { display: flex; flex-direction: column; gap: 6px; }
      label { font-size: 13px; font-weight: 600; color: var(--muted); }
      input, select { padding: 10px 12px; border: 1px solid var(--line); border-radius: 10px; font: inherit; background: #fff; color: var(--text); }
      .actions { display: flex; flex-wrap: wrap; gap: 10px; margin-top: 4px; }
      .btn.small { padding: 8px 12px; font-size: 13px; border-radius: 9px; }
      .btn.danger { background: #b00020; color: #fff; }
      .danger-texte { color: #b00020; }
      .table-wrap { margin-top: 18px; overflow-x: auto; }
      table { width: 100%; border-collapse: collapse; font-size: 14px; }
      th, td { text-align: left; padding: 10px 8px; border-bottom: 1px solid var(--line); vertical-align: middle; }
      th { font-size: 12px; text-transform: uppercase; letter-spacing: .04em; color: var(--muted); }
      .cell-actions { min-width: 190px; }
      .confirmation { display: flex; flex-wrap: wrap; align-items: center; gap: 8px; font-size: 13px; }
      .etat { margin: 18px 0 0; color: var(--muted); }
    `,
  ],
})
export class AdminEcolesComponent {
  private readonly service = inject(AdminCatalogueService);

  ecoles: EcoleAdmin[] = [];
  loading = true;
  erreur = '';
  succes = '';

  formulaireVisible = false;
  editionId: number | null = null;
  form: FormulaireEcole = formulaireVide();
  enregistrement = false;
  erreurFormulaire = '';

  confirmationId: number | null = null;
  suppressionEnCours = false;
  erreurSuppression = '';

  constructor() {
    void this.charger();
  }

  get titreFormulaire(): string {
    return this.editionId === null ? 'Nouvelle école' : "Modifier l'école";
  }

  async charger(): Promise<void> {
    this.loading = true;
    this.erreur = '';
    try {
      const page = await firstValueFrom(this.service.listerEcoles());
      this.ecoles = page.content;
    } catch (error) {
      this.erreur = messageErreurAdmin(error, 'Impossible de charger les écoles.');
    } finally {
      this.loading = false;
    }
  }

  ouvrirCreation(): void {
    this.editionId = null;
    this.form = formulaireVide();
    this.formulaireVisible = true;
    this.erreurFormulaire = '';
    this.succes = '';
    this.confirmationId = null;
    this.erreurSuppression = '';
  }

  ouvrirEdition(ecole: EcoleAdmin): void {
    this.editionId = ecole.id;
    this.form = {
      nom: ecole.nom,
      statut: ecole.statut,
      ville: ecole.ville,
      typeConcours: ecole.typeConcours ?? '',
      fraisScolaire: ecole.fraisScolaire,
    };
    this.formulaireVisible = true;
    this.erreurFormulaire = '';
    this.succes = '';
    this.confirmationId = null;
    this.erreurSuppression = '';
  }

  annulerFormulaire(): void {
    this.formulaireVisible = false;
    this.editionId = null;
    this.form = formulaireVide();
    this.erreurFormulaire = '';
  }

  async enregistrer(): Promise<void> {
    this.erreurFormulaire = '';
    this.succes = '';
    const validation = this.valider();
    if (validation) {
      this.erreurFormulaire = validation;
      return;
    }
    this.enregistrement = true;
    const requete = this.versRequete();
    try {
      if (this.editionId === null) {
        await firstValueFrom(this.service.creerEcole(requete));
        this.succes = "École créée avec succès.";
      } else {
        await firstValueFrom(this.service.modifierEcole(this.editionId, requete));
        this.succes = 'École modifiée avec succès.';
      }
      this.formulaireVisible = false;
      this.editionId = null;
      await this.charger();
    } catch (error) {
      this.erreurFormulaire = messageErreurAdmin(error, "Impossible d'enregistrer l'école.");
    } finally {
      this.enregistrement = false;
    }
  }

  demanderSuppression(ecole: EcoleAdmin): void {
    this.confirmationId = ecole.id;
    this.erreurSuppression = '';
    this.succes = '';
  }

  annulerSuppression(): void {
    this.confirmationId = null;
    this.erreurSuppression = '';
  }

  async confirmerSuppression(ecole: EcoleAdmin): Promise<void> {
    this.suppressionEnCours = true;
    this.erreurSuppression = '';
    this.succes = '';
    try {
      await firstValueFrom(this.service.supprimerEcole(ecole.id));
      this.confirmationId = null;
      this.succes = `École « ${ecole.nom} » supprimée.`;
      await this.charger();
    } catch (error) {
      this.erreurSuppression = messageErreurAdmin(error, 'Impossible de supprimer cette école.');
    } finally {
      this.suppressionEnCours = false;
    }
  }

  libelleStatut(statut: StatutEcole): string {
    return statut === 'PUBLIC' ? 'Public' : 'Privé';
  }

  afficherFrais(frais: number | null): string {
    return frais === null || frais === undefined
      ? '—'
      : `${Number(frais).toLocaleString('fr-FR')} DH`;
  }

  private valider(): string {
    if (!this.form.nom?.trim()) {
      return "Le nom de l'école est obligatoire.";
    }
    if (this.form.nom.trim().length > 150) {
      return 'Le nom ne doit pas dépasser 150 caractères.';
    }
    if (this.form.statut !== 'PUBLIC' && this.form.statut !== 'PRIVE') {
      return 'Le statut est obligatoire.';
    }
    if (!this.form.ville?.trim()) {
      return 'La ville est obligatoire.';
    }
    if (this.form.ville.trim().length > 150) {
      return 'La ville ne doit pas dépasser 150 caractères.';
    }
    if ((this.form.typeConcours ?? '').trim().length > 100) {
      return 'Le type de concours ne doit pas dépasser 100 caractères.';
    }
    const frais = this.form.fraisScolaire;
    if (frais !== null && frais !== undefined && (!Number.isFinite(Number(frais)) || Number(frais) < 0)) {
      return 'Les frais de scolarité doivent être un nombre positif ou nul.';
    }
    return '';
  }

  private versRequete(): EcoleAdminRequest {
    const typeConcours = (this.form.typeConcours ?? '').trim();
    const frais = this.form.fraisScolaire;
    return {
      nom: this.form.nom.trim(),
      statut: this.form.statut,
      ville: this.form.ville.trim(),
      typeConcours: typeConcours ? typeConcours : null,
      fraisScolaire: frais === null || frais === undefined ? null : Number(frais),
    };
  }
}

function formulaireVide(): FormulaireEcole {
  return { nom: '', statut: 'PUBLIC', ville: '', typeConcours: '', fraisScolaire: null };
}
