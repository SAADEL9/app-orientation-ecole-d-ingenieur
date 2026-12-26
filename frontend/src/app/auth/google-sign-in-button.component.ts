import { AfterViewInit, Component, ElementRef, NgZone, ViewChild, inject } from '@angular/core';
import { Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { AuthService } from './auth.service';

interface GoogleCredentialResponse {
  credential: string;
}

interface GoogleIdentityServices {
  accounts: {
    id: {
      initialize(options: {
        client_id: string;
        callback: (response: GoogleCredentialResponse) => void;
      }): void;
      renderButton(element: HTMLElement, options: Record<string, string | number>): void;
    };
  };
}

declare global {
  interface Window {
    google?: GoogleIdentityServices;
  }
}

@Component({
  selector: 'app-google-sign-in-button',
  standalone: true,
  template: `
    <div #buttonHost class="google-button" [hidden]="!enabled"></div>
    @if (configLoaded && !enabled) {
      <button class="google-placeholder" type="button" disabled>Continuer avec Google</button>
      <p class="hint">Configurez GOOGLE_CLIENT_ID côté auth-service pour activer Google.</p>
    } @else if (!configLoaded) {
      <p class="hint">Chargement de la connexion Google…</p>
    }
    @if (error) {
      <p class="error" role="alert">{{ error }}</p>
    }
  `,
  styles: [`
    :host { display: block; text-align: center; }
    .google-button { display: flex; justify-content: center; min-height: 40px; }
    .google-placeholder { width: 100%; padding: 10px; border: 1px solid #dadce0; border-radius: 6px; background: #f8f9fa; color: #5f6368; font: 500 14px Arial, sans-serif; }
    .hint { margin: 8px 0 0; color: var(--muted); font-size: 12px; }
    .error { margin: 8px 0 0; color: #b00020; font-size: 13px; }
  `],
})
export class GoogleSignInButtonComponent implements AfterViewInit {
  @ViewChild('buttonHost') private buttonHost?: ElementRef<HTMLElement>;

  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly zone = inject(NgZone);

  enabled = false;
  configLoaded = false;
  error = '';

  ngAfterViewInit() {
    this.auth.googleConfig().subscribe({
      next: (config) => {
        this.configLoaded = true;
        if (!config.enabled || !config.clientId) return;
        this.loadGoogleScript()
          .then(() => this.renderButton(config.clientId))
          .catch(() => {
            this.error = 'Le service Google est inaccessible. Vérifiez votre connexion internet.';
          });
      },
      error: () => {
        this.configLoaded = true;
        this.error = 'Connexion Google indisponible. Vérifiez que les services backend sont démarrés.';
      },
    });
  }

  private loadGoogleScript(): Promise<void> {
    if (window.google?.accounts.id) return Promise.resolve();

    return new Promise((resolve, reject) => {
      let script = document.getElementById('google-identity-services') as HTMLScriptElement | null;
      if (!script) {
        script = document.createElement('script');
        script.id = 'google-identity-services';
        script.src = 'https://accounts.google.com/gsi/client';
        script.async = true;
        script.defer = true;
        document.head.appendChild(script);
      }
      script.addEventListener('load', () => resolve(), { once: true });
      script.addEventListener('error', () => reject(new Error('Google script failed')), { once: true });
      if (window.google?.accounts.id) resolve();
    });
  }

  private renderButton(clientId: string) {
    const host = this.buttonHost?.nativeElement;
    if (!host || !window.google) return;

    window.google.accounts.id.initialize({
      client_id: clientId,
      callback: (response) => {
        this.zone.run(async () => {
          this.error = '';
          try {
            await firstValueFrom(this.auth.googleSignIn(response.credential));
            await this.router.navigateByUrl(this.auth.homeUrl);
          } catch {
            this.error = 'La connexion Google a échoué. Réessayez.';
          }
        });
      },
    });
    window.google.accounts.id.renderButton(host, {
      theme: 'outline',
      size: 'large',
      text: 'continue_with',
      shape: 'rectangular',
      width: 352,
    });
    this.enabled = true;
  }
}
