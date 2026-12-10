import { registerLocaleData } from '@angular/common';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import localeTr from '@angular/common/locales/tr';
import { LOCALE_ID, inject, provideAppInitializer, provideZoneChangeDetection } from '@angular/core';
import { bootstrapApplication } from '@angular/platform-browser';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { MSAL_INSTANCE, MsalService } from '@azure/msal-angular';
import { AppComponent } from './app/app.component';
import { routes } from './app/app.routes';
import { authInterceptor, initMsal, msalInstanceFactory } from './app/core/auth';

registerLocaleData(localeTr);

bootstrapApplication(AppComponent, {
  providers: [
    provideZoneChangeDetection({ eventCoalescing: true }),
    provideRouter(routes, withComponentInputBinding()),
    provideHttpClient(withInterceptors([authInterceptor])),
    { provide: LOCALE_ID, useValue: 'tr' },
    { provide: MSAL_INSTANCE, useFactory: msalInstanceFactory },
    MsalService,
    provideAppInitializer(() => initMsal(inject(MsalService))),
  ],
}).catch(err => console.error(err));
