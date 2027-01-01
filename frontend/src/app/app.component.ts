import { Component, computed, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { NavigationEnd, Router, RouterOutlet } from '@angular/router';
import { filter, map } from 'rxjs';
import { NavbarComponent } from './navbar/navbar.component';
import { FooterComponent } from './footer/footer.component';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [NavbarComponent, RouterOutlet, FooterComponent],
  template: `
    @if (!estAdmin()) {
      <app-navbar />
    }
    <main [class.admin-main]="estAdmin()">
      <router-outlet />
    </main>
    @if (!estAdmin() && !estCoach()) {
      <app-footer />
    }
  `,
  styles: [`
    :host { min-height: 100vh; display: flex; flex-direction: column; }
    main { flex: 1; }
  `],
})
export class AppComponent {
  private readonly router = inject(Router);

  private readonly url = toSignal(
    this.router.events.pipe(
      filter((evenement): evenement is NavigationEnd => evenement instanceof NavigationEnd),
      map((evenement) => evenement.urlAfterRedirects),
    ),
    { initialValue: this.router.url },
  );

  /** The admin workspace is a standalone dashboard without public navbar or footer. */
  readonly estAdmin = computed(() => this.url().startsWith('/admin'));
  /** The coach page fits the viewport, so it hides the footer to avoid page scrolling. */
  readonly estCoach = computed(() => this.url().startsWith('/coach'));
}
