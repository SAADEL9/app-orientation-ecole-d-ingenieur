import { Component, inject, Input, OnChanges, OnInit, output, signal, SimpleChanges } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { FormArray, FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize, forkJoin } from 'rxjs';
import { fr } from '../i18n/fr';
import { FiliereBac, MatiereBac, NiveauBac, NoteMatiere, ReleveNotes, ResumeAcademique, ReleveNotesService, TypeEvaluation } from './releve-notes.service';

const ANNEES: { label: string; niveau: NiveauBac }[] = [
  { label: '1ère année Bac', niveau: 'PREMIERE_BAC' },
  { label: '2ème année Bac', niveau: 'DEUXIEME_BAC' },
];
const CODE_PAR_TYPE_BAC: Record<string, string> = {
  'Sciences Mathématiques': '1BAC-SM',
  'Sciences Expérimentales': '1BAC-SE',
  'Sciences et Technologies': '1BAC-ST',
  'Sciences Mathématiques A': '2BAC-SMA',
  'Sciences Mathématiques B': '2BAC-SMB',
  'Sciences Physiques': '2BAC-PC',
  'Sciences de la Vie et de la Terre': '2BAC-SVT',
  'Sciences Agronomiques': '2BAC-AGRO',
  'Sciences et Technologies Électriques': '2BAC-STE',
  'Sciences et Technologies Mécaniques': '2BAC-STM',
};
interface LigneNote { matiere: MatiereBac; evaluation: TypeEvaluation; index: number; }

@Component({
  selector: 'app-student-transcripts', standalone: true, imports: [ReactiveFormsModule, FormsModule],
  template: `
    <section class="transcripts">
      <header class="head"><div><h2>Relevés du baccalauréat</h2>
        <p class="intro">Saisissez le contrôle continu pour chaque matière et les notes des examens régional ou national prévus pour votre filière.</p></div>
        @if (!edition()) { <button class="btn primary" type="button" (click)="ajouter()" [disabled]="anneesDisponibles().length === 0">Ajouter un relevé</button> }
      </header>
      <label class="field strand-picker"><span>Type de Bac</span>
        <select [ngModel]="typeBacActif || typeBacSelectionne || ''" (ngModelChange)="selectionnerTypeBac($event)">
          <option value="">Choisir un type de Bac</option>
          @for (f of catalogue(); track f.code) { <option [value]="typeParCode(f.code)">{{ f.nom }}</option> }
        </select>
      </label>
      @if (loading()) { <p class="notice" role="status">Chargement…</p> }
      @if (filiereProfil(); as parcours) {
        <article class="preview"><h3>Matières pour {{ parcours.nom }}</h3>
          <div class="subject-list">@for (matiere of parcours.matieres; track matiere.code) { <span class="chip">{{ matiere.nom }}</span> }</div>
        </article>
      }
      @if (resume(); as r) {
        <article class="summary"><h3>Résumé académique</h3><div class="summary-grid">
          <span>Moyenne générale <strong>{{ fmt(r.moyenneGenerale) }}</strong></span>
          <span>1ère Bac <strong>{{ fmt(r.moyennePremiereBac) }}</strong></span>
          <span>2ème Bac <strong>{{ fmt(r.moyenneDeuxiemeBac) }}</strong></span>
          <span>Progression <strong>{{ fmt(r.progression) }}</strong></span>
        </div>
        @if (r.moyennesParCategorie.length) { <p>Moyennes par catégorie : @for (c of r.moyennesParCategorie; track c.categorie) { <span class="chip">{{ c.categorie }} · {{ fmt(c.moyenne) }}</span> }</p> }
        @if (r.meilleuresMatieres.length) { <p>Points forts : @for (m of r.meilleuresMatieres; track m.matiereCode) { <span class="chip">{{ m.matiere }} · {{ fmt(m.note) }}</span> }</p> }
        </article>
      }
      @if (edition(); as e) {
        <form class="transcript-card editor" [formGroup]="form" (ngSubmit)="enregistrer()">
          <h3>{{ e.id ? 'Modifier le relevé' : 'Nouveau relevé' }}</h3>
          <div class="selectors">
            <label class="field"><span>Année du Bac</span><select formControlName="niveau" (change)="niveauChange()">
              <option value="PREMIERE_BAC">Première année Bac</option><option value="DEUXIEME_BAC">Deuxième année Bac</option>
            </select></label>
            <label class="field"><span>Filière</span><select formControlName="filiereCode" (change)="filiereChange()">
              <option value="">Choisir une filière</option>@for (f of filieres(); track f.code) { <option [value]="f.code">{{ f.nom }}</option> }
            </select></label>
          </div>
          @if (filiereSelectionnee()) {
            <div class="notes" formArrayName="notes">
              <div class="notes-section">
                <h4 class="notes-title">Contrôle continu</h4>
                @for (ligne of lignesNotes(true); track ligne.index) {
                  <div class="note-row" [formGroupName]="ligne.index">
                    <div class="subject-evaluation"><strong>{{ ligne.matiere.nom }}</strong></div>
                    <label class="field small"><span>Note /20</span><input type="number" min="0" max="20" step="0.01" formControlName="note" placeholder="Non passée" /></label>
                    <button class="btn ghost clear-grade" type="button" (click)="notes.at(ligne.index).get('note')?.setValue(null)" [attr.aria-label]="'Effacer la note de contrôle continu : ' + ligne.matiere.nom">Effacer</button>
                  </div>
                }
              </div>
              @if (lignesNotes(false).length) {
                <div class="notes-section">
                  <h4 class="notes-title">Examens</h4>
                  @for (ligne of lignesNotes(false); track ligne.index) {
                    <div class="note-row" [formGroupName]="ligne.index">
                      <div class="subject-evaluation"><strong>{{ ligne.matiere.nom }}</strong><span>{{ libelleEvaluation(ligne.evaluation) }}</span></div>
                      <label class="field small"><span>Note /20</span><input type="number" min="0" max="20" step="0.01" formControlName="note" placeholder="Non passée" /></label>
                      <button class="btn ghost clear-grade" type="button" (click)="notes.at(ligne.index).get('note')?.setValue(null)" [attr.aria-label]="'Effacer la note ' + libelleEvaluation(ligne.evaluation) + ' : ' + ligne.matiere.nom">Effacer</button>
                    </div>
                  }
                </div>
              }
            </div>
          }
          <div class="editor-actions"><button class="btn ghost" type="button" (click)="annuler()">Annuler</button><button class="btn primary" type="submit" [disabled]="saving() || !filiereSelectionnee()">{{ saving() ? 'Enregistrement…' : 'Enregistrer' }}</button></div>
        </form>
      }
      @for (releve of releves(); track releve.id) {
        <article class="transcript-card"><header class="card-head"><div><h3>{{ nomFiliere(releve.filiereCode) }} — {{ releve.anneeScolaire }}</h3><p class="average">Moyenne : <strong>{{ fmt(releve.moyenne) }}</strong></p></div>
          <div class="card-actions"><button class="btn ghost" type="button" (click)="modifier(releve)">Modifier</button><button class="btn danger" type="button" (click)="supprimer(releve)">Supprimer</button></div></header>
          <div class="table-scroll"><table><thead><tr><th>Matière</th><th>Note</th><th>Évaluation</th></tr></thead><tbody>
            @if (notesParType(releve, true).length) {
              <tr class="group-row"><th colspan="3">Contrôle continu</th></tr>
              @for (n of notesParType(releve, true); track n.id || n.matiereCode + n.typeEvaluation) {<tr><td>{{ n.matiere }}</td><td>{{ fmt(n.note) }}</td><td>{{ libelleEvaluation(n.typeEvaluation) }}</td></tr>}
            }
            @if (notesParType(releve, false).length) {
              <tr class="group-row"><th colspan="3">Examens</th></tr>
              @for (n of notesParType(releve, false); track n.id || n.matiereCode + n.typeEvaluation) {<tr><td>{{ n.matiere }}</td><td>{{ fmt(n.note) }}</td><td>{{ libelleEvaluation(n.typeEvaluation) }}</td></tr>}
            }
          </tbody></table></div>
        </article>
      }
      @if (error()) { <p class="error-banner" role="alert">{{ error() }}</p> }
    </section>`,
  styles: [`
    .transcripts{margin-top:32px}.head,.card-head{display:flex;align-items:flex-end;justify-content:space-between;gap:16px;flex-wrap:wrap;margin-bottom:18px}.head h2{margin:0 0 6px;font-size:22px;letter-spacing:-.01em}.intro,.average{margin:0;color:var(--muted);line-height:1.6}.average{margin-top:4px}
    .transcript-card,.summary,.preview{background:var(--surface);border:1px solid var(--line);border-radius:18px;padding:clamp(18px,3vw,26px);margin-bottom:16px;box-shadow:0 18px 40px -36px rgba(14,31,77,.4)}
    .transcript-card h3,.summary h3,.preview h3{margin:0 0 12px;font-size:16px}.summary-grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(150px,1fr));gap:12px}.summary-grid span{padding:12px 14px;border-radius:12px;background:#f7f9fe;border:1px solid #edf1fb;color:var(--muted);font-size:12px;font-weight:700;text-transform:uppercase;letter-spacing:.05em}.summary-grid strong{display:block;margin-top:4px;color:var(--navy);font-size:20px;letter-spacing:0;text-transform:none}.chip{display:inline-block;margin:4px;padding:5px 9px;background:var(--mint);border-radius:12px;font-size:13px;font-weight:600;color:var(--navy)}.subject-list{display:flex;flex-wrap:wrap;gap:4px}
    .strand-picker{max-width:460px;margin:0 0 16px}.selectors{display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:14px;margin:16px 0}.field{display:flex;flex-direction:column;gap:6px;font-size:13px;font-weight:700;color:var(--navy)}.field input,.field select{width:100%;padding:10px 12px;border:1px solid var(--line);border-radius:10px;background:white;font:inherit;font-weight:500;color:var(--text);transition:border-color .2s,box-shadow .2s}.field input:focus,.field select:focus{border-color:var(--teal);outline:none;box-shadow:0 0 0 3px rgba(27,127,158,.15)}.notes{display:flex;flex-direction:column;gap:10px}.notes-section{display:flex;flex-direction:column;gap:10px}.notes-title{margin:0;font-size:12px;text-transform:uppercase;letter-spacing:.06em;color:var(--teal)}.note-row{display:grid;grid-template-columns:minmax(150px,1fr) 130px 75px;align-items:center;gap:10px;padding:10px 0;border-bottom:1px solid var(--line)}.subject-evaluation{display:flex;flex-direction:column;gap:4px}.subject-evaluation span{color:var(--muted);font-size:13px}.small{max-width:130px}.clear-grade{align-self:end}.editor-actions,.card-actions{display:flex;justify-content:flex-end;gap:9px;margin-top:16px}.table-scroll{overflow:auto}table{width:100%;border-collapse:collapse}th,td{text-align:left;padding:10px;border-bottom:1px solid var(--line)}.group-row th{padding-top:16px;font-size:12px;text-transform:uppercase;letter-spacing:.05em;color:var(--teal)}.btn.danger{color:#a01818}.error-banner{color:#a01818}.notice{padding:12px;background:var(--mint);border-radius:9px}@media(max-width:700px){.selectors{grid-template-columns:1fr}.note-row{grid-template-columns:1fr 1fr}.subject-evaluation{grid-column:1/-1}}
  `],
})
export class StudentTranscriptsComponent implements OnInit, OnChanges {
  private readonly service = inject(ReleveNotesService);
  private readonly fb = inject(FormBuilder);
  readonly modifie = output<void>();
  readonly typeBacSelectionneChange = output<string>();
  readonly loading = signal(true); readonly saving = signal(false); readonly error = signal('');
  readonly releves = signal<ReleveNotes[]>([]); readonly filieres = signal<FiliereBac[]>([]);
  readonly catalogue = signal<FiliereBac[]>([]);
  readonly resume = signal<ResumeAcademique | null>(null);
  readonly filiereProfil = signal<FiliereBac | null>(null);
  @Input() typeBacSelectionne: string | null = null;
  typeBacActif: string | null = null;
  readonly edition = signal<{ id?: string; anneeScolaire: string } | null>(null);
  readonly form = this.fb.group({ niveau: this.fb.nonNullable.control<NiveauBac>('PREMIERE_BAC'), filiereCode: this.fb.nonNullable.control('', Validators.required), notes: this.fb.array([] as ReturnType<typeof this.groupeNote>[]) });
  get notes(): FormArray { return this.form.controls.notes; }
  ngOnInit() { this.charger(); }
  ngOnChanges(_changes: SimpleChanges) { this.typeBacActif = this.typeBacSelectionne; this.appliquerTypeBac(); }
  anneesDisponibles() { return ANNEES.filter(a => !this.releves().some(r => r.anneeScolaire === a.label)); }
  ajouter() {
    const code = CODE_PAR_TYPE_BAC[this.typeBacActif ?? this.typeBacSelectionne ?? ''];
    const filiere = this.catalogue().find(f => f.code === code);
    const annee = this.anneesDisponibles().find(a => a.niveau === (filiere?.niveau ?? this.anneesDisponibles()[0]?.niveau));
    if (!annee) return;
    this.edition.set({ anneeScolaire: annee.label }); this.form.controls.niveau.setValue(annee.niveau);
    this.form.controls.filiereCode.setValue(filiere?.code ?? ''); this.notes.clear();
    this.chargerFilieres(annee.niveau, () => { if (filiere) this.construireNotes(); });
  }
  modifier(r: ReleveNotes) { const niveau: NiveauBac = r.anneeScolaire.startsWith('1') ? 'PREMIERE_BAC' : 'DEUXIEME_BAC'; this.edition.set({ id: r.id, anneeScolaire: r.anneeScolaire }); this.form.controls.niveau.setValue(niveau); this.form.controls.filiereCode.setValue(r.filiereCode || ''); this.chargerFilieres(niveau, () => this.remplirNotes(r)); }
  annuler() { this.edition.set(null); this.notes.clear(); }
  niveauChange() { const n = this.form.controls.niveau.value; this.edition.update(e => e ? { ...e, anneeScolaire: this.anneeScolaire(n) } : e); this.form.controls.filiereCode.setValue(''); this.notes.clear(); this.chargerFilieres(n); }
  private anneeScolaire(niveau: NiveauBac) { return ANNEES.find(a => a.niveau === niveau)?.label ?? niveau; }
  filiereChange() { this.construireNotes(); }
  selectionnerTypeBac(type: string) { this.typeBacActif = type || null; this.appliquerTypeBac(); if (type) this.typeBacSelectionneChange.emit(type); }
  typeParCode(code: string) { return Object.keys(CODE_PAR_TYPE_BAC).find(type => CODE_PAR_TYPE_BAC[type] === code) ?? ''; }
  filiereSelectionnee() { return this.filieres().find(f => f.code === this.form.controls.filiereCode.value) ?? null; }
  evaluationsPour(matiere: MatiereBac): TypeEvaluation[] {
    return matiere.evaluation === 'CONTROLE_CONTINU'
      ? ['CONTROLE_CONTINU']
      : ['CONTROLE_CONTINU', matiere.evaluation];
  }
  lignesNotes(controle: boolean): LigneNote[] {
    const lignes: LigneNote[] = [];
    let index = 0;
    for (const matiere of this.filiereSelectionnee()?.matieres ?? []) {
      for (const evaluation of this.evaluationsPour(matiere)) {
        if ((evaluation === 'CONTROLE_CONTINU') === controle) lignes.push({ matiere, evaluation, index });
        index++;
      }
    }
    return lignes;
  }
  notesParType(releve: ReleveNotes, controle: boolean) {
    return releve.notes.filter(n => (n.typeEvaluation === 'CONTROLE_CONTINU') === controle);
  }
  groupeNote() { return this.fb.group({ matiereCode: '', matiere: '', note: this.fb.control<number | null>(null, [Validators.min(0), Validators.max(20)]), noteMax: 20, coefficient: this.fb.control<number>(1, [Validators.required, Validators.min(0.01)]), typeEvaluation: this.fb.nonNullable.control<TypeEvaluation>('CONTROLE_CONTINU') }); }
  construireNotes() { this.notes.clear(); for (const m of this.filiereSelectionnee()?.matieres ?? []) for (const evaluation of this.evaluationsPour(m)) this.notes.push(this.groupePourMatiere(m, evaluation)); }
  private groupePourMatiere(m: MatiereBac, evaluation: TypeEvaluation) { return this.fb.group({ matiereCode: m.code, matiere: m.nom, note: this.fb.control<number | null>(null, [Validators.min(0), Validators.max(20)]), noteMax: 20, coefficient: this.fb.control<number>(m.coefficient, [Validators.required, Validators.min(0.01)]), typeEvaluation: this.fb.nonNullable.control<TypeEvaluation>(evaluation) }); }
  private remplirNotes(r: ReleveNotes) {
    const parMatiereEtEvaluation = new Map(r.notes.map(note => [`${note.matiereCode}|${note.typeEvaluation}`, note]));
    this.construireNotes();
    let index = 0;
    for (const matiere of this.filiereSelectionnee()?.matieres ?? []) {
      for (const evaluation of this.evaluationsPour(matiere)) {
        const note = parMatiereEtEvaluation.get(`${matiere.code}|${evaluation}`);
        if (note) this.notes.at(index).patchValue(note);
        index++;
      }
    }
  }
  enregistrer() { if (this.form.invalid) { this.form.markAllAsTouched(); return; } const e = this.edition(), f = this.filiereSelectionnee(); if (!e || !f) return;
    const notes = this.notes.getRawValue().map(v => ({ ...v, note: v.note === null || v.note === ('' as unknown as number) ? null : Number(v.note), coefficient: Number(v.coefficient) })) as NoteMatiere[];
    this.saving.set(true); this.service.enregistrer({ anneeScolaire: this.anneeScolaire(this.form.controls.niveau.value), filiereCode: f.code, notes }).pipe(finalize(() => this.saving.set(false))).subscribe({ next: r => { this.releves.update(all => [...all.filter(x => x.id !== r.id), r]); this.edition.set(null); this.rafraichirResume(); this.modifie.emit(); }, error: err => this.error.set(this.messageErreur(err)) });
  }
  supprimer(r: ReleveNotes) { if (!window.confirm('Supprimer ce relevé de notes ?')) return; this.service.supprimer(r.id).subscribe({ next: () => { this.releves.update(all => all.filter(x => x.id !== r.id)); this.rafraichirResume(); this.modifie.emit(); }, error: err => this.error.set(this.messageErreur(err)) }); }
  fmt(n: number | null) { return n == null ? '—' : `${n.toFixed(2).replace('.', ',')}/20`; }
  libelleEvaluation(e: TypeEvaluation) { return ({ CONTROLE_CONTINU: 'Contrôle continu', EXAMEN_REGIONAL: 'Examen régional', EXAMEN_NATIONAL: 'Examen national' } as const)[e]; }
  nomFiliere(code: string | null) { return this.filieres().find(f => f.code === code)?.nom ?? code ?? 'Baccalauréat'; }
  private charger() { this.loading.set(true); forkJoin({ releves: this.service.lister(), filieres: this.service.filieres(), resume: this.service.resume() }).pipe(finalize(() => this.loading.set(false))).subscribe({ next: x => { this.releves.set(x.releves); this.filieres.set(x.filieres); this.catalogue.set(x.filieres); this.resume.set(x.resume); this.appliquerTypeBac(); }, error: e => this.error.set(this.messageErreur(e)) }); }
  private appliquerTypeBac() { const code = CODE_PAR_TYPE_BAC[this.typeBacActif ?? this.typeBacSelectionne ?? '']; this.filiereProfil.set(this.catalogue().find(f => f.code === code) ?? null); }
  private chargerFilieres(n: NiveauBac, ensuite?: () => void) { this.service.filieres(n).subscribe({ next: f => { this.filieres.set(f); ensuite?.(); }, error: e => this.error.set(this.messageErreur(e)) }); }
  private rafraichirResume() { this.service.resume().subscribe({ next: r => this.resume.set(r) }); }
  private messageErreur(e: unknown) { if (e instanceof HttpErrorResponse) { if (e.status === 401) return fr.common.sessionExpired; if (e.status === 403) return fr.common.forbidden; if (e.status === 0 || e.status === 502) return fr.common.serverUnavailable; } return fr.common.genericError; }
}
