import { Component } from '@angular/core';
import { HeroComponent } from '../hero/hero.component';
import { StepsComponent } from '../steps/steps.component';
import { SchoolsPreviewComponent } from '../schools-preview/schools-preview.component';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [HeroComponent, StepsComponent, SchoolsPreviewComponent],
  template: `
    <app-hero />
    <app-steps />
    <app-schools-preview />
  `,
})
export class HomeComponent {}
