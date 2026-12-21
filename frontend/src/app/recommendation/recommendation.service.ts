import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable, catchError, throwError } from 'rxjs';
import {
  DerniereSoumission,
  Ponderation,
  PonderationDetail,
  RecommendationApiError,
  RecommandationResponse,
} from './recommendation.models';

/**
 * Accès à l'API de recommandation via la gateway (préfixe `/api`, jamais de
 * double préfixe ni d'URL absolue). Toutes les erreurs sont converties en
 * {@link RecommendationApiError} pour exposer le `code` du ProblemDetail.
 */
@Injectable({ providedIn: 'root' })
export class RecommendationService {
  private readonly http = inject(HttpClient);
  private readonly api = '/api/recommendation';

  getRecommandations(page = 0, size = 20): Observable<RecommandationResponse> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http
      .get<RecommandationResponse>(`${this.api}/recommandations`, { params })
      .pipe(catchError((error: unknown) => this.convertirErreur(error)));
  }

  previsualiser(poids: Ponderation, page?: number, size?: number): Observable<RecommandationResponse> {
    let params = new HttpParams();
    if (page !== undefined) params = params.set('page', page);
    if (size !== undefined) params = params.set('size', size);
    return this.http
      .post<RecommandationResponse>(`${this.api}/recommandations/apercu`, poids, { params })
      .pipe(catchError((error: unknown) => this.convertirErreur(error)));
  }

  getPonderation(): Observable<PonderationDetail> {
    return this.http
      .get<PonderationDetail>(`${this.api}/ponderation`)
      .pipe(catchError((error: unknown) => this.convertirErreur(error)));
  }

  enregistrerPonderation(poids: Ponderation): Observable<PonderationDetail> {
    return this.http
      .put<PonderationDetail>(`${this.api}/ponderation`, poids)
      .pipe(catchError((error: unknown) => this.convertirErreur(error)));
  }

  getDerniereSoumission(): Observable<DerniereSoumission> {
    return this.http
      .get<DerniereSoumission>(`${this.api}/questionnaire/derniere`)
      .pipe(catchError((error: unknown) => this.convertirErreur(error)));
  }

  private convertirErreur(error: unknown): Observable<never> {
    return throwError(() => RecommendationApiError.depuis(error));
  }
}
