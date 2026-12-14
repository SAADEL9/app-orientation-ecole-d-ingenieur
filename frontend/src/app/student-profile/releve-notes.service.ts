import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';

export type NiveauBac = 'PREMIERE_BAC' | 'DEUXIEME_BAC';
export type TypeEvaluation = 'CONTROLE_CONTINU' | 'EXAMEN_REGIONAL' | 'EXAMEN_NATIONAL';
export interface MatiereBac { code: string; nom: string; categorie: string; evaluation: TypeEvaluation; coefficient: number; }
export interface FiliereBac { code: string; nom: string; niveau: NiveauBac; matieres: MatiereBac[]; }
export interface NoteMatiere {
  id?: string; matiereCode: string; matiere: string; note: number | null; noteMax: number;
  coefficient: number; typeEvaluation: TypeEvaluation; categorie?: string;
}
export interface ReleveNotes {
  id: string; anneeScolaire: string; filiereCode: string | null; moyenne: number | null; notes: NoteMatiere[];
}
export interface ResumeAcademique {
  moyenneGenerale: number | null; moyennePremiereBac: number | null; moyenneDeuxiemeBac: number | null;
  progression: number | null; moyennesParCategorie: { categorie: string; moyenne: number }[];
  meilleuresMatieres: { matiereCode: string; matiere: string; categorie: string; note: number }[];
}

@Injectable({ providedIn: 'root' })
export class ReleveNotesService {
  private readonly http = inject(HttpClient);
  private readonly api = '/api/profile';

  filieres(niveau?: NiveauBac) {
    const options = niveau ? { params: { niveau } } : {};
    return this.http.get<FiliereBac[]>(`${this.api}/catalogue/filieres`, options);
  }
  lister() { return this.http.get<ReleveNotes[]>(`${this.api}/releves`); }
  resume() { return this.http.get<ResumeAcademique>(`${this.api}/releves/resume`); }
  enregistrer(releve: { anneeScolaire: string; filiereCode: string; notes: NoteMatiere[] }) {
    return this.http.put<ReleveNotes>(`${this.api}/releves`, releve);
  }
  supprimer(id: string) { return this.http.delete<void>(`${this.api}/releves/${id}`); }
}
