import { TestBed } from '@angular/core/testing';
import { AuthService } from '../auth/auth.service';
import {
  buildHistory,
  CoachService,
  CoachSource,
} from './coach.service';

describe('CoachService', () => {
  let service: CoachService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        CoachService,
        { provide: AuthService, useValue: { getToken: () => 'jeton-test' } },
      ],
    });
    service = TestBed.inject(CoachService);
  });

  it('streame les événements SSE et envoie le jeton', async () => {
    const sse =
      'event: meta\ndata: {"disclaimer":"À vérifier"}\n\n' +
      'event: token\ndata: {"text":"Bonjour "}\n\n' +
      'event: token\ndata: {"text":"!"}\n\n' +
      'event: sources\ndata: {"sources":[{"doc_id":"d1","title":"Guide EFIT","source":"https://efit.example.invalid","version":"2026.1"}]}\n\n' +
      'event: done\ndata: {}\n\n';
    const encoder = new TextEncoder();
    const body = new ReadableStream<Uint8Array>({
      start(controller) {
        for (let index = 0; index < sse.length; index += 17) {
          controller.enqueue(encoder.encode(sse.slice(index, index + 17)));
        }
        controller.close();
      },
    });
    const fetchSpy = spyOn(window, 'fetch').and.resolveTo(
      new Response(body, { status: 200, headers: { 'Content-Type': 'text/event-stream' } })
    );
    const result = {
      disclaimer: '',
      tokens: [] as string[],
      sources: [] as CoachSource[],
      errors: [] as string[],
    };

    await service.ask('Quels sont les frais ?', [{ role: 'user', content: 'EFIT' }], {
      onMeta: (disclaimer) => (result.disclaimer = disclaimer),
      onToken: (text) => result.tokens.push(text),
      onSources: (sources) => (result.sources = sources),
      onError: (message) => result.errors.push(message),
    });

    expect(result.disclaimer).toBe('À vérifier');
    expect(result.tokens.join('')).toBe('Bonjour !');
    expect(result.sources.length).toBe(1);
    expect(result.sources[0].title).toBe('Guide EFIT');
    expect(result.errors).toEqual([]);

    const [url, init] = fetchSpy.calls.mostRecent().args;
    expect(url).toBe('/api/coach/chat');
    expect((init?.headers as Record<string, string>)['Authorization']).toBe('Bearer jeton-test');
    expect(JSON.parse(String(init?.body)).history).toEqual([{ role: 'user', content: 'EFIT' }]);
  });

  it('remonte le message d’erreur HTTP', async () => {
    spyOn(window, 'fetch').and.resolveTo(
      new Response(JSON.stringify({ detail: 'Question trop longue.' }), {
        status: 422,
        headers: { 'Content-Type': 'application/json' },
      })
    );

    await expectAsync(
      service.ask('Question', [], {})
    ).toBeRejectedWithError('Question trop longue.');
  });

  it('limite l’historique envoyé au backend', () => {
    const seven = Array.from({ length: 7 }, (_, index) => ({
      role: 'user' as const,
      content: `message ${index}`,
    }));
    expect(buildHistory(seven).map((message) => message.content)).toEqual([
      'message 1',
      'message 2',
      'message 3',
      'message 4',
      'message 5',
      'message 6',
    ]);

    const long = Array.from({ length: 6 }, () => ({
      role: 'assistant' as const,
      content: 'x'.repeat(700),
    }));
    expect(buildHistory(long).length).toBe(5);
    expect(buildHistory([{ role: 'user', content: '   ' }])).toEqual([]);
  });
});
