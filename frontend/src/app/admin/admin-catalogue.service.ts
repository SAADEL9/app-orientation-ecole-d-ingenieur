import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import {
  CritereAdmission,
  EcoleDetail,
  EcoleResume,
  FiliereResume,
  PageResult,
  StatutEcole,
} from '../catalog/catalog.models';
import { DomaineCode } from './domaines-admin';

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

/** Filière telle qu'exposée par le catalogue public (avec ses domaines). */
export interface FiliereAdmin extends FiliereResume {
  domaines: DomaineCode[];
}

/** Corps attendu par la création et la modification d'une filière. */
export interface FiliereAdminRequest {
  nom: string;
  ecoleId: number;
  domaines: DomaineCode[];
}

/** Formation telle que renvoyée par les lectures et écritures admin. */
export interface FormationAdmin {
  id: number;
  nom: string;
  niveau: string | null;
  duree: number | null;
  description: string | null;
  critere: CritereAdmission | null;
  alternance: boolean | null;
}

/** Fiche détaillée d'une filière avec ses formations. */
export interface FiliereAdminDetail extends FiliereAdmin {
  formations: FormationAdmin[];
}

/** Corps attendu par la création et la modification d'une formation. */
export interface FormationAdminRequest {
  nom: string;
  niveau: string | null;
  duree: number | null;
  description: string | null;
  alternance: boolean;
}

/** Corps attendu par l'enregistrement d'un critère d'admission. */
export interface CritereAdmissionAdminRequest {
  moyenneMin: number | null;
  matieresCle: string[];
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

  /** Liste complète (jusqu'à 100 entrées) des filières pour l'écran d'administration. */
  listerFilieres() {
    return this.http.get<PageResult<FiliereAdmin>>(`${this.api}/filieres`, {
      params: new HttpParams().set('size', 100),
    });
  }

  /** Fiche détaillée d'une filière (formations et critères). */
  filiere(id: number) {
    return this.http.get<FiliereAdminDetail>(`${this.api}/filieres/${id}`);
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

  creerFiliere(filiere: FiliereAdminRequest) {
    return this.http.post<FiliereAdminDetail>(`${this.api}/admin/filieres`, filiere);
  }

  modifierFiliere(id: number, filiere: FiliereAdminRequest) {
    return this.http.put<FiliereAdminDetail>(`${this.api}/admin/filieres/${id}`, filiere);
  }

  supprimerFiliere(id: number) {
    return this.http.delete<void>(`${this.api}/admin/filieres/${id}`);
  }

  creerFormation(filiereId: number, formation: FormationAdminRequest) {
    return this.http.post<FormationAdmin>(
      `${this.api}/admin/filieres/${filiereId}/formations`,
      formation,
    );
  }

  modifierFormation(id: number, formation: FormationAdminRequest) {
    return this.http.put<FormationAdmin>(`${this.api}/admin/formations/${id}`, formation);
  }

  supprimerFormation(id: number) {
    return this.http.delete<void>(`${this.api}/admin/formations/${id}`);
  }

  enregistrerCritere(idFormation: number, critere: CritereAdmissionAdminRequest) {
    return this.http.put<CritereAdmission>(
      `${this.api}/admin/formations/${idFormation}/critere-admission`,
      critere,
    );
  }

  supprimerCritere(idFormation: number) {
    return this.http.delete<void>(
      `${this.api}/admin/formations/${idFormation}/critere-admission`,
    );
  }
}
