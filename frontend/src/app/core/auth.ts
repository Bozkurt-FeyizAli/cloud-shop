import { HttpClient, HttpInterceptorFn } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { MsalService } from '@azure/msal-angular';
import {
  AccountInfo, BrowserCacheLocation, InteractionRequiredAuthError, IPublicClientApplication, PublicClientApplication,
} from '@azure/msal-browser';
import { Observable, catchError, map, of, shareReplay, switchMap, throwError } from 'rxjs';
import { environment } from '../../environments/environment';
import { Me } from './models';

const scopes = [environment.entra.apiScope];

export function msalInstanceFactory(): IPublicClientApplication {
  return new PublicClientApplication({
    auth: {
      clientId: environment.entra.clientId,
      authority: environment.entra.authority,
      redirectUri: environment.entra.redirectUri,
      postLogoutRedirectUri: environment.entra.redirectUri,
    },
    cache: { cacheLocation: BrowserCacheLocation.LocalStorage },
  });
}

/** Runs before the app starts: finishes a login redirect (if any) and picks the active account. */
export async function initMsal(msal: MsalService): Promise<void> {
  const app = msal.instance;
  await app.initialize();
  try {
    const result = await app.handleRedirectPromise();
    if (result?.account) app.setActiveAccount(result.account);
  } catch (e) {
    console.error('Entra login failed', e);
  }
  if (!app.getActiveAccount() && app.getAllAccounts().length) app.setActiveAccount(app.getAllAccounts()[0]);
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private msal = inject(MsalService);
  private http = inject(HttpClient);
  private me$?: Observable<Me | null>;

  readonly account = signal<AccountInfo | null>(this.msal.instance.getActiveAccount());
  readonly me = signal<Me | null>(null);
  readonly signedIn = computed(() => this.account() !== null);
  readonly isAdmin = computed(() => this.me()?.admin === true);

  /** GET /api/me once per session (also registers the user on the server). */
  loadMe(): Observable<Me | null> {
    if (!this.signedIn()) return of(null);
    this.me$ ??= this.http.get<Me>(`${environment.apiUrl}/me`).pipe(
      map(me => { this.me.set(me); return me; }),
      catchError(() => { this.me$ = undefined; return of(null); }),
      shareReplay(1),
    );
    return this.me$;
  }

  login(returnUrl = '/') {
    this.msal.loginRedirect({ scopes, redirectStartPage: location.origin + returnUrl }).subscribe();
  }

  logout() {
    this.msal.logoutRedirect({ account: this.account() }).subscribe();
  }

  /** Access token for the API, or null when nobody is signed in. */
  token(): Observable<string | null> {
    const account = this.account();
    if (!account) return of(null);
    return this.msal.acquireTokenSilent({ scopes, account }).pipe(
      map(r => r.accessToken),
      catchError(err => {
        if (err instanceof InteractionRequiredAuthError) this.msal.acquireTokenRedirect({ scopes, account }).subscribe();
        return throwError(() => err);
      }),
    );
  }
}

/** Public endpoints (docs/api.md) never get a token, so browsing works even if token renewal fails. */
const isPublic = (method: string, path: string) => method === 'GET' && /^\/(health|categories|products)(\/|$)/.test(path);

/** Adds the bearer token only to non-public calls to our API and only when signed in. */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  if (!req.url.startsWith(environment.apiUrl) || isPublic(req.method, req.url.slice(environment.apiUrl.length))) {
    return next(req);
  }
  return inject(AuthService).token().pipe(
    switchMap(token => next(token ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : req)),
  );
};

export const signedInGuard: CanActivateFn = (_route, state) => {
  const auth = inject(AuthService);
  if (auth.signedIn()) return true;
  auth.login(state.url);
  return false;
};

export const adminGuard: CanActivateFn = (_route, state) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (!auth.signedIn()) {
    auth.login(state.url);
    return false;
  }
  return auth.loadMe().pipe(map(me => (me?.admin ? true : router.parseUrl('/unauthorized'))));
};
