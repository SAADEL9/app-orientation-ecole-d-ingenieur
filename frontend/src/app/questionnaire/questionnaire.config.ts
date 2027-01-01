export type QuestionnaireStepId = 'profil' | 'interets' | 'contraintes' | 'objectifs' | 'apprentissage';
export type QuestionnaireFieldKind = 'select' | 'number' | 'ordered-multiple' | 'multiple' | 'scale' | 'conditional-select';

export interface QuestionnaireOption { value: string; label: string; }
export interface QuestionnaireField {
  id: string;
  label: string;
  kind: QuestionnaireFieldKind;
  required: boolean;
  options?: QuestionnaireOption[];
  min?: number;
  max?: number;
  step?: number;
  minSelections?: number;
  maxSelections?: number;
  showWhen?: { field: string; values: string[] };
  hint?: string;
}
export interface QuestionnaireStep { id: QuestionnaireStepId; title: string; description: string; fields: QuestionnaireField[]; }

/**
 * Contrat canonique §2 : chaque option porte un code stable envoyé à l'API et
 * un libellé français affiché (résumé, puces, listes ordonnées).
 */
const option = (value: string, label: string): QuestionnaireOption => ({ value, label });
const same = (values: string[]): QuestionnaireOption[] => values.map(value => option(value, value));

const NIVEAUX = [option('2bac', '2ème année bac'), option('bachelier', 'Bachelier')];
const TYPES_BAC = [
  option('sm_a', 'SM A'),
  option('sm_b', 'SM B'),
  option('pc', 'PC'),
  option('svt', 'SVT'),
  option('ste', 'STE'),
  option('stm', 'STM'),
  option('economie', 'Économie'),
  option('autre', 'Autre'),
];
const MATIERES = [
  option('maths', 'Maths'),
  option('physique', 'Physique'),
  option('chimie', 'Chimie'),
  option('svt', 'SVT'),
  option('informatique', 'Informatique'),
  option('sciences_ingenieur', "Sciences de l'ingénieur"),
  option('langues', 'Langues'),
];
const DOMAINES = [
  option('ia', 'IA'),
  option('data', 'Data'),
  option('dev', 'Développement'),
  option('cyber', 'Cybersécurité'),
  option('telecoms', 'Télécoms'),
  option('genie_civil', 'Génie civil'),
  option('mecanique', 'Mécanique'),
  option('electrique', 'Électrique'),
  option('energie', 'Énergie'),
  option('industriel', 'Industriel'),
  option('biomedical', 'Biomédical'),
];
const ACTIVITES = [
  option('programmer', 'Programmer'),
  option('construire', 'Construire'),
  option('analyser', 'Analyser des données'),
  option('organiser', 'Organiser'),
  option('experimenter', 'Faire des expériences'),
];
const TYPES_ECOLE = [option('public', 'Public'), option('prive', 'Privé'), option('les_deux', 'Les deux')];
const BUDGETS = [
  option('moins_30k', 'Moins de 30 000 DH'),
  option('30_60k', '30 000 à 60 000 DH'),
  option('60_90k', '60 000 à 90 000 DH'),
  option('plus_90k', 'Plus de 90 000 DH'),
];
const VILLES: QuestionnaireOption[] = [
  ...same(['Casablanca', 'Rabat', 'Marrakech', 'Fès', 'Meknès', 'Tanger', 'Agadir', 'Oujda', 'Kénitra', 'El Jadida', 'Settat']),
  option('partout', 'Partout au Maroc'),
];
const METIERS = [
  option('developpeur', 'Développeur'),
  option('data_scientist', 'Data scientist'),
  option('cyber', 'Ingénieur cybersécurité'),
  option('reseaux', 'Ingénieur réseaux'),
  option('civil', 'Ingénieur civil'),
  option('mecanique', 'Ingénieur mécanique'),
  option('industriel', 'Ingénieur industriel'),
  option('energie', 'Ingénieur énergie'),
  option('inconnu', 'Je ne sais pas encore'),
];
const APRES_DIPLOME = [
  option('emploi', 'Emploi'),
  option('entrepreneuriat', 'Entrepreneuriat'),
  option('recherche', 'Recherche'),
  option('poursuite_etudes', 'Poursuite d’études'),
];
const ALTERNANCES = [option('oui', 'Oui'), option('non', 'Non'), option('peu_importe', 'Peu importe')];

export const QUESTIONNAIRE_STEPS: QuestionnaireStep[] = [
  {
    id: 'profil', title: 'Profil académique', description: 'Quelques repères sur ton parcours et tes matières.', fields: [
      { id: 'niveau', label: 'Niveau actuel', kind: 'select', required: true, options: NIVEAUX },
      { id: 'typeBac', label: 'Type de bac', kind: 'select', required: true, options: TYPES_BAC },
      { id: 'moyenne', label: 'Moyenne réelle ou estimée', kind: 'number', required: true, min: 0, max: 20, step: 0.01, hint: 'Sur 20, les décimales sont acceptées.' },
      { id: 'matieresFortes', label: 'Matières fortes', kind: 'multiple', required: true, options: MATIERES, minSelections: 1, maxSelections: 3, hint: 'Choisis de 1 à 3 matières.' },
      { id: 'niveauMaths', label: 'Comment évalues-tu ton niveau en maths ?', kind: 'scale', required: true, min: 1, max: 5 },
      { id: 'niveauSciences', label: 'Comment évalues-tu ton niveau en sciences ?', kind: 'scale', required: true, min: 1, max: 5 },
    ],
  },
  {
    id: 'interets', title: 'Intérêts', description: 'Sélectionne les sujets et activités qui te motivent.', fields: [
      { id: 'domainesPreferes', label: 'Domaines préférés, par ordre de préférence', kind: 'ordered-multiple', required: true, options: DOMAINES, minSelections: 1, maxSelections: 3, hint: 'Sélectionne jusqu’à 3 domaines. L’ordre de sélection définit ta préférence.' },
      { id: 'activites', label: 'Activités préférées', kind: 'multiple', required: true, options: ACTIVITES, minSelections: 1 },
      { id: 'domainesEviter', label: 'Domaines à éviter (facultatif)', kind: 'multiple', required: false, options: DOMAINES, maxSelections: 3, hint: 'Les domaines déjà choisis comme préférés sont masqués.' },
    ],
  },
  {
    id: 'contraintes', title: 'Contraintes', description: 'Précise tes préférences de financement et de localisation.', fields: [
      { id: 'typeEcole', label: 'Type d’école souhaité', kind: 'select', required: true, options: TYPES_ECOLE },
      { id: 'budget', label: 'Budget annuel maximal', kind: 'conditional-select', required: true, showWhen: { field: 'typeEcole', values: ['prive', 'les_deux'] }, options: BUDGETS },
      { id: 'villes', label: 'Villes acceptées', kind: 'multiple', required: true, options: VILLES, minSelections: 1, hint: '« Partout au Maroc » est exclusif.' },
    ],
  },
  {
    id: 'objectifs', title: 'Objectifs', description: 'Parlons de tes objectifs après les études.', fields: [
      { id: 'metierVise', label: 'Métier visé', kind: 'select', required: true, options: METIERS },
      { id: 'apresDiplome', label: 'Après le diplôme', kind: 'select', required: true, options: APRES_DIPLOME },
      { id: 'international', label: 'Quel intérêt pour une carrière à l’international ?', kind: 'scale', required: true, min: 1, max: 5 },
    ],
  },
  {
    id: 'apprentissage', title: 'Style d’apprentissage', description: 'Décris l’environnement d’apprentissage qui te correspond.', fields: [
      { id: 'theoriePratique', label: 'Préférence : théorie (1) ou pratique (5)', kind: 'scale', required: true, min: 1, max: 5 },
      { id: 'importanceStages', label: 'Importance des stages', kind: 'scale', required: true, min: 1, max: 5 },
      { id: 'alternance', label: 'Souhaites-tu une formation en alternance ?', kind: 'select', required: true, options: ALTERNANCES },
    ],
  },
];
