import { HttpErrorResponse } from '@angular/common/http';

interface ChampErreur {
  field?: string;
  defaultMessage?: string;
  message?: string;
}

interface CorpsProbleme {
  title?: unknown;
  detail?: unknown;
  code?: unknown;
  errors?: unknown;
}

const MESSAGES_CODE: Record<string, string> = {
  ECOLE_NON_VIDE: 'Impossible de supprimer cette école : elle contient encore des filières.',
  FILIERE_NON_VIDE: 'Impossible de supprimer cette filière : elle contient encore des formations.',
  CRITERE_INTROUVABLE: "Cette formation n'a pas de critère d'admission à supprimer.",
  DOMAINE_INVALIDE: 'Un domaine sélectionné est invalide.',
  DOMAINE_DUPLIQUE: 'Un domaine est sélectionné plusieurs fois.',
  MATIERE_DUPLIQUEE: 'Une matière clé est présente plusieurs fois.',
  MATIERE_INVALIDE: 'Une matière clé est invalide.',
  AUTO_MODIFICATION_INTERDITE: 'Vous ne pouvez pas modifier votre propre rôle ou votre propre statut.',
  DERNIER_ADMIN_ACTIF: 'Impossible de désactiver ou rétrograder le dernier administrateur actif.',
  COMPTE_DESACTIVE: 'Ce compte est désactivé. Contactez un administrateur.',
  RESSOURCE_INTROUVABLE: 'La ressource demandée est introuvable.',
  CORPS_INVALIDE: 'Les informations envoyées sont invalides.',
  PARAMETRE_INVALIDE: 'Un paramètre de la requête est invalide.',
};

/** Code métier éventuel d'une erreur ProblemDetail renvoyée par les services. */
export function codeErreurAdmin(error: unknown): string | null {
  if (!(error instanceof HttpErrorResponse)) {
    return null;
  }
  const body = corpsProbleme(error.error);
  return body && typeof body.code === 'string' ? body.code : null;
}

/**
 * Message lisible pour l'utilisateur à partir d'une erreur HTTP d'administration :
 * code métier, erreurs de champs Bean Validation ou statut HTTP.
 */
export function messageErreurAdmin(error: unknown, fallback: string): string {
  if (!(error instanceof HttpErrorResponse)) {
    return fallback;
  }
  const body = corpsProbleme(error.error);
  const code = body && typeof body.code === 'string' ? body.code : null;
  const detail = body && typeof body.detail === 'string' && body.detail.trim() ? body.detail.trim() : null;
  if (code && code !== 'RESSOURCE_INTROUVABLE' && MESSAGES_CODE[code]) {
    return MESSAGES_CODE[code];
  }
  if (error.status === 404 && detail) {
    return detail;
  }
  if (code && MESSAGES_CODE[code]) {
    return MESSAGES_CODE[code];
  }
  if (error.status === 0) {
    return 'Serveur inaccessible. Vérifiez votre connexion puis réessayez.';
  }
  if (error.status === 401) {
    return 'Votre session a expiré. Reconnectez-vous.';
  }
  if (error.status === 403) {
    return "Accès refusé : vous n'avez pas les droits nécessaires.";
  }
  if (error.status === 404) {
    return detail ?? 'Ressource introuvable.';
  }
  if (error.status === 400) {
    const champs = messagesChamps(body);
    if (champs.length) {
      return champs.join(' ');
    }
    if (body && typeof body.detail === 'string' && body.detail.trim()) {
      return body.detail;
    }
    return 'Les informations saisies sont invalides.';
  }
  if (error.status === 409) {
    if (body && typeof body.detail === 'string') {
      return body.detail;
    }
    return 'Opération impossible : la ressource est encore utilisée.';
  }
  if (body && typeof body.detail === 'string' && body.detail.trim()) {
    return body.detail;
  }
  return fallback;
}

function corpsProbleme(value: unknown): CorpsProbleme | null {
  return typeof value === 'object' && value !== null ? (value as CorpsProbleme) : null;
}

function messagesChamps(body: CorpsProbleme | null): string[] {
  if (!body || !Array.isArray(body.errors)) {
    return [];
  }
  return (body.errors as ChampErreur[])
    .map((erreur) => {
      if (typeof erreur?.defaultMessage === 'string') {
        return erreur.defaultMessage;
      }
      return typeof erreur?.message === 'string' ? erreur.message : '';
    })
    .filter((message) => message.length > 0);
}
