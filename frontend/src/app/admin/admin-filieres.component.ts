import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { EcoleResume } from '../catalog/catalog.models';
import {
  AdminCatalogueService,
  FiliereAdmin,
  FiliereAdminRequest,
} from './admin-catalogue.service';
import { messageErreurAdmin } from './admin-errors';
import { DOMAINES_ADMIN, DomaineCode, libelleDomaine } from './domaines-admin';

interface FormulaireFiliere {
  nom: string;
  ecoleId: number | null;
  domaines: DomaineCode[];
}

@Component({
  selector: 'app-admin-filieres',
  standalone: true,
  imports: [FormsModule, RouterLink],
  template: `
    <section class="admin-card">
      <header class="card-head">
        <div>
          <h2>Filières</h2>
          <p class="hint">Créer, modifier ou supprimer les filières et accéder à leurs formations.</p>
        </div>
        <button type="button" class="btn primary" (click)="ouvrirCreation()" [disabled]="enregistrement">
          Ajouter une filière
        </button>
      </header>

      <p class="succes" role="status" aria-live="polite">{{ succes }}</p>
      <p class="erreur" role="alert" aria-live="assertive">{{ erreur }}</p>

      @if (formulaireVisible) {
        <form class="form" (ngSubmit)="enregistrer()" #f="ngForm" novalidate>
          <h3>{{ titreFormulaire }}</h3>
          <div class="grid">
            <div class="champ">
              <label for="filiere-nom">Nom *</label>
              <input id="filiere-nom" name="nom" type="text" maxlength="150" [(ngModel)]="form.nom" required />
            </div>
            <div class="champ">
              <label for="filiere-ecole">École *</label>
              <select id="filiere-ecole" name="ecoleId" [(ngModel)]="form.ecoleId" required>
                <option [value]="null" disabled>Choisir une école</option>
                @for (ecole of ecoles; track ecole.id) {
                  <option [value]="ecole.id">{{ ecole.nom }} — {{ ecole.ville }}</option>
                }
              </select>
            </div>
          </div>
          <fieldset class="domaines">
            <legend>Domaines * (au moins un)</legend>
            <div class="domaines-grid">
              @for (domaine of domaines; track domaine.code) {
                <label class="case" [for]="'domaine-' + domaine.code">
                  <input
                    type="checkbox"
                    [id]="'domaine-' + domaine.code"
                    [checked]="estSelectionne(domaine.code)"
                    (change)="basculerDomaine(domaine.code, $event)"
                  />
                  <span>{{ domaine.libelle }}</span>
                </label>
              }
            </div>
          </fieldset>
          <p class="erreur" role="alert" aria-live="assertive">{{ erreurFormulaire }}</p>
          <div class="actions">
            <button type="submit" class="btn primary" [disabled]="enregistrement">
              {{ enregistrement ? 'Enregistrement…' : (editionId === null ? 'Créer la filière' : 'Enregistrer') }}
            </button>
            <button type="button" class="btn ghost" (click)="annulerFormulaire()" [disabled]="enregistrement">Annuler</button>
          </div>
        </form>
      }

      <p class="erreur" role="alert" aria-live="assertive">{{ erreurSuppression }}</p>

      @if (loading) {
        <p class="etat">Chargement des filières…</p>
      } @else if (erreur) {
        <div class="etat">
          <button type="button" class="btn outline" (click)="charger()">Réessayer</button>
        </div>
      } @else if (filieres.length === 0) {
        <p class="etat">Aucune filière enregistrée pour le moment.</p>
      } @else {
        <div class="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Nom</th>
                <th>École</th>
                <th>Domaines</th>
                <th>Formations</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              @for (filiere of filieres; track filiere.id) {
                <tr>
                  <td>
                    <a class="lien" [routerLink]="['/admin/catalogue/filieres', filiere.id]">{{ filiere.nom }}</a>
                  </td>
                  <td>{{ filiere.ecole.nom }}</td>
                  <td>
                    <div class="badges">
                      @for (domaine of filiere.domaines; track domaine) {
                        <span class="badge">{{ libelleDomaine(domaine) }}</span>
                      }
                    </div>
                  </td>
                  <td>{{ afficherNbFormations(filiere.id) }}</td>
                  <td class="cell-actions">
                    @if (confirmationId === filiere.id) {
                      <div class="confirmation" role="group" [attr.aria-label]="'Confirmer la suppression de ' + filiere.nom">
                        <span>Supprimer « {{ filiere.nom }} » ?</span>
                        <button type="button" class="btn danger small" (click)="confirmerSuppression(filiere)" [disabled]="suppressionEnCours">
                          {{ suppressionEnCours ? 'Suppression…' : 'Confirmer' }}
                        </button>
                        <button type="button" class="btn ghost small" (click)="annulerSuppression()" [disabled]="suppressionEnCours">Annuler</button>
                      </div>
                    } @else {
                      <a class="btn ghost small" [routerLink]="['/admin/catalogue/filieres', filiere.id]">Formations</a>
                      <button type="button" class="btn ghost small" (click)="ouvrirEdition(filiere)" [disabled]="enregistrement">Modifier</button>
                      <button type="button" class="btn ghost small danger-texte" (click)="demanderSuppression(filiere)" [disabled]="enregistrement">Supprimer</button>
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
      input[type='text'], select { padding: 10px 12px; border: 1px solid var(--line); border-radius: 10px; font: inherit; background: #fff; color: var(--text); }
      .domaines { margin: 14px 0 0; padding: 12px; border: 1px solid var(--line); border-radius: 10px; background: #fff; }
      legend { padding: 0 6px; font-size: 13px; font-weight: 600; color: var(--muted); }
      .domaines-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(230px, 1fr)); gap: 8px; }
      .case { display: flex; align-items: center; gap: 8px; font-weight: 500; color: var(--text); font-size: 14px; }
      .actions { display: flex; flex-wrap: wrap; gap: 10px; margin-top: 14px; }
      .btn.small { padding: 8px 12px; font-size: 13px; border-radius: 9px; }
      .btn.danger { background: #b00020; color: #fff; }
      .danger-texte { color: #b00020; }
      .table-wrap { margin-top: 18px; overflow-x: auto; }
      table { width: 100%; border-collapse: collapse; font-size: 14px; }
      th, td { text-align: left; padding: 10px 8px; border-bottom: 1px solid var(--line); vertical-align: middle; }
      th { font-size: 12px; text-transform: uppercase; letter-spacing: .04em; color: var(--muted); }
      .lien { color: var(--teal-dark); font-weight: 600; text-decoration: underline; text-underline-offset: 3px; }
      .badges { display: flex; flex-wrap: wrap; gap: 6px; }
      .badge { padding: 3px 8px; border-radius: 999px; background: #eaf7fb; color: var(--teal-dark); font-size: 12px; font-weight: 600; }
      .cell-actions { min-width: 230px; }
      .confirmation { display: flex; flex-wrap: wrap; align-items: center; gap: 8px; font-size: 13px; }
      .etat { margin: 18px 0 0; color: var(--muted); }
    `,
  ],
})
export class AdminFilieresComponent {
  private readonly service = inject(AdminCatalogueService);

  readonly domaines = DOMAINES_ADMIN;
  readonly libelleDomaine = libelleDomaine;

  filieres: FiliereAdmin[] = [];
  ecoles: EcoleResume[] = [];
  private readonly nbFormations = new Map<number, number | null>();
  loading = true;
  erreur = '';
  succes = '';

  formulaireVisible = false;
  editionId: number | null = null;
  form: FormulaireFiliere = formulaireVide();
  enregistrement = false;
  erreurFormulaire = '';

  confirmationId: number | null = null;
  suppressionEnCours = false;
  erreurSuppression = '';

  constructor() {
    void this.charger();
  }

  get titreFormulaire(): string {
    return this.editionId === null ? 'Nouvelle filière' : 'Modifier la filière';
  }

  async charger(): Promise<void> {
    this.loading = true;
    this.erreur = '';
    try {
      const [pageFilieres, pageEcoles] = await Promise.all([
        firstValueFrom(this.service.listerFilieres()),
        firstValueFrom(this.service.listerEcoles()),
      ]);
      this.filieres = pageFilieres.content;
      this.ecoles = pageEcoles.content;
      const compteurs = new Map<number, number | null>();
      await Promise.all(
        this.filieres.map(async (filiere) => {
          try {
            const detail = await firstValueFrom(this.service.filiere(filiere.id));
            compteurs.set(filiere.id, detail.formations.length);
          } catch {
            compteurs.set(filiere.id, null);
          }
        }),
      );
      this.nbFormations.clear();
      compteurs.forEach((valeur, id) => this.nbFormations.set(id, valeur));
    } catch (error) {
      this.erreur = messageErreurAdmin(error, 'Impossible de charger les filières.');
    } finally {
      this.loading = false;
    }
  }

  afficherNbFormations(id: number): string {
    const nombre = this.nbFormations.get(id);
    return nombre === null || nombre === undefined ? '—' : String(nombre);
  }

  estSelectionne(code: DomaineCode): boolean {
    return this.form.domaines.includes(code);
  }

  basculerDomaine(code: DomaineCode, event: Event): void {
    const coche = (event.target as HTMLInputElement | null)?.checked ?? false;
    if (coche) {
      if (!this.form.domaines.includes(code)) {
        this.form.domaines = [...this.form.domaines, code];
      }
    } else {
      this.form.domaines = this.form.domaines.filter((domaine) => domaine !== code);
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

  ouvrirEdition(filiere: FiliereAdmin): void {
    this.editionId = filiere.id;
    this.form = {
      nom: filiere.nom,
      ecoleId: filiere.ecole.id,
      domaines: [...filiere.domaines],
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
        await firstValueFrom(this.service.creerFiliere(requete));
        this.succes = 'Filière créée avec succès.';
      } else {
        await firstValueFrom(this.service.modifierFiliere(this.editionId, requete));
        this.succes = 'Filière modifiée avec succès.';
      }
      this.formulaireVisible = false;
      this.editionId = null;
      await this.charger();
    } catch (error) {
      this.erreurFormulaire = messageErreurAdmin(error, "Impossible d'enregistrer la filière.");
    } finally {
      this.enregistrement = false;
    }
  }

  demanderSuppression(filiere: FiliereAdmin): void {
    this.confirmationId = filiere.id;
    this.erreurSuppression = '';
    this.succes = '';
  }

  annulerSuppression(): void {
    this.confirmationId = null;
    this.erreurSuppression = '';
  }

  async confirmerSuppression(filiere: FiliereAdmin): Promise<void> {
    this.suppressionEnCours = true;
    this.erreurSuppression = '';
    this.succes = '';
    try {
      await firstValueFrom(this.service.supprimerFiliere(filiere.id));
      this.confirmationId = null;
      this.succes = `Filière « ${filiere.nom} » supprimée.`;
      await this.charger();
    } catch (error) {
      this.erreurSuppression = messageErreurAdmin(error, 'Impossible de supprimer cette filière.');
    } finally {
      this.suppressionEnCours = false;
    }
  }

  private valider(): string {
    if (!this.form.nom?.trim()) {
      return 'Le nom de la filière est obligatoire.';
    }
    if (this.form.nom.trim().length > 150) {
      return 'Le nom ne doit pas dépasser 150 caractères.';
    }
    if (this.form.ecoleId === null || this.form.ecoleId === undefined || !Number.isFinite(Number(this.form.ecoleId))) {
      return "L'école est obligatoire.";
    }
    if (!this.form.domaines.length) {
      return 'Sélectionnez au moins un domaine.';
    }
    return '';
  }

  private versRequete(): FiliereAdminRequest {
    return {
      nom: this.form.nom.trim(),
      ecoleId: Number(this.form.ecoleId),
      domaines: [...this.form.domaines],
    };
  }
}

function formulaireVide(): FormulaireFiliere {
  return { nom: '', ecoleId: null, domaines: [] };
}
