import { Component, ElementRef, inject, signal, viewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AdminRagService, DocumentRag } from './admin-rag.service';
import { messageErreurAdmin } from './admin-errors';

const TAILLE_MAX = 10 * 1024 * 1024;
const EXTENSIONS = /\.(pdf|md|markdown|txt)$/i;

@Component({
  selector: 'app-admin-documents',
  standalone: true,
  imports: [FormsModule],
  template: `
    <section class="admin-card">
      <header class="card-head">
        <div>
          <h2>Documents RAG</h2>
          <p class="hint">Importez un document dans la base de connaissances du coach IA (PDF, Markdown ou TXT).</p>
        </div>
      </header>

      <form class="form" (ngSubmit)="importer()" #f="ngForm" novalidate>
        <div class="fichier-champ">
          <label for="rag-fichier">Fichier *</label>
          <input
            #fichierInput
            id="rag-fichier"
            name="fichier"
            type="file"
            accept=".pdf,.md,.markdown,.txt"
            (change)="onFichier($event)"
            [disabled]="envoi"
            required
          />
          <p class="aide">Formats acceptés : PDF, Markdown (.md), texte (.txt) — 10 Mo maximum.</p>
          @if (fichier; as selection) {
            <p class="selection">{{ selection.name }} · {{ tailleLisible(selection.size) }}</p>
          }
        </div>

        <div class="grid">
          <div class="champ">
            <label for="rag-titre">Titre *</label>
            <input id="rag-titre" name="titre" type="text" maxlength="300" [(ngModel)]="titre" [disabled]="envoi" required />
          </div>
          <div class="champ">
            <label for="rag-source">Source *</label>
            <input id="rag-source" name="source" type="text" maxlength="500" [(ngModel)]="source" [disabled]="envoi" required />
          </div>
          <div class="champ">
            <label for="rag-version">Version *</label>
            <input id="rag-version" name="version" type="text" maxlength="100" [(ngModel)]="version" [disabled]="envoi" required />
          </div>
          <div class="champ">
            <label for="rag-ecole">École (optionnel)</label>
            <input id="rag-ecole" name="ecole" type="text" maxlength="200" [(ngModel)]="ecole" [disabled]="envoi" />
          </div>
          <div class="champ">
            <label for="rag-filiere">Filière (optionnel)</label>
            <input id="rag-filiere" name="filiere" type="text" maxlength="200" [(ngModel)]="filiere" [disabled]="envoi" />
          </div>
          <div class="champ">
            <label for="rag-niveau">Niveau (optionnel)</label>
            <input id="rag-niveau" name="niveau" type="text" maxlength="100" [(ngModel)]="niveau" [disabled]="envoi" />
          </div>
        </div>

        <p class="erreur" role="alert" aria-live="assertive">{{ erreur }}</p>

        <div class="actions">
          <button type="submit" class="btn primary" [disabled]="envoi">
            {{ envoi ? 'Import en cours…' : 'Importer dans le RAG' }}
          </button>
          <button type="button" class="btn ghost" (click)="reinitialiser()" [disabled]="envoi">Réinitialiser</button>
        </div>
      </form>

      @if (resultat(); as r) {
        <div class="resultat" role="status" aria-live="polite">
          <strong>{{ r.created ? 'Document importé' : 'Document déjà présent' }}</strong>
          <p>
            @if (r.created) {
              {{ r.chunks }} passage(s) indexé(s) pour « {{ r.title }} ».
            } @else {
              Ce contenu existait déjà : aucun nouveau passage créé.
            }
          </p>
          <dl>
            <div><dt>Identifiant</dt><dd>{{ r.doc_id }}</dd></div>
            <div><dt>Titre</dt><dd>{{ r.title }}</dd></div>
            <div><dt>Source</dt><dd>{{ r.source }}</dd></div>
            <div><dt>Version</dt><dd>{{ r.version }}</dd></div>
            <div><dt>Indexé le</dt><dd>{{ r.indexed_at }}</dd></div>
          </dl>
        </div>
      }
    </section>
  `,
  styles: [
    `
      .admin-card { background: var(--surface); border: 1px solid var(--line); border-radius: var(--radius); padding: 24px; }
      .card-head { display: flex; flex-wrap: wrap; align-items: flex-start; justify-content: space-between; gap: 14px; }
      h2 { margin: 0 0 4px; font-size: 22px; }
      .hint { margin: 0; color: var(--muted); font-size: 14px; }
      .form { margin-top: 20px; padding: 18px; border: 1px solid var(--line); border-radius: 12px; background: #f8faff; }
      .fichier-champ { display: flex; flex-direction: column; gap: 6px; padding: 14px; border: 1.5px dashed rgba(27, 127, 158, .45); border-radius: 12px; background: #fff; }
      .grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(210px, 1fr)); gap: 14px; margin-top: 16px; }
      .champ { display: flex; flex-direction: column; gap: 6px; }
      label { font-size: 13px; font-weight: 600; color: var(--muted); }
      input[type='text'] { padding: 10px 12px; border: 1px solid var(--line); border-radius: 10px; font: inherit; background: #fff; color: var(--text); }
      input[type='file'] { max-width: 100%; font: inherit; font-size: 13.5px; color: var(--navy); }
      .aide { margin: 0; color: var(--muted); font-size: 12.5px; }
      .selection { margin: 0; color: var(--teal-dark); font-size: 13px; font-weight: 600; }
      .erreur { margin: 12px 0 0; color: #b00020; font-size: 14px; }
      .erreur:empty { display: none; }
      .actions { display: flex; flex-wrap: wrap; gap: 10px; margin-top: 16px; }
      .resultat { margin-top: 18px; padding: 16px; border: 1px solid #bfe6d6; border-radius: 12px; background: #f0faf5; }
      .resultat strong { color: #136a52; font-size: 15px; }
      .resultat p { margin: 4px 0 10px; color: #1d4e3d; font-size: 13.5px; }
      .resultat dl { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 8px 16px; margin: 0; font-size: 13px; }
      .resultat dt { color: var(--muted); font-size: 11.5px; text-transform: uppercase; letter-spacing: .04em; }
      .resultat dd { margin: 2px 0 0; color: var(--navy); overflow-wrap: anywhere; }
      @media (max-width: 620px) { .admin-card { padding: 16px; } .form { padding: 14px; } }
    `,
  ],
})
export class AdminDocumentsComponent {
  private readonly service = inject(AdminRagService);
  private readonly fichierInput = viewChild<ElementRef<HTMLInputElement>>('fichierInput');

  fichier: File | null = null;
  titre = '';
  source = '';
  version = '';
  ecole = '';
  filiere = '';
  niveau = '';
  envoi = false;
  erreur = '';
  resultat = signal<DocumentRag | null>(null);

  onFichier(evenement: Event): void {
    const input = evenement.target as HTMLInputElement;
    this.fichier = input.files?.[0] ?? null;
  }

  tailleLisible(octets: number): string {
    if (octets < 1024) {
      return `${octets} o`;
    }
    if (octets < 1024 * 1024) {
      return `${(octets / 1024).toFixed(1)} Ko`;
    }
    return `${(octets / (1024 * 1024)).toFixed(1)} Mo`;
  }

  importer(): void {
    if (this.envoi) {
      return;
    }
    this.erreur = '';
    this.resultat.set(null);
    const fichier = this.fichier;
    if (!fichier) {
      this.erreur = 'Choisissez un fichier à importer.';
      return;
    }
    if (!EXTENSIONS.test(fichier.name)) {
      this.erreur = 'Format non pris en charge. Formats acceptés : PDF, Markdown (.md), texte (.txt).';
      return;
    }
    if (fichier.size > TAILLE_MAX) {
      this.erreur = 'Le fichier dépasse la taille maximale autorisée (10 Mo).';
      return;
    }
    const titre = this.titre.trim();
    const source = this.source.trim();
    const version = this.version.trim();
    if (!titre || !source || !version) {
      this.erreur = 'Renseignez le titre, la source et la version.';
      return;
    }
    this.envoi = true;
    this.service
      .importer({
        file: fichier,
        title: titre,
        source,
        version,
        school: this.ecole,
        program: this.filiere,
        level: this.niveau,
      })
      .subscribe({
        next: (reponse) => {
          this.envoi = false;
          this.resultat.set(reponse);
          this.fichier = null;
          this.titre = '';
          const input = this.fichierInput()?.nativeElement;
          if (input) {
            input.value = '';
          }
        },
        error: (erreur: unknown) => {
          this.envoi = false;
          this.erreur = messageErreurAdmin(erreur, "Impossible d'importer le document. Réessayez.");
        },
      });
  }

  reinitialiser(): void {
    this.fichier = null;
    this.titre = '';
    this.source = '';
    this.version = '';
    this.ecole = '';
    this.filiere = '';
    this.niveau = '';
    this.erreur = '';
    this.resultat.set(null);
    const input = this.fichierInput()?.nativeElement;
    if (input) {
      input.value = '';
    }
  }
}
