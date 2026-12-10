import { Component, OnInit, computed, inject } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../core/auth';
import { CartService } from '../core/services';

@Component({
  selector: 'app-header',
  imports: [RouterLink, RouterLinkActive],
  template: `
    <header class="header">
      <a class="logo" routerLink="/">Cloud Shop</a>
      <nav class="nav">
        <a routerLink="/" routerLinkActive="active" [routerLinkActiveOptions]="{ exact: true }">Ana sayfa</a>
        <a routerLink="/products" routerLinkActive="active">Ürünler</a>
        <a routerLink="/categories" routerLinkActive="active">Kategoriler</a>
        @if (auth.signedIn()) {
          <a routerLink="/cart" routerLinkActive="active">Sepet <span class="badge">{{ cartCount() }}</span></a>
          <a routerLink="/orders" routerLinkActive="active">Siparişlerim</a>
          @if (auth.isAdmin()) {
            <a routerLink="/admin/products" routerLinkActive="active">Ürün yönetimi</a>
            <a routerLink="/admin/categories" routerLinkActive="active">Kategori yönetimi</a>
            <a routerLink="/admin/orders" routerLinkActive="active">Tüm siparişler</a>
          }
        }
      </nav>
      <div class="user">
        @if (auth.signedIn()) {
          <span>{{ auth.me()?.displayName || auth.account()?.name }}</span>
          <button class="btn secondary" (click)="auth.logout()">Çıkış</button>
        } @else {
          <button class="btn" (click)="auth.login()">Giriş yap</button>
        }
      </div>
    </header>
  `,
})
export class HeaderComponent implements OnInit {
  auth = inject(AuthService);
  private cart = inject(CartService);
  cartCount = computed(() => this.cart.cart()?.items.reduce((n, i) => n + i.quantity, 0) ?? 0);

  ngOnInit() {
    if (!this.auth.signedIn()) return;
    this.auth.loadMe().subscribe();
    this.cart.load().subscribe({ error: () => {} });
  }
}
