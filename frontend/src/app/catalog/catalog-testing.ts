import { HttpRequest } from '@angular/common/http';
import { convertToParamMap } from '@angular/router';
import { BehaviorSubject } from 'rxjs';
import { EcoleDetail, EcoleResume, FiliereDetail, FiliereResume, PageResult } from './catalog.models';

interface ActivatedRouteStubOptions {
  data?: Record<string, unknown>;
  params?: Record<string, string>;
  query?: Record<string, string>;
}

/**
 * Minimal ActivatedRoute replacement for component tests: exposes the observable
 * maps the components subscribe to, plus the snapshot they read synchronously.
 */
export function createActivatedRouteStub(options: ActivatedRouteStubOptions = {}) {
  const paramMap = new BehaviorSubject(convertToParamMap(options.params ?? {}));
  const queryParamMap = new BehaviorSubject(convertToParamMap(options.query ?? {}));
  const snapshot = {
    data: options.data ?? {},
    paramMap: paramMap.value,
    queryParamMap: queryParamMap.value,
    queryParams: options.query ?? {},
  };

  return {
    snapshot,
    paramMap: paramMap.asObservable(),
    queryParamMap: queryParamMap.asObservable(),
    setParams(params: Record<string, string>) {
      snapshot.paramMap = convertToParamMap(params);
      paramMap.next(snapshot.paramMap);
    },
    setQuery(query: Record<string, string>) {
      snapshot.queryParamMap = convertToParamMap(query);
      snapshot.queryParams = query;
      queryParamMap.next(snapshot.queryParamMap);
    },
  };
}

export function ecoleResume(overrides: Partial<EcoleResume> = {}): EcoleResume {
  return {
    id: 1,
    nom: 'École fictive Atlas',
    statut: 'PRIVE',
    ville: 'Casablanca',
    typeConcours: 'Concours',
    fraisScolaire: 45000,
    ...overrides,
  };
}

export function ecoleDetail(overrides: Partial<EcoleDetail> = {}): EcoleDetail {
  return { ...ecoleResume(), filieres: [], ...overrides };
}

export function filiereResume(overrides: Partial<FiliereResume> = {}): FiliereResume {
  return { id: 1, nom: 'Génie informatique', ecole: ecoleResume(), ...overrides };
}

export function filiereDetail(overrides: Partial<FiliereDetail> = {}): FiliereDetail {
  return { ...filiereResume(), formations: [], ...overrides };
}

export function pageResult<T>(content: T[], overrides: Partial<PageResult<T>> = {}): PageResult<T> {
  return {
    content,
    totalElements: content.length,
    totalPages: 1,
    number: 0,
    size: 20,
    ...overrides,
  };
}

/** Matches a request on its path, ignoring the query string. */
export function matchesUrl(url: string) {
  return (request: HttpRequest<unknown>) => request.url === url;
}
