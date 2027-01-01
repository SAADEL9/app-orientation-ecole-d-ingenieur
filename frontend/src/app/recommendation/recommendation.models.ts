import { HttpErrorResponse } from '@angular/common/http';

/** Codes canoniques des domaines d'ingénierie (vocabulaire partagé catalogue/questionnaire). */
export type DomaineCode =
  | 'ia'
  | 'data'
  | 'dev'
  | 'cyber'
  | 'telecoms'
  | 'genie_civil'
  | 'mecanique'
  | 'electrique'
  | 'energie'
  | 'industriel'
  | 'biomedical';

export type StatutEcole = 'PUBLIC' | 'PRIVE';
export type GravitePointAttention = 'BLOQUANT' | 'ATTENTION' | 'INFO';

export const CODE_QUESTIONNAIRE_ABSENT = 'QUESTIONNAIRE_ABSENT';

/** Corps d'erreur RFC 9457 renvoyé par recommendation-service. */
export interface ProblemDetail {
  type?: string;
  title?: string;
  status?: number;
  detail?: string;
  code?: string;
  champs?: Record<string, string>;
}

/** Cinq pondérations ajustables par l'utilisateur (entiers 0–100). */
export interface Ponderation {
  academique: number;
  domaine: number;
  contraintes: number;
  objectifs: number;
  alternance: number;
}

/** Poids par défaut alignés sur le moteur backend (30/25/20/15/10). */
export const PONDERATION_DEFAUTS: Ponderation = {
  academique: 30,
  domaine: 25,
  contraintes: 20,
  objectifs: 15,
  alternance: 10,
};

/** Pondération enregistrée ou d'aperçu, avec les poids normalisés côté serveur. */
export interface PonderationDetail extends Ponderation {
  poidsEffectifs: Ponderation;
  personnalisee: boolean;
}

export interface EcoleRecommandee {
  id: number;
  nom: string;
  statut: StatutEcole;
  ville: string | null;
  typeConcours: string | null;
  fraisScolaire: number | null;
}

export interface FormationRecommandee {
  id: number;
  nom: string;
  niveau: string | null;
  duree: number | null;
  alternance: boolean | null;
}

export interface ConditionsAcces {
  moyenneMin: number | null;
  matieresCle: string[];
  typeConcours: string | null;
  fraisScolaire: number | null;
  statut: StatutEcole | null;
  ville: string | null;
  niveau: string | null;
  duree: number | null;
}

export interface CritereScore {
  cle: string;
  libelle: string;
  poids: number;
  poidsEffectif: number;
  sousScore: number;
  contribution: number;
  explication: string;
}

export interface PointAttention {
  code: string;
  gravite: GravitePointAttention;
  message: string;
}

export interface RecommandationFiliere {
  rang: number;
  filiereId: number;
  filiereNom: string;
  ecole: EcoleRecommandee | null;
  domaines: DomaineCode[];
  formation: FormationRecommandee | null;
  score: number;
  admissible: boolean;
  conditionsAcces: ConditionsAcces;
  criteres: CritereScore[];
  pointsAttention: PointAttention[];
}

export interface CritereNonEvaluable {
  cle: string;
  raison: string;
}

export interface RecommandationResponse {
  calculeLe: string;
  profilUtilise: boolean;
  ponderation: PonderationDetail;
  page: number;
  size: number;
  total: number;
  items: RecommandationFiliere[];
  criteresNonEvaluables: CritereNonEvaluable[];
}

export interface DerniereSoumission {
  id: string;
  submittedAt: string;
  version: number;
}

/**
 * Erreur typée des appels de recommandation : conserve le statut HTTP et le
 * code métier du ProblemDetail afin de distinguer un questionnaire absent
 * (404 QUESTIONNAIRE_ABSENT) d'une panne ou d'une saisie invalide.
 */
export class RecommendationApiError extends Error {
  readonly status: number;
  readonly code: string | null;
  readonly titre: string | null;
  readonly detail: string | null;
  readonly champs: Readonly<Record<string, string>>;

  constructor(
    message: string,
    options: {
      status?: number;
      code?: string | null;
      titre?: string | null;
      detail?: string | null;
      champs?: Record<string, string>;
    } = {},
  ) {
    super(message);
    this.name = 'RecommendationApiError';
    this.status = options.status ?? 0;
    this.code = options.code ?? null;
    this.titre = options.titre ?? null;
    this.detail = options.detail ?? null;
    this.champs = options.champs ? { ...options.champs } : {};
  }

  /** Vrai uniquement quand le serveur signale l'absence de questionnaire. */
  get estQuestionnaireAbsent(): boolean {
    return this.code === CODE_QUESTIONNAIRE_ABSENT;
  }

  static depuis(error: unknown): RecommendationApiError {
    if (error instanceof RecommendationApiError) {
      return error;
    }
    if (error instanceof HttpErrorResponse) {
      const body = corpsProbleme(error.error);
      const titre = typeof body.title === 'string' ? body.title : null;
      const detail = typeof body.detail === 'string' ? body.detail : null;
      const code = typeof body.code === 'string' ? body.code : null;
      const message = detail ?? titre ?? (error.message || `Erreur HTTP ${error.status}`);
      return new RecommendationApiError(message, {
        status: error.status,
        code,
        titre,
        detail,
        champs: extraireChamps(body.champs),
      });
    }
    const message = error instanceof Error && error.message ? error.message : 'Erreur inconnue';
    return new RecommendationApiError(message);
  }
}

function corpsProbleme(body: unknown): Partial<ProblemDetail> {
  if (!body || typeof body !== 'object' || Array.isArray(body)) {
    return {};
  }
  return body as Partial<ProblemDetail>;
}

function extraireChamps(valeur: unknown): Record<string, string> {
  if (!valeur || typeof valeur !== 'object' || Array.isArray(valeur)) {
    return {};
  }
  const champs: Record<string, string> = {};
  for (const [cle, message] of Object.entries(valeur as Record<string, unknown>)) {
    if (typeof message === 'string') {
      champs[cle] = message;
    }
  }
  return champs;
}
