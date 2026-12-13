import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';

export interface StudentProfile {
  niveauEtudes: string | null;
  typeBacOuDiplome: string | null;
  moyenne: number | null;
  ville: string | null;
  complet: boolean;
  modifieLe: string | null;
}

export interface StudentProfilePayload {
  niveauEtudes: string;
  typeBacOuDiplome: string;
  moyenne: number;
  ville: string;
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
