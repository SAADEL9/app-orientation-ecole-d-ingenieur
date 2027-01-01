import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import {
  CatalogFilters,
  EcoleDetail,
  EcoleResume,
  FiliereDetail,
  FiliereResume,
  PageResult,
} from './catalog.models';

@Injectable({ providedIn: 'root' })
export class CatalogService {
  private readonly http = inject(HttpClient);
  private readonly api = '/api/catalog';

  ecoles(filters: CatalogFilters = {}) {
    return this.http.get<PageResult<EcoleResume>>(`${this.api}/ecoles`, {
      params: this.toParams(filters),
    });
  }

  filieres(filters: CatalogFilters = {}) {
    return this.http.get<PageResult<FiliereResume>>(`${this.api}/filieres`, {
      params: this.toParams(filters),
    });
  }

  ecole(id: number) {
    return this.http.get<EcoleDetail>(`${this.api}/ecoles/${id}`);
  }

  filiere(id: number) {
    return this.http.get<FiliereDetail>(`${this.api}/filieres/${id}`);
  }

  comparerEcoles(ids: number[]) {
    return this.http.get<{ ecoles: EcoleDetail[] }>(`${this.api}/ecoles/comparaison`, {
      params: new HttpParams().set('ids', ids.join(',')),
    });
  }

  comparerFilieres(ids: number[]) {
    return this.http.get<{ filieres: FiliereDetail[] }>(`${this.api}/filieres/comparaison`, {
      params: new HttpParams().set('ids', ids.join(',')),
    });
  }

  private toParams(filters: CatalogFilters): HttpParams {
    let params = new HttpParams();
    if (filters.nom?.trim()) params = params.set('nom', filters.nom.trim());
    if (filters.statut) params = params.set('statut', filters.statut);
    if (filters.ville?.trim()) params = params.set('ville', filters.ville.trim());
    if (filters.filiere?.trim()) params = params.set('filiere', filters.filiere.trim());
    if (filters.fraisMax !== '' && filters.fraisMax !== undefined) {
      params = params.set('fraisMax', filters.fraisMax);
    }
    if (filters.niveau?.trim()) params = params.set('niveau', filters.niveau.trim());
    if (filters.page !== undefined) params = params.set('page', filters.page);
    if (filters.size !== undefined) params = params.set('size', filters.size);
    if (filters.sort) params = params.set('sort', filters.sort);
    return params;
  }
}
