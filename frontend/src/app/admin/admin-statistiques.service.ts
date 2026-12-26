import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable, catchError, map, of } from 'rxjs';

export interface StatistiquesUtilisateurs {
  totalUtilisateurs: number;
  etudiants: number;
  admins: number;
  comptesActifs: number;
  comptesDesactives: number;
  nouveaux7Jours: number;
  nouveaux30Jours: number;
}

export interface RepartitionVille {
  ville: string;
  ecoles: number;
}

export interface RepartitionDomaine {
  domaine: string;
  filieres: number;
}

export interface StatistiquesCatalogue {
  totalEcoles: number;
  ecolesPubliques: number;
  ecolesPrivees: number;
  totalFilieres: number;
  totalFormations: number;
  formationsAvecCritere: number;
  repartitionVilles: RepartitionVille[];
  repartitionDomaines: RepartitionDomaine[];
}

export interface StatistiquesRecommandation {
  totalSoumissions: number;
  utilisateursAyantSoumis: number;
  soumissions7Jours: number;
  soumissions30Jours: number;
  ponderationsPersonnalisees: number;
  derniereSoumission: string | null;
}

/** Résultat d'un appel de statistiques : chaque bloc gère son erreur indépendamment. */
export interface ResultatStatistiques<T> {
  donnees: T | null;
  erreur: unknown | null;
}

@Injectable({ providedIn: 'root' })
export class AdminStatistiquesService {
  private readonly http = inject(HttpClient);

  utilisateurs(): Observable<ResultatStatistiques<StatistiquesUtilisateurs>> {
    return this.appel<StatistiquesUtilisateurs>('/api/auth/statistiques', true);
  }

  catalogue(): Observable<ResultatStatistiques<StatistiquesCatalogue>> {
    return this.appel<StatistiquesCatalogue>('/api/catalog/admin/statistiques');
  }

  recommandation(): Observable<ResultatStatistiques<StatistiquesRecommandation>> {
    return this.appel<StatistiquesRecommandation>('/api/recommendation/admin/statistiques');
  }

  private appel<T>(url: string, avecIdentifiants = false): Observable<ResultatStatistiques<T>> {
    const options = avecIdentifiants ? { withCredentials: true } : {};
    return this.http.get<T>(url, options).pipe(
      map((donnees): ResultatStatistiques<T> => ({ donnees, erreur: null })),
      catchError((erreur: unknown) => of<ResultatStatistiques<T>>({ donnees: null, erreur })),
    );
  }
}
