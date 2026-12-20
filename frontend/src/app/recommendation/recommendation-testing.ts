import {
  ConditionsAcces,
  CritereNonEvaluable,
  CritereScore,
  DerniereSoumission,
  EcoleRecommandee,
  FormationRecommandee,
  PointAttention,
  Ponderation,
  PonderationDetail,
  RecommandationFiliere,
  RecommandationResponse,
} from './recommendation.models';

/** Poids par défaut alignés sur le moteur backend (30/25/20/15/10). */
export const PONDERATION_DEFAUTS: Ponderation = {
  academique: 30,
  domaine: 25,
  contraintes: 20,
  objectifs: 15,
  alternance: 10,
};

export function ponderation(overrides: Partial<Ponderation> = {}): Ponderation {
  return { ...PONDERATION_DEFAUTS, ...overrides };
}

export function ponderationDetail(overrides: Partial<PonderationDetail> = {}): PonderationDetail {
  const { poidsEffectifs, ...reste } = overrides;
  return {
    ...ponderation(),
    personnalisee: false,
    ...reste,
    poidsEffectifs: poidsEffectifs ? { ...poidsEffectifs } : ponderation(),
  };
}

export function ecoleRecommandee(overrides: Partial<EcoleRecommandee> = {}): EcoleRecommandee {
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

export function formationRecommandee(overrides: Partial<FormationRecommandee> = {}): FormationRecommandee {
  return {
    id: 11,
    nom: 'Cycle ingénieur',
    niveau: 'Cycle ingénieur',
    duree: 5,
    alternance: false,
    ...overrides,
  };
}

export function conditionsAcces(overrides: Partial<ConditionsAcces> = {}): ConditionsAcces {
  return {
    moyenneMin: 13,
    matieresCle: ['Mathématiques'],
    typeConcours: 'Concours',
    fraisScolaire: 45000,
    statut: 'PRIVE',
    ville: 'Casablanca',
    niveau: 'Cycle ingénieur',
    duree: 5,
    ...overrides,
  };
}

export function critereScore(overrides: Partial<CritereScore> = {}): CritereScore {
  return {
    cle: 'academique',
    libelle: 'Adéquation académique',
    poids: 30,
    poidsEffectif: 30,
    sousScore: 82,
    contribution: 25,
    explication: 'Ta moyenne de 16,00 dépasse le seuil de 13,00.',
    ...overrides,
  };
}

export function pointAttention(overrides: Partial<PointAttention> = {}): PointAttention {
  return {
    code: 'ADMISSION_SUR_CONCOURS',
    gravite: 'INFO',
    message: 'Admission sur concours.',
    ...overrides,
  };
}

export function recommandationFiliere(
  overrides: Partial<RecommandationFiliere> = {},
): RecommandationFiliere {
  return {
    rang: 1,
    filiereId: 1,
    filiereNom: 'Génie informatique',
    ecole: ecoleRecommandee(),
    domaines: ['dev', 'data'],
    formation: formationRecommandee(),
    score: 78,
    admissible: true,
    conditionsAcces: conditionsAcces(),
    criteres: [critereScore()],
    pointsAttention: [pointAttention()],
    ...overrides,
  };
}

export function critereNonEvaluable(overrides: Partial<CritereNonEvaluable> = {}): CritereNonEvaluable {
  return {
    cle: 'theoriePratique',
    raison: 'Aucune donnée équivalente au catalogue',
    ...overrides,
  };
}

export function recommandationResponse(
  overrides: Partial<RecommandationResponse> = {},
): RecommandationResponse {
  const items = overrides.items ?? [recommandationFiliere()];
  return {
    calculeLe: '2026-12-19T10:00:00Z',
    profilUtilise: true,
    ponderation: ponderationDetail(),
    page: 0,
    size: 20,
    total: items.length,
    items,
    criteresNonEvaluables: [
      critereNonEvaluable(),
      critereNonEvaluable({ cle: 'importanceStages' }),
      critereNonEvaluable({ cle: 'apresDiplome' }),
      critereNonEvaluable({ cle: 'international' }),
    ],
    ...overrides,
  };
}

export function derniereSoumission(
  overrides: Partial<DerniereSoumission> = {},
): DerniereSoumission {
  return {
    id: '11111111-1111-1111-1111-111111111111',
    submittedAt: '2026-12-19T09:30:00Z',
    version: 2,
    ...overrides,
  };
}
