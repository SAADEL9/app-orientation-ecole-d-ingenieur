import { Component } from '@angular/core';
import { HeroComponent } from '../hero/hero.component';
import { StepsComponent } from '../steps/steps.component';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [HeroComponent, StepsComponent],
  template: `
    <app-hero />
    <app-steps />
  `,
})
export class HomeComponent {}
