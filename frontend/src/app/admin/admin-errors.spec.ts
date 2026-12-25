import { HttpErrorResponse } from '@angular/common/http';
import { codeErreurAdmin, messageErreurAdmin } from './admin-errors';

describe('admin-errors', () => {
  function erreur(status: number, body: unknown): HttpErrorResponse {
    return new HttpErrorResponse({ status, error: body });
  }

  it('traduit le code ECOLE_NON_VIDE en message métier', () => {
    const error = erreur(409, { code: 'ECOLE_NON_VIDE', detail: 'Impossible de supprimer' });

    expect(codeErreurAdmin(error)).toBe('ECOLE_NON_VIDE');
    expect(messageErreurAdmin(error, 'échec')).toContain('contient encore des filières');
  });

  it('traduit le code FILIERE_NON_VIDE en message métier', () => {
    const error = erreur(409, { code: 'FILIERE_NON_VIDE', detail: 'Impossible de supprimer' });

    expect(messageErreurAdmin(error, 'échec')).toContain('contient encore des formations');
  });

  it('concatène les messages de champs d’une erreur de validation 400', () => {
    const error = erreur(400, {
      title: 'Bad Request',
      errors: [
        { field: 'nom', defaultMessage: 'Le nom est obligatoire' },
        { field: 'ville', defaultMessage: 'La ville est obligatoire' },
      ],
    });

    expect(messageErreurAdmin(error, 'échec')).toBe('Le nom est obligatoire La ville est obligatoire');
  });

  it('utilise le détail d’une erreur 400 sans liste de champs', () => {
    const error = erreur(400, { code: 'DOMAINE_INVALIDE', detail: 'Domaine inconnu : quantique' });

    expect(messageErreurAdmin(error, 'échec')).toBe('Un domaine sélectionné est invalide.');
  });

  it('gère les statuts 401, 403, 404 et réseau', () => {
    expect(messageErreurAdmin(erreur(401, {}), 'échec')).toContain('session');
    expect(messageErreurAdmin(erreur(403, {}), 'échec')).toContain('Accès refusé');
    expect(messageErreurAdmin(erreur(404, { detail: 'Formation 9 introuvable' }), 'échec'))
      .toBe('Formation 9 introuvable');
    expect(messageErreurAdmin(erreur(0, null), 'échec')).toContain('Serveur inaccessible');
  });

  it('retombe sur le message fourni pour un statut inattendu ou une valeur non HTTP', () => {
    expect(messageErreurAdmin(erreur(500, { detail: 'Erreur interne' }), 'échec')).toBe('Erreur interne');
    expect(messageErreurAdmin(erreur(500, null), 'échec')).toBe('échec');
    expect(messageErreurAdmin(new Error('boom'), 'échec')).toBe('échec');
    expect(codeErreurAdmin(new Error('boom'))).toBeNull();
  });
});
