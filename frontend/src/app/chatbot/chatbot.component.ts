import { Component, DestroyRef, ElementRef, effect, inject, signal, viewChild } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../auth/auth.service';
import { CoachAnswerPipe } from './coach-format';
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
  imports: [RouterLink, CoachAnswerPipe],
  template: `
    <section class="coach-page">
      <header class="topbar">
        <div class="topbar-inner">
          <span class="assistant-avatar" aria-hidden="true">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round">
              <path d="M12 3v2.5"/>
              <rect x="5" y="6" width="14" height="14" rx="4"/>
              <path d="M8 11h.01M16 11h.01M9 15h6M2.5 11v4M21.5 11v4"/>
            </svg>
          </span>
          <div class="topbar-title">
            <h1>Coach IA</h1>
            <span class="panel-sub"><span class="status" aria-hidden="true"></span>Réponses issues de la base documentaire Masari</span>
          </div>
        </div>
      </header>

      <section class="panel" aria-label="Coach IA">
        @if (!isAuthenticated) {
          <div class="auth-gate">
            <span class="gate-icon" aria-hidden="true">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">
                <rect x="5" y="11" width="14" height="9" rx="2.5"/>
                <path d="M8 11V8a4 4 0 0 1 8 0v3"/>
              </svg>
            </span>
            <h2>Connectez-vous pour discuter avec le coach</h2>
            <p class="notice">Connectez-vous pour interroger le coach IA sur les écoles, les admissions, les frais et les concours.</p>
            <a class="btn primary login-link" routerLink="/login">Se connecter</a>
          </div>
        } @else {
          <div #messagesBox class="messages" aria-live="polite">
            <div class="thread">
              @if (!messages().length) {
                <div class="empty">
                  <span class="assistant-avatar large" aria-hidden="true">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">
                      <path d="M12 3v2.5"/>
                      <rect x="5" y="6" width="14" height="14" rx="4"/>
                      <path d="M8 11h.01M16 11h.01M9 15h6M2.5 11v4M21.5 11v4"/>
                    </svg>
                  </span>
                  <h2>Comment puis-je vous aider ?</h2>
                  <p>Posez une question sur une école, une filière, les frais ou les admissions, ou demandez des recommandations personnalisées.</p>
                  <div class="suggestions">
                    @for (suggestion of suggestions; track suggestion) {
                      <button type="button" class="suggestion" (click)="ask(suggestion)">{{ suggestion }}</button>
                    }
                  </div>
                </div>
              }
              @for (message of messages(); track $index) {
                <article class="message" [class.user]="message.role === 'user'" [class.assistant]="message.role === 'assistant'">
                  @if (message.role === 'assistant') {
                    <span class="assistant-avatar small" aria-hidden="true">
                      <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M12 3v2.5"/>
                        <rect x="5" y="6" width="14" height="14" rx="4"/>
                        <path d="M8 11h.01M16 11h.01M9 15h6M2.5 11v4M21.5 11v4"/>
                      </svg>
                    </span>
                    <div class="msg-body">
                      <div class="bubble answer">
                        @if (message.content) {
                          <div [innerHTML]="message.content | coachAnswer"></div>
                        } @else if (streaming() && $last) {
                          <span class="typing" aria-label="Réponse en cours"><i></i><i></i><i></i></span>
                        }
                      </div>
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
                    </div>
                  } @else {
                    <p class="bubble">{{ message.content }}</p>
                  }
                </article>
              }
            </div>
          </div>

          <div class="composer-area">
            <div class="composer-inner">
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
                  @if (streaming()) {
                    <span class="send-dots" aria-hidden="true"><i></i><i></i><i></i></span>
                  } @else {
                    <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M12 19V5m-6 6 6-6 6 6" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"/></svg>
                  }
                </button>
              </form>
              <p class="hint">Réponses indicatives : vérifiez toujours les dates, frais et conditions auprès des établissements.</p>
            </div>
          </div>
        }
      </section>
    </section>
  `,
  styles: [`
    :host { display: block; }
    .coach-page {
      height: calc(100vh - 76px);
      height: calc(100dvh - 76px);
      display: flex;
      flex-direction: column;
      overflow: hidden;
      background: #fff;
    }
    .topbar {
      flex: 0 0 auto;
      border-bottom: 1px solid var(--line);
      background: rgba(255,255,255,.9);
      backdrop-filter: saturate(150%) blur(10px);
    }
    .topbar-inner {
      max-width: 800px; height: 58px; margin: 0 auto; padding: 0 20px;
      display: flex; align-items: center; gap: 11px;
    }
    .topbar-title { display: flex; flex-direction: column; gap: 2px; min-width: 0; }
    .topbar-title h1 { margin: 0; font-size: 15.5px; letter-spacing: -.01em; color: var(--navy); }
    .panel-sub { display: inline-flex; align-items: center; gap: 6px; color: var(--muted); font-size: 11.5px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
    .status { width: 7px; height: 7px; border-radius: 50%; background: #22a06b; box-shadow: 0 0 0 3px rgba(34,160,107,.15); flex: 0 0 auto; }
    .assistant-avatar {
      width: 34px; height: 34px; border-radius: 50%; flex: 0 0 auto;
      display: grid; place-items: center; color: #fff;
      background: linear-gradient(135deg, var(--navy), var(--teal-dark));
      box-shadow: 0 8px 18px -12px rgba(14,31,77,.8);
    }
    .assistant-avatar svg { width: 18px; height: 18px; }
    .assistant-avatar.small { width: 28px; height: 28px; box-shadow: none; }
    .assistant-avatar.small svg { width: 15px; height: 15px; }
    .assistant-avatar.large { width: 54px; height: 54px; margin: 0 auto 18px; }
    .assistant-avatar.large svg { width: 27px; height: 27px; }

    .panel { flex: 1; min-height: 0; display: flex; flex-direction: column; }

    .messages { flex: 1; min-height: 0; overflow-y: auto; scroll-behavior: smooth; }
    .thread {
      max-width: 800px; min-height: 100%; margin: 0 auto; padding: 28px 20px 16px;
      display: flex; flex-direction: column; gap: 26px;
    }
    .empty { margin: auto; max-width: 580px; text-align: center; padding: 24px 0; }
    .empty h2 { margin: 0 0 8px; font-size: clamp(24px, 3vw, 30px); letter-spacing: -.03em; color: var(--navy); }
    .empty p { margin: 0 auto; max-width: 480px; color: var(--muted); font-size: 14.5px; line-height: 1.6; }
    .suggestions { display: flex; flex-wrap: wrap; justify-content: center; gap: 8px; margin-top: 24px; }
    .suggestion {
      padding: 10px 14px; border: 1px solid var(--line); border-radius: 14px;
      background: #fff; color: var(--navy); font-size: 13px; font-weight: 600; line-height: 1.35;
      transition: border-color .2s, background .2s, box-shadow .2s;
    }
    .suggestion:hover { border-color: rgba(27,127,158,.45); background: #f8fbfe; box-shadow: 0 10px 20px -16px rgba(14,31,77,.4); }

    .message { display: flex; }
    .message.user { justify-content: flex-end; }
    .message.assistant { display: grid; grid-template-columns: 28px minmax(0, 1fr); gap: 14px; align-items: start; }
    .msg-body { min-width: 0; display: flex; flex-direction: column; gap: 10px; }
    .bubble { margin: 0; overflow-wrap: anywhere; }
    .message.user .bubble {
      max-width: 78%; padding: 11px 16px; border-radius: 20px; border-bottom-right-radius: 6px;
      background: #eef2f9; color: var(--navy); font-size: 15px; line-height: 1.55; white-space: pre-wrap;
    }
    .message.assistant .bubble {
      max-width: 100%; padding: 2px 0 0;
      background: transparent; color: var(--text); font-size: 15px; line-height: 1.65;
      white-space: normal;
    }
    .answer { overflow-wrap: anywhere; }
    .answer :where(p) { margin: 0 0 .75em; }
    .answer :where(p:last-child, ul:last-child, ol:last-child, h3:last-child, h4:last-child) { margin-bottom: 0; }
    .answer :where(h3, h4) { margin: .95em 0 .45em; font-size: 16px; font-weight: 800; color: var(--navy); }
    .answer :where(h4) { font-size: 15px; }
    .answer :where(ul, ol) { margin: .4em 0 .8em; padding-left: 1.3em; display: flex; flex-direction: column; gap: 6px; }
    .answer li { line-height: 1.6; padding-left: 2px; }
    .answer li::marker { color: var(--teal-dark); font-weight: 700; }
    .answer :where(strong) { color: var(--navy); font-weight: 700; }
    .answer a { color: var(--teal-dark); text-decoration: underline; }
    .answer code { padding: 1px 5px; border-radius: 6px; background: rgba(14,31,77,.07); font-size: .92em; }
    .answer hr { border: 0; border-top: 1px solid var(--line); margin: .9em 0; }
    .answer .detail {
      display: flex; flex-wrap: wrap; gap: 4px 8px;
      margin: 6px 0 0; padding: 7px 10px;
      border-left: 2px solid rgba(27,127,158,.45);
      background: #f7faff; border-radius: 0 9px 9px 0;
      font-size: 13px; line-height: 1.45; color: var(--muted);
    }
    .answer .detail-label { flex: 0 0 auto; font-weight: 700; color: var(--navy); }
    .typing { display: inline-flex; gap: 4px; align-items: center; padding: 4px 0; }
    .typing i, .send-dots i { width: 6px; height: 6px; border-radius: 50%; background: var(--teal); animation: pulse 1.1s infinite ease-in-out; }
    .typing i:nth-child(2), .send-dots i:nth-child(2) { animation-delay: .15s; }
    .typing i:nth-child(3), .send-dots i:nth-child(3) { animation-delay: .3s; }
    @keyframes pulse { 0%, 80%, 100% { opacity: .25; transform: scale(.85); } 40% { opacity: 1; transform: scale(1); } }

    .sources { margin: 0; padding: 0; list-style: none; display: flex; flex-wrap: wrap; gap: 6px; }
    .sources li { display: inline-flex; align-items: center; gap: 5px; padding: 4px 9px; border: 1px solid var(--line); border-radius: 999px; background: #fff; font-size: 11.5px; color: var(--muted); }
    .sources a { color: var(--teal-dark); font-weight: 600; text-decoration: none; &:hover { text-decoration: underline; } }
    .sources span { white-space: nowrap; }

    .composer-area { flex: 0 0 auto; padding: 8px 20px 12px; background: #fff; }
    .composer-inner { max-width: 760px; margin: 0 auto; display: flex; flex-direction: column; gap: 8px; }
    .error { margin: 0; padding: 8px 12px; border-radius: 10px; background: #fff1f1; color: #9b1c1c; font-size: 12.5px; line-height: 1.45; }
    .disclaimer { margin: 0; padding: 7px 12px; border-radius: 10px; background: #f7faff; color: var(--muted); font-size: 11.5px; line-height: 1.45; }
    .composer {
      display: flex; align-items: center; gap: 8px;
      padding: 6px 6px 6px 18px;
      border: 1px solid #d7e0f0; border-radius: 26px;
      background: #fff; box-shadow: 0 14px 34px -24px rgba(14,31,77,.55);
      transition: border-color .2s, box-shadow .2s;
    }
    .composer:focus-within { border-color: var(--teal); box-shadow: 0 0 0 3px rgba(27,127,158,.14), 0 14px 34px -24px rgba(14,31,77,.55); }
    .composer input {
      flex: 1; min-width: 0; padding: 9px 0;
      border: 0; background: transparent; color: var(--text); font: inherit; font-size: 15px;
      outline: none;
    }
    .composer input:disabled { opacity: .6; }
    .send {
      width: 38px; height: 38px; flex: 0 0 auto; padding: 0; border: 0; border-radius: 50%;
      display: grid; place-items: center;
      background: linear-gradient(135deg, var(--navy), var(--teal-dark)); color: #fff;
      box-shadow: 0 10px 20px -12px rgba(14,31,77,.8);
      transition: transform .15s, opacity .2s;
    }
    .send svg { width: 18px; height: 18px; }
    .send:not(:disabled):hover { transform: translateY(-1px); }
    .send:disabled { opacity: .45; cursor: default; }
    .send-dots { display: inline-flex; gap: 3px; }
    .send-dots i { width: 4px; height: 4px; background: #fff; }
    .hint { margin: 0; color: var(--muted); font-size: 11px; line-height: 1.4; text-align: center; }

    .auth-gate { flex: 1; display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 10px; padding: 32px 24px; text-align: center; }
    .gate-icon { width: 54px; height: 54px; margin-bottom: 4px; border-radius: 17px; display: grid; place-items: center; background: var(--mint); color: var(--teal-dark); }
    .gate-icon svg { width: 26px; height: 26px; }
    .auth-gate h2 { margin: 0; font-size: 22px; letter-spacing: -.02em; }
    .notice { margin: 0 0 6px; max-width: 420px; color: var(--muted); font-size: 14px; line-height: 1.6; }
    .login-link { padding: 11px 22px; font-size: 14px; box-shadow: 0 16px 30px -18px rgba(14,31,77,.7); }

    @media (max-width: 560px) {
      .topbar-inner { padding: 0 14px; }
      .thread { padding: 20px 14px 12px; gap: 22px; }
      .message.assistant { grid-template-columns: 24px minmax(0, 1fr); gap: 10px; }
      .assistant-avatar.small { width: 24px; height: 24px; }
      .message.user .bubble { max-width: 88%; font-size: 14.5px; }
      .message.assistant .bubble { padding-top: 0; font-size: 14.5px; }
      .composer-area { padding: 6px 12px 10px; }
      .composer { padding-left: 15px; }
      .composer input { font-size: 16px; }
      .suggestions { flex-direction: column; }
      .suggestion { text-align: left; }
    }
  `],
})
export class ChatbotComponent {
  readonly question = signal('');
  readonly messages = signal<ChatMessage[]>([]);
  readonly streaming = signal(false);
  readonly error = signal<string | null>(null);
  readonly disclaimer = signal('');

  readonly suggestions = [
    'Quelles écoles proposent une filière en informatique ?',
    'Quels sont les frais et conditions d’admission de l’EMI ?',
    'Comment se déroulent les concours d’entrée ?',
  ];

  private readonly auth = inject(AuthService);
  private readonly coach = inject(CoachService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly messagesBox = viewChild<ElementRef<HTMLElement>>('messagesBox');
  private controller: AbortController | null = null;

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

  ask(question: string) {
    this.question.set(question);
    void this.send();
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
