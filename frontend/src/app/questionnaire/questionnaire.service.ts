import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

export interface QuestionnaireDraft {
  answers: Record<string, unknown>;
  lastStep: number;
}

const STORAGE_KEY = 'masari.questionnaire.draft.v1';
const API = '/api/recommendation/questionnaire';

@Injectable({ providedIn: 'root' })
export class QuestionnaireService {
  private readonly http = inject(HttpClient);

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

  submit(answers: Record<string, unknown>): Observable<void> {
    return this.http.post<void>(API, { answers }).pipe(
      tap(() => { try { localStorage.removeItem(STORAGE_KEY); } catch { /* Ignore unavailable storage. */ } })
    );
  }
}
