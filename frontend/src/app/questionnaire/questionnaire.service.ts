import { Injectable } from '@angular/core';

export interface QuestionnaireDraft {
  answers: Record<string, unknown>;
  lastStep: number;
}

const STORAGE_KEY = 'masari.questionnaire.draft.v1';

@Injectable({ providedIn: 'root' })
export class QuestionnaireService {
  saveDraft(draft: QuestionnaireDraft): void {
    try { localStorage.setItem(STORAGE_KEY, JSON.stringify(draft)); } catch { /* Storage may be disabled or full. */ }
  }

  loadDraft(): QuestionnaireDraft | null {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      if (!raw) return null;
      const value: unknown = JSON.parse(raw);
      if (!value || typeof value !== 'object') return null;
      const draft = value as Partial<QuestionnaireDraft>;
      if (!draft.answers || typeof draft.answers !== 'object' || Array.isArray(draft.answers)) return null;
      return { answers: draft.answers as Record<string, unknown>, lastStep: Number.isInteger(draft.lastStep) ? Math.max(0, Math.min(4, draft.lastStep!)) : 0 };
    } catch { return null; }
  }

  submit(answers: Record<string, unknown>): string {
    const json = JSON.stringify(answers, null, 2);
    console.log('Questionnaire d’orientation soumis :', JSON.parse(json));
    try { localStorage.removeItem(STORAGE_KEY); } catch { /* Ignore unavailable storage. */ }
    return json;
  }
}
