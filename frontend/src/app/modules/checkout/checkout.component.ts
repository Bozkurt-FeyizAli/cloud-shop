import { CurrencyPipe } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { errorMessage } from '../../core/models';
import { CartService, OrderService } from '../../core/services';

/** Shipping address only; there is no payment step. */
@Component({
  selector: 'app-checkout',
  imports: [CurrencyPipe, FormsModule, RouterLink],
  template: `
    <h1>Siparişi tamamla</h1>
    @if (cartService.cart(); as cart) {
      @if (cart.items.length === 0) {
        <p class="muted">Sepetiniz boş. <a routerLink="/products">Ürünlere göz atın</a>.</p>
      } @else {
        <ul class="plain">
          @for (item of cart.items; track item.id) {
            <li>{{ item.quantity }} × {{ item.productName }} — {{ item.lineTotal | currency: 'TRY' }}</li>
          }
        </ul>
        <p><strong>Toplam: {{ cart.total | currency: 'TRY' }}</strong></p>
        <form class="form" (ngSubmit)="submit()">
          <label>Teslimat adresi
            <textarea name="address" rows="4" [(ngModel)]="shippingAddress" required></textarea>
          </label>
          @if (error) { <p class="error">{{ error }}</p> }
          <button class="btn" type="submit" [disabled]="sending || !shippingAddress.trim()">Siparişi ver</button>
        </form>
      }
    }
  `,
})
export class CheckoutComponent implements OnInit {
  cartService = inject(CartService);
  private orders = inject(OrderService);
  private router = inject(Router);
  shippingAddress = '';
  sending = false;
  error = '';

  ngOnInit() { this.cartService.load().subscribe({ error: e => (this.error = errorMessage(e)) }); }

  submit() {
    this.sending = true;
    this.error = '';
    this.orders.checkout(this.shippingAddress.trim()).subscribe({
      next: order => this.router.navigate(['/checkout/success', order.id]),
      error: e => { this.error = errorMessage(e, 'Sipariş oluşturulamadı.'); this.sending = false; },
    });
  }
}
