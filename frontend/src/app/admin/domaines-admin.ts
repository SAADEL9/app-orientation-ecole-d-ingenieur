/** Code d'un domaine d'ingénierie tel que l'expose le catalogue. */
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

export interface DomaineAdmin {
  readonly code: DomaineCode;
  readonly libelle: string;
}

/** Les 11 domaines du catalogue, dans l'ordre d'affichage des cases à cocher. */
export const DOMAINES_ADMIN: readonly DomaineAdmin[] = [
  { code: 'ia', libelle: 'Intelligence artificielle' },
  { code: 'data', libelle: 'Data et Big Data' },
  { code: 'dev', libelle: 'Développement logiciel' },
  { code: 'cyber', libelle: 'Cybersécurité' },
  { code: 'telecoms', libelle: 'Télécommunications' },
  { code: 'genie_civil', libelle: 'Génie civil' },
  { code: 'mecanique', libelle: 'Génie mécanique' },
  { code: 'electrique', libelle: 'Génie électrique' },
  { code: 'energie', libelle: 'Énergies' },
  { code: 'industriel', libelle: 'Génie industriel' },
  { code: 'biomedical', libelle: 'Génie biomédical' },
];

/** Libellé français d'un code de domaine ; retombe sur le code brut si inconnu. */
export function libelleDomaine(code: string): string {
  return DOMAINES_ADMIN.find((domaine) => domaine.code === code)?.libelle ?? code;
}

/** Matières clés suggérées, issues du jeu de données de référence. */
export const MATIERES_SUGGESTIONS: readonly string[] = [
  'Mathématiques',
  'Physique',
  'Chimie',
  'Informatique',
  'Anglais',
  'Sciences de la vie',
  'Technologie',
];
