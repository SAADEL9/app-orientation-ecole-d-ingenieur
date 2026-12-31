import { provideHttpClient } from '@angular/common/http';
import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { AppComponent } from './app.component';

@Component({
  standalone: true,
  template: '<p class="dashboard">Tableau de bord</p>',
})
class DashboardTestComponent {}

describe('AppComponent', () => {
  it("masque navbar, footer et chatbot dans l'espace admin", async () => {
    TestBed.configureTestingModule({
      imports: [AppComponent],
      providers: [
        provideHttpClient(),
        provideRouter([{ path: 'admin', component: DashboardTestComponent }]),
      ],
    });
    const router = TestBed.inject(Router);
    await router.navigateByUrl('/admin');
    const fixture = TestBed.createComponent(AppComponent);
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();

    const el = fixture.nativeElement as HTMLElement;
    expect(el.querySelector('app-navbar')).toBeNull();
    expect(el.querySelector('app-footer')).toBeNull();
    expect(el.querySelector('app-chatbot')).toBeNull();
    expect(el.querySelector('.dashboard')?.textContent).toContain('Tableau de bord');
  });
});
