import { inject, Injectable } from '@angular/core';
import { AuthService } from '../auth/auth.service';

export interface CoachSource {
  doc_id: string;
  title: string;
  source: string;
  version: string;
  indexed_at?: string;
  school?: string | null;
  program?: string | null;
  level?: string | null;
  score?: number;
}

export interface ChatHistoryMessage {
  role: 'user' | 'assistant';
  content: string;
}

export interface CoachStreamHandlers {
  onMeta?(disclaimer: string): void;
  onToken?(text: string): void;
  onSources?(sources: CoachSource[]): void;
  onError?(message: string): void;
}

export const MAX_HISTORY_MESSAGES = 6;
export const MAX_HISTORY_CHARS = 4000;

/** Conserve les messages les plus récents dans les limites acceptées par le backend. */
export function buildHistory(messages: readonly ChatHistoryMessage[]): ChatHistoryMessage[] {
  const history: ChatHistoryMessage[] = [];
  let chars = 0;
  for (let index = messages.length - 1; index >= 0 && history.length < MAX_HISTORY_MESSAGES; index--) {
    const content = messages[index].content.trim();
    if (!content) continue;
    if (chars + content.length > MAX_HISTORY_CHARS) break;
    history.unshift({ role: messages[index].role, content });
    chars += content.length;
  }
  return history;
}

@Injectable({ providedIn: 'root' })
export class CoachService {
  private readonly auth = inject(AuthService);

  async ask(
    question: string,
    history: ChatHistoryMessage[],
    handlers: CoachStreamHandlers,
    signal?: AbortSignal
  ): Promise<void> {
    const headers: Record<string, string> = {
      'Content-Type': 'application/json',
      Accept: 'text/event-stream',
    };
    const token = this.auth.getToken();
    if (token) headers['Authorization'] = `Bearer ${token}`;

    const response = await fetch('/api/coach/chat', {
      method: 'POST',
      headers,
      body: JSON.stringify({ question, history }),
      credentials: 'same-origin',
      signal,
    });
    if (!response.ok) {
      throw new Error(await errorMessage(response));
    }
    if (!response.body) {
      throw new Error('Le coach est temporairement indisponible. Réessayez.');
    }

    const reader = response.body.getReader();
    const decoder = new TextDecoder();
    let buffer = '';
    const dispatch = (block: string) => {
      let event = 'message';
      const data: string[] = [];
      for (const line of block.split(/\r?\n/)) {
        if (line.startsWith('event:')) event = line.slice(6).trim();
        else if (line.startsWith('data:')) data.push(line.slice(5).trimStart());
      }
      if (!data.length) return;
      let payload: Record<string, unknown>;
      try {
        payload = JSON.parse(data.join('\n')) as Record<string, unknown>;
      } catch {
        return;
      }
      if (event === 'meta') handlers.onMeta?.(String(payload['disclaimer'] ?? ''));
      else if (event === 'token') handlers.onToken?.(String(payload['text'] ?? ''));
      else if (event === 'sources') handlers.onSources?.((payload['sources'] as CoachSource[]) ?? []);
      else if (event === 'error') {
        handlers.onError?.(String(payload['message'] ?? 'Le coach est temporairement indisponible. Réessayez.'));
      }
    };

    while (true) {
      const { value, done } = await reader.read();
      if (done) break;
      buffer += decoder.decode(value, { stream: true });
      let match: RegExpExecArray | null;
      while ((match = /\r?\n\r?\n/.exec(buffer)) !== null) {
        const block = buffer.slice(0, match.index);
        buffer = buffer.slice(match.index + match[0].length);
        dispatch(block);
      }
    }
    buffer += decoder.decode();
    if (buffer.trim()) dispatch(buffer);
  }
}

async function errorMessage(response: Response): Promise<string> {
  if (response.status === 401) return 'Votre session a expiré. Reconnectez-vous.';
  if (response.status === 403) return "Vous n'avez pas accès à cette fonctionnalité.";
  let detail = '';
  try {
    const body = (await response.json()) as { detail?: unknown };
    if (typeof body.detail === 'string') detail = body.detail;
  } catch {
    // Réponse d'erreur non JSON.
  }
  return detail || 'Le coach est temporairement indisponible. Réessayez.';
}
