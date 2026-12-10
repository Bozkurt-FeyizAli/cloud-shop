import { Injectable } from '@angular/core';
import { environment } from '../../environments/environment';

declare global {
  interface Window { dataLayer: unknown[]; gtag?: (...args: unknown[]) => void; }
}

/** Google Analytics 4. Does nothing when environment.ga4MeasurementId is empty. */
@Injectable({ providedIn: 'root' })
export class AnalyticsService {
  private readonly id = environment.ga4MeasurementId;

  constructor() {
    if (!this.id) return;
    const script = document.createElement('script');
    script.async = true;
    script.src = `https://www.googletagmanager.com/gtag/js?id=${encodeURIComponent(this.id)}`;
    document.head.appendChild(script);
    window.dataLayer = window.dataLayer || [];
    // gtag.js expects the `arguments` object, not an array.
    window.gtag = function () { window.dataLayer.push(arguments); };
    window.gtag('js', new Date());
    window.gtag('config', this.id); // default page_view; SPA route changes via GA4 enhanced measurement
  }

  track(event: string, params: Record<string, unknown> = {}) {
    if (this.id && window.gtag) window.gtag('event', event, params);
  }
}
