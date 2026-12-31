export type CatalogKind = 'ecoles' | 'filieres';
export type StatutEcole = 'PUBLIC' | 'PRIVE';

export interface EcoleResume {
  id: number;
  nom: string;
  statut: StatutEcole;
  ville: string;
  typeConcours: string | null;
  fraisScolaire: number | null;
}

export interface FiliereResume {
  id: number;
  nom: string;
  ecole: EcoleResume;
}

export interface CritereAdmission {
  moyenneMin: number | null;
  matieresCle: string[];
}

export interface Formation {
  id: number;
  nom: string;
  niveau: string | null;
  duree: number | null;
  description: string | null;
  critere: CritereAdmission | null;
}

export interface FiliereAvecFormations {
  id: number;
  nom: string;
  formations: Formation[];
}

export interface EcoleDetail extends EcoleResume {
  filieres: FiliereAvecFormations[];
}

export interface FiliereDetail extends FiliereResume {
  formations: Formation[];
}

export interface PageResult<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
  first?: boolean;
  last?: boolean;
  empty?: boolean;
}

export interface CatalogFilters {
  nom?: string;
  statut?: StatutEcole | '';
  ville?: string;
  filiere?: string;
  fraisMax?: number | '';
  niveau?: string;
  page?: number;
  size?: number;
  sort?: string;
}
