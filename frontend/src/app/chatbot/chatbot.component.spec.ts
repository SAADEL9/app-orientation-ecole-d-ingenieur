import { provideHttpClient } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { AuthService } from '../auth/auth.service';
import { ChatbotComponent } from './chatbot.component';
import { CoachService, CoachStreamHandlers } from './coach.service';

describe('ChatbotComponent', () => {
  function creer(providers: any[] = [provideHttpClient(), provideRouter([])]) {
    TestBed.configureTestingModule({ providers });
    const fixture = TestBed.createComponent(ChatbotComponent);
    fixture.detectChanges();
    return fixture;
  }

  it('ouvre et ferme le panneau du coach', () => {
    const fixture = creer();
    const el: HTMLElement = fixture.nativeElement;
    expect(el.querySelector('.panel')).toBeNull();

    (el.querySelector('.fab') as HTMLButtonElement).click();
    fixture.detectChanges();
    expect(el.querySelector('.panel')).not.toBeNull();

    (el.querySelector('.panel .close') as HTMLButtonElement).click();
    fixture.detectChanges();
    expect(el.querySelector('.panel')).toBeNull();
  });

  it('invite à se connecter quand l’utilisateur n’est pas authentifié', () => {
    const fixture = creer();
    const el: HTMLElement = fixture.nativeElement;

    (el.querySelector('.fab') as HTMLButtonElement).click();
    fixture.detectChanges();

    expect(el.querySelector('.login-link')?.textContent).toContain('Se connecter');
    expect(el.querySelector('.composer')).toBeNull();
  });

  it('envoie une question et affiche la réponse, les sources et l’avertissement', async () => {
    const auth = { isAuthenticated: true, getToken: () => 'jeton' };
    const coach = {
      ask: jasmine.createSpy('ask').and.callFake(
        async (_question: string, _history: unknown, handlers: CoachStreamHandlers) => {
          handlers.onMeta?.('Avertissement officiel');
          handlers.onToken?.('Réponse ');
          handlers.onToken?.('du coach');
          handlers.onSources?.([
            { doc_id: 'd1', title: 'Guide EFIT', source: 'https://efit.example.invalid', version: '2026.1' },
          ]);
        }
      ),
    };
    const fixture = creer([
      provideRouter([]),
      { provide: AuthService, useValue: auth },
      { provide: CoachService, useValue: coach },
    ]);
    const el: HTMLElement = fixture.nativeElement;

    (el.querySelector('.fab') as HTMLButtonElement).click();
    fixture.detectChanges();
    const input = el.querySelector('.composer input') as HTMLInputElement;
    input.value = 'Quels sont les frais ?';
    input.dispatchEvent(new Event('input'));
    fixture.detectChanges();
    (el.querySelector('.composer') as HTMLFormElement).dispatchEvent(new Event('submit'));
    await fixture.whenStable();
    fixture.detectChanges();

    expect(coach.ask).toHaveBeenCalledWith(
      'Quels sont les frais ?',
      [],
      jasmine.any(Object),
      jasmine.any(AbortSignal)
    );
    expect(el.querySelector('.message.user .bubble')?.textContent).toContain('Quels sont les frais ?');
    expect(el.querySelector('.message.assistant .bubble')?.textContent).toContain('Réponse du coach');
    expect(el.querySelector('.sources a')?.textContent).toContain('Guide EFIT');
    expect(el.querySelector('.disclaimer')?.textContent).toContain('Avertissement officiel');
    expect(input.value).toBe('');
  });
});
