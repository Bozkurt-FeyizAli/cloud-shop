import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-not-found',
  imports: [RouterLink],
  template: `
    <div class="center">
      <h1>404 - Sayfa bulunamadı</h1>
      <p class="muted">Aradığınız sayfa mevcut değil.</p>
      <a class="btn" routerLink="/">Ana sayfaya dön</a>
    </div>
  `,
})
export class NotFoundComponent {}

@Component({
  selector: 'app-unauthorized',
  imports: [RouterLink],
  template: `
    <div class="center">
      <h1>403 - Yetkisiz erişim</h1>
      <p class="muted">Bu sayfayı görüntüleme yetkiniz yok.</p>
      <a class="btn" routerLink="/">Ana sayfaya dön</a>
    </div>
  `,
})
export class UnauthorizedComponent {}
