import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';

export interface StudentProfile {
  typeBacOuDiplome: string | null;
  anneeBac: number | null;
  mentionBac: string | null;
  moyenneBac: number | null;
  moyenneExamenRegional: number | null;
  moyenneExamenNational: number | null;
  moyenne: number | null;
  ville: string | null;
  complet: boolean;
  modifieLe: string | null;
}

export interface StudentProfilePayload {
  typeBacOuDiplome: string;
  ville: string;
  anneeBac: number | null;
  mentionBac: string | null;
  moyenneBac: number | null;
  moyenneExamenRegional: number | null;
  moyenneExamenNational: number | null;
}

@Injectable({ providedIn: 'root' })
export class StudentProfileService {
  private readonly http = inject(HttpClient);
  private readonly api = '/api/profile';

  charger() {
    return this.http.get<StudentProfile>(this.api);
  }

  enregistrer(profil: StudentProfilePayload) {
    return this.http.put<StudentProfile>(this.api, profil);
  }
}
