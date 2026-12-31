import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { NavigationEnd, Router, RouterOutlet } from '@angular/router';
import { filter, map } from 'rxjs';
import { NavbarComponent } from './navbar/navbar.component';
import { FooterComponent } from './footer/footer.component';
import { ChatbotComponent } from './chatbot/chatbot.component';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [NavbarComponent, RouterOutlet, FooterComponent, ChatbotComponent],
  template: `
    @if (!estAdmin()) {
      <app-navbar />
    }
    <main [class.admin-main]="estAdmin()">
      <router-outlet />
    </main>
    @if (!estAdmin()) {
      <app-footer />
      <app-chatbot />
    }
  `,
  styles: [`
    :host { min-height: 100vh; display: flex; flex-direction: column; }
    main { flex: 1; }
  `],
})
export class AppComponent {
  private readonly router = inject(Router);

  /** The admin workspace is a standalone dashboard without public navbar, footer or chat widget. */
  readonly estAdmin = toSignal(
    this.router.events.pipe(
      filter((evenement): evenement is NavigationEnd => evenement instanceof NavigationEnd),
      map((evenement) => evenement.urlAfterRedirects.startsWith('/admin')),
    ),
    { initialValue: this.router.url.startsWith('/admin') },
  );
}
