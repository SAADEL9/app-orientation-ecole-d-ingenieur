import { Component, DestroyRef, ElementRef, effect, inject, signal, viewChild } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../auth/auth.service';
import {
  buildHistory,
  CoachService,
  CoachSource,
  ChatHistoryMessage,
} from './coach.service';

interface ChatMessage extends ChatHistoryMessage {
  sources?: CoachSource[];
}

@Component({
  selector: 'app-chatbot',
  standalone: true,
  imports: [RouterLink],
  template: `
    <div class="chatbot">
      @if (open()) {
        <section class="panel" aria-label="Coach IA">
          <header>
            <span class="status" aria-hidden="true"></span>
            <strong>Coach IA</strong>
            <button class="close" type="button" (click)="open.set(false)" aria-label="Fermer le coach IA">×</button>
          </header>

          @if (!isAuthenticated) {
            <p class="notice">Connectez-vous pour interroger le coach IA sur les écoles, les admissions, les frais et les concours.</p>
            <a class="login-link" routerLink="/login" (click)="open.set(false)">Se connecter</a>
          } @else {
            <div #messagesBox class="messages" aria-live="polite">
              @if (!messages().length) {
                <p class="empty">Posez une question sur une école, une filière, les frais ou les admissions, ou demandez des recommandations personnalisées.</p>
              }
              @for (message of messages(); track $index) {
                <article class="message" [class.user]="message.role === 'user'" [class.assistant]="message.role === 'assistant'">
                  <p class="bubble">
                    @if (message.content) {
                      {{ message.content }}
                    } @else if (streaming() && $last) {
                      <span class="typing">…</span>
                    }
                  </p>
                  @if (message.sources?.length) {
                    <ul class="sources" aria-label="Sources">
                      @for (source of message.sources; track $index) {
                        <li>
                          <a [href]="source.source" target="_blank" rel="noopener noreferrer">{{ source.title }}</a>
                          <span>({{ source.version }})</span>
                        </li>
                      }
                    </ul>
                  }
                </article>
              }
            </div>

            @if (error()) {
              <p class="error" role="alert">{{ error() }}</p>
            }
            @if (disclaimer()) {
              <p class="disclaimer">{{ disclaimer() }}</p>
            }

            <form class="composer" (submit)="send($event)">
              <input #questionInput type="text" name="question" [value]="question()"
                     (input)="onInput($event)" maxlength="2000"
                     placeholder="Posez une question ou demandez des recommandations…" aria-label="Votre question au coach IA"
                     [disabled]="streaming()" autocomplete="off" />
              <button class="send" type="submit" [disabled]="streaming() || !question().trim()" aria-label="Envoyer la question">
                {{ streaming() ? '…' : 'Envoyer' }}
              </button>
            </form>
            <p class="hint">Réponses indicatives : vérifiez toujours les dates, frais et conditions auprès des établissements.</p>
          }
        </section>
      }
      <button class="fab" type="button" (click)="toggle()"
              [attr.aria-expanded]="open()"
              [attr.aria-label]="open() ? 'Fermer le coach IA' : 'Ouvrir le coach IA'">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
          <path d="M21 11.5a8.4 8.4 0 0 1-9 8.4 9.7 9.7 0 0 1-3.1-.5L4 21l1.6-4.1A8.4 8.4 0 0 1 12 3.1a8.4 8.4 0 0 1 9 8.4Z"/>
          <path d="M8.5 11.5h.01M12 11.5h.01M15.5 11.5h.01"/>
        </svg>
      </button>
    </div>
  `,
  styles: [`
    .chatbot { position: fixed; right: 24px; bottom: 24px; z-index: 40; display: flex; flex-direction: column; align-items: flex-end; gap: 12px; }
    .panel { width: min(370px, calc(100vw - 32px)); padding: 16px 18px; background: #fff; border: 1px solid var(--line); border-radius: 18px; box-shadow: 0 26px 60px -30px rgba(14,31,77,.55); display: flex; flex-direction: column; gap: 10px; }
    header { display: flex; align-items: center; gap: 8px; }
    header strong { font-size: 15px; }
    .status { width: 8px; height: 8px; border-radius: 50%; background: var(--teal); box-shadow: 0 0 0 4px rgba(27,127,158,.14); }
    .close { margin-left: auto; width: 28px; height: 28px; border: 0; border-radius: 8px; background: transparent; color: var(--muted); font-size: 20px; line-height: 1; }
    .close:hover { background: rgba(14,31,77,.06); color: var(--navy); }
    .notice, .empty, .hint { margin: 0; color: var(--muted); font-size: 13px; line-height: 1.5; }
    .hint { font-size: 11.5px; }
    .login-link { align-self: flex-start; color: var(--teal-dark); font-size: 13.5px; font-weight: 700; &:hover { text-decoration: underline; } }
    .messages { display: flex; flex-direction: column; gap: 8px; max-height: 320px; overflow-y: auto; padding-right: 2px; }
    .message { display: flex; flex-direction: column; gap: 4px; align-items: flex-start; }
    .message.user { align-items: flex-end; }
    .bubble { margin: 0; max-width: 92%; padding: 9px 11px; border-radius: 12px; background: var(--bg); color: var(--text); font-size: 13px; line-height: 1.5; white-space: pre-wrap; overflow-wrap: anywhere; }
    .message.user .bubble { background: var(--navy); color: #fff; }
    .typing { letter-spacing: 2px; }
    .sources { margin: 0; padding-left: 16px; color: var(--muted); font-size: 11.5px; line-height: 1.45; }
    .sources li { margin: 2px 0; }
    .sources a { color: var(--teal-dark); text-decoration: underline; }
    .sources span { white-space: nowrap; }
    .error { margin: 0; padding: 8px 10px; border-radius: 10px; background: #fff1f1; color: #9b1c1c; font-size: 12.5px; line-height: 1.45; }
    .disclaimer { margin: 0; color: var(--muted); font-size: 11px; line-height: 1.45; }
    .composer { display: flex; gap: 8px; }
    .composer input { flex: 1; min-width: 0; padding: 9px 10px; border: 1px solid var(--line); border-radius: 10px; font: inherit; font-size: 13px; color: var(--text); background: #fff; }
    .composer input:focus { outline: 2px solid rgba(27,127,158,.35); border-color: var(--teal); }
    .send { padding: 9px 12px; border: 0; border-radius: 10px; background: var(--teal-dark); color: #fff; font-size: 12.5px; font-weight: 700; }
    .send:disabled, .composer input:disabled { opacity: .55; cursor: default; }
    .fab { width: 56px; height: 56px; border: 0; border-radius: 50%; background: linear-gradient(135deg, var(--navy), var(--teal-dark)); color: #fff; display: grid; place-items: center; box-shadow: 0 18px 34px -14px rgba(14,31,77,.6); transition: transform .2s, box-shadow .2s; }
    .fab:hover { transform: translateY(-2px) scale(1.03); box-shadow: 0 22px 40px -14px rgba(14,31,77,.7); }
    .fab svg { width: 26px; height: 26px; }
    @media (max-width: 520px) { .chatbot { right: 16px; bottom: 16px; } .messages { max-height: 45vh; } }
  `],
})
export class ChatbotComponent {
  readonly open = signal(false);
  readonly question = signal('');
  readonly messages = signal<ChatMessage[]>([]);
  readonly streaming = signal(false);
  readonly error = signal<string | null>(null);
  readonly disclaimer = signal('');

  private readonly auth = inject(AuthService);
  private readonly coach = inject(CoachService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly messagesBox = viewChild<ElementRef<HTMLElement>>('messagesBox');
  private controller: AbortController | null = null;
  private sessionToken = '';

  constructor() {
    effect(() => {
      this.messages();
      const box = this.messagesBox()?.nativeElement;
      if (box) queueMicrotask(() => (box.scrollTop = box.scrollHeight));
    });
    this.destroyRef.onDestroy(() => this.controller?.abort());
  }

  get isAuthenticated() {
    return this.auth.isAuthenticated;
  }

  toggle() {
    const token = this.auth.getToken();
    if (!this.open() && token !== this.sessionToken) {
      this.messages.set([]);
      this.disclaimer.set('');
      this.error.set(null);
      this.sessionToken = token;
    }
    this.open.update((value) => !value);
  }

  onInput(event: Event) {
    this.question.set((event.target as HTMLInputElement).value);
  }

  async send(event?: Event) {
    event?.preventDefault();
    const question = this.question().trim();
    if (!question || this.streaming() || !this.auth.isAuthenticated) return;

    const history = buildHistory(this.messages());
    this.question.set('');
    this.error.set(null);
    this.streaming.set(true);
    this.messages.update((list) => [
      ...list,
      { role: 'user', content: question },
      { role: 'assistant', content: '', sources: [] },
    ]);
    this.sessionToken = this.auth.getToken();
    this.controller = new AbortController();

    try {
      await this.coach.ask(
        question,
        history,
        {
          onMeta: (disclaimer) => this.disclaimer.set(disclaimer),
          onToken: (text) => this.appendToken(text),
          onSources: (sources) => this.setSources(sources),
          onError: (message) => this.error.set(message),
        },
        this.controller.signal
      );
    } catch (error) {
      if ((error as DOMException)?.name !== 'AbortError') {
        this.error.set(
          error instanceof Error ? error.message : 'Le coach est temporairement indisponible. Réessayez.'
        );
      }
    } finally {
      let removedTurn = false;
      if (this.error()) {
        this.messages.update((list) => {
          const last = list.at(-1);
          if (last?.role !== 'assistant' || last.content) return list;
          removedTurn = true;
          const withoutAssistant = list.slice(0, -1);
          return withoutAssistant.at(-1)?.role === 'user'
            ? withoutAssistant.slice(0, -1)
            : withoutAssistant;
        });
        if (removedTurn) this.question.set(question);
      }
      this.streaming.set(false);
      this.controller = null;
    }
  }

  private appendToken(text: string) {
    this.messages.update((list) => {
      if (!list.length) return list;
      const updated = [...list];
      const last = updated[updated.length - 1];
      updated[updated.length - 1] = { ...last, content: last.content + text };
      return updated;
    });
  }

  private setSources(sources: CoachSource[]) {
    this.messages.update((list) => {
      if (!list.length) return list;
      const updated = [...list];
      const last = updated[updated.length - 1];
      updated[updated.length - 1] = { ...last, sources };
      return updated;
    });
  }
}
