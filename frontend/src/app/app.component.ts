import { Component, inject } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { AnalyticsService } from './core/analytics.service';
import { FooterComponent } from './shared/footer.component';
import { HeaderComponent } from './shared/header.component';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, HeaderComponent, FooterComponent],
  template: `
    <app-header />
    <main class="container"><router-outlet /></main>
    <app-footer />
  `,
})
export class AppComponent {
  constructor() {
    inject(AnalyticsService); // loads gtag.js once, if configured
  }
}
