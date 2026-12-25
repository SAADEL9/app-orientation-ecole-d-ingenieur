import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import {
  EcoleDetail,
  EcoleResume,
  PageResult,
  StatutEcole,
} from '../catalog/catalog.models';

/** École telle que renvoyée par les lectures du catalogue. */
export type EcoleAdmin = EcoleResume;

/** Corps attendu par la création et la modification d'une école. */
export interface EcoleAdminRequest {
  nom: string;
  statut: StatutEcole;
  ville: string;
  typeConcours: string | null;
  fraisScolaire: number | null;
}

@Injectable({ providedIn: 'root' })
export class AdminCatalogueService {
  private readonly http = inject(HttpClient);
  private readonly api = '/api/catalog';

  /** Liste complète (jusqu'à 100 entrées) des écoles pour l'écran d'administration. */
  listerEcoles() {
    return this.http.get<PageResult<EcoleAdmin>>(`${this.api}/ecoles`, {
      params: new HttpParams().set('size', 100),
    });
  }

  creerEcole(ecole: EcoleAdminRequest) {
    return this.http.post<EcoleDetail>(`${this.api}/admin/ecoles`, ecole);
  }

  modifierEcole(id: number, ecole: EcoleAdminRequest) {
    return this.http.put<EcoleDetail>(`${this.api}/admin/ecoles/${id}`, ecole);
  }

  supprimerEcole(id: number) {
    return this.http.delete<void>(`${this.api}/admin/ecoles/${id}`);
  }
}
