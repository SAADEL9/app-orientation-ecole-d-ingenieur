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

const options = (values: string[]): QuestionnaireOption[] => values.map(value => ({ value, label: value }));
const domaines = ['IA', 'Data', 'Développement', 'Cybersécurité', 'Télécoms', 'Génie civil', 'Mécanique', 'Électrique', 'Énergie', 'Industriel'];

export const QUESTIONNAIRE_STEPS: QuestionnaireStep[] = [
  {
    id: 'profil', title: 'Profil académique', description: 'Quelques repères sur ton parcours et tes matières.', fields: [
      { id: 'niveau', label: 'Niveau actuel', kind: 'select', required: true, options: options(['2ème année bac', 'Bachelier']) },
      { id: 'typeBac', label: 'Type de bac', kind: 'select', required: true, options: options(['SM A', 'SM B', 'PC', 'SVT', 'STE', 'STM', 'Économie', 'Autre']) },
      { id: 'moyenne', label: 'Moyenne réelle ou estimée', kind: 'number', required: true, min: 0, max: 20, step: 0.01, hint: 'Sur 20, les décimales sont acceptées.' },
      { id: 'matieresFortes', label: 'Matières fortes', kind: 'multiple', required: true, options: options(['Maths', 'Physique', 'Chimie', 'SVT', 'Informatique', "Sciences de l'ingénieur", 'Langues']), minSelections: 1, maxSelections: 3, hint: 'Choisis de 1 à 3 matières.' },
      { id: 'niveauMaths', label: 'Comment évalues-tu ton niveau en maths ?', kind: 'scale', required: true, min: 1, max: 5 },
      { id: 'niveauSciences', label: 'Comment évalues-tu ton niveau en sciences ?', kind: 'scale', required: true, min: 1, max: 5 },
    ],
  },
  {
    id: 'interets', title: 'Intérêts', description: 'Sélectionne les sujets et activités qui te motivent.', fields: [
      { id: 'domainesPreferes', label: 'Domaines préférés, par ordre de préférence', kind: 'ordered-multiple', required: true, options: options(domaines), minSelections: 1, maxSelections: 3, hint: 'Sélectionne jusqu’à 3 domaines. L’ordre de sélection définit ta préférence.' },
      { id: 'activites', label: 'Activités préférées', kind: 'multiple', required: true, options: options(['Programmer', 'Construire', 'Analyser des données', 'Organiser', 'Faire des expériences']), minSelections: 1 },
      { id: 'domainesEviter', label: 'Domaines à éviter (facultatif)', kind: 'multiple', required: false, options: options(domaines), hint: 'Les domaines déjà choisis comme préférés sont masqués.' },
    ],
  },
  {
    id: 'contraintes', title: 'Contraintes', description: 'Précise tes préférences de financement et de localisation.', fields: [
      { id: 'typeEcole', label: 'Type d’école souhaité', kind: 'select', required: true, options: options(['Public', 'Privé', 'Les deux']) },
      { id: 'budget', label: 'Budget annuel maximal', kind: 'conditional-select', required: true, showWhen: { field: 'typeEcole', values: ['Privé', 'Les deux'] }, options: options(['Moins de 30 000 DH', '30 000 à 60 000 DH', '60 000 à 90 000 DH', 'Plus de 90 000 DH']) },
      { id: 'villes', label: 'Villes acceptées', kind: 'multiple', required: true, options: options(['Casablanca', 'Rabat', 'Marrakech', 'Fès', 'Meknès', 'Tanger', 'Agadir', 'Oujda', 'Kénitra', 'El Jadida', 'Settat', 'Partout au Maroc']), minSelections: 1, hint: '« Partout au Maroc » est exclusif.' },
    ],
  },
  {
    id: 'objectifs', title: 'Objectifs', description: 'Parlons de tes objectifs après les études.', fields: [
      { id: 'metierVise', label: 'Métier visé', kind: 'select', required: true, options: options(['Développeur', 'Data scientist', 'Ingénieur cybersécurité', 'Ingénieur réseaux', 'Ingénieur civil', 'Ingénieur mécanique', 'Ingénieur industriel', 'Ingénieur énergie', 'Je ne sais pas encore']) },
      { id: 'apresDiplome', label: 'Après le diplôme', kind: 'select', required: true, options: options(['Emploi', 'Entrepreneuriat', 'Recherche', 'Poursuite d’études']) },
      { id: 'international', label: 'Quel intérêt pour une carrière à l’international ?', kind: 'scale', required: true, min: 1, max: 5 },
    ],
  },
  {
    id: 'apprentissage', title: 'Style d’apprentissage', description: 'Décris l’environnement d’apprentissage qui te correspond.', fields: [
      { id: 'theoriePratique', label: 'Préférence : théorie (1) ou pratique (5)', kind: 'scale', required: true, min: 1, max: 5 },
      { id: 'importanceStages', label: 'Importance des stages', kind: 'scale', required: true, min: 1, max: 5 },
      { id: 'alternance', label: 'Souhaites-tu une formation en alternance ?', kind: 'select', required: true, options: options(['Oui', 'Non', 'Peu importe']) },
    ],
  },
];
