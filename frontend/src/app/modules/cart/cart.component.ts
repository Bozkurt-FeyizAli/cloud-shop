import { CurrencyPipe } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { errorMessage } from '../../core/models';
import { CartService } from '../../core/services';
import { LoadingSpinnerComponent } from '../../shared/loading-spinner.component';

@Component({
  selector: 'app-cart',
  imports: [CurrencyPipe, RouterLink, LoadingSpinnerComponent],
  template: `
    <h1>Sepetim</h1>
    @if (error) { <p class="error">{{ error }}</p> }
    @if (cartService.cart(); as cart) {
      @if (cart.items.length === 0) {
        <p class="muted">Sepetiniz boş.</p>
        <a class="btn" routerLink="/products">Alışverişe devam et</a>
      } @else {
        <table class="table">
          <thead><tr><th>Ürün</th><th>Fiyat</th><th>Adet</th><th>Tutar</th><th></th></tr></thead>
          <tbody>
            @for (item of cart.items; track item.id) {
              <tr>
                <td><a [routerLink]="['/products', item.productId]">{{ item.productName }}</a></td>
                <td>{{ item.unitPrice | currency: 'TRY' }}</td>
                <td>
                  <button class="btn small secondary" [disabled]="item.quantity <= 1" (click)="setQuantity(item.id, item.quantity - 1)">-</button>
                  {{ item.quantity }}
                  <button class="btn small secondary" (click)="setQuantity(item.id, item.quantity + 1)">+</button>
                </td>
                <td>{{ item.lineTotal | currency: 'TRY' }}</td>
                <td><button class="btn small danger" (click)="remove(item.id)">Kaldır</button></td>
              </tr>
            }
          </tbody>
        </table>
        <div class="summary">
          <strong>Toplam: {{ cart.total | currency: 'TRY' }}</strong>
          <a class="btn secondary" routerLink="/products">Alışverişe devam et</a>
          <a class="btn" routerLink="/checkout">Siparişi tamamla</a>
        </div>
      }
    } @else if (!error) {
      <app-loading-spinner />
    }
  `,
})
export class CartComponent implements OnInit {
  cartService = inject(CartService);
  error = '';

  private handle = { error: (e: unknown) => (this.error = errorMessage(e, 'Sepet güncellenemedi.')) };

  ngOnInit() { this.cartService.load().subscribe(this.handle); }
  setQuantity(itemId: number, quantity: number) { this.error = ''; this.cartService.setQuantity(itemId, quantity).subscribe(this.handle); }
  remove(itemId: number) { this.error = ''; this.cartService.remove(itemId).subscribe(this.handle); }
}
