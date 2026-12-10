import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, OnChanges, inject, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Order, errorMessage } from '../../core/models';
import { OrderService } from '../../core/services';
import { LoadingSpinnerComponent } from '../../shared/loading-spinner.component';

@Component({
  selector: 'app-order-detail',
  imports: [CurrencyPipe, DatePipe, RouterLink, LoadingSpinnerComponent],
  template: `
    <a routerLink="/orders">&larr; Siparişlerim</a>
    @if (loading) { <app-loading-spinner /> }
    @if (error) { <p class="error">{{ error }}</p> }
    @if (order; as o) {
      <h1>Sipariş #{{ o.id }} <span class="status">{{ o.status }}</span></h1>
      <p class="muted">{{ o.createdAt | date: 'medium' }}</p>
      <h3>Teslimat adresi</h3>
      <p class="pre">{{ o.shippingAddress }}</p>
      <table class="table">
        <thead><tr><th>Ürün</th><th>Birim fiyat</th><th>Adet</th><th>Tutar</th></tr></thead>
        <tbody>
          @for (i of o.items; track i.productId) {
            <tr>
              <td><a [routerLink]="['/products', i.productId]">{{ i.productName }}</a></td>
              <td>{{ i.unitPrice | currency: 'TRY' }}</td>
              <td>{{ i.quantity }}</td>
              <td>{{ i.unitPrice * i.quantity | currency: 'TRY' }}</td>
            </tr>
          }
        </tbody>
      </table>
      <p class="summary"><strong>Toplam: {{ o.totalAmount | currency: 'TRY' }}</strong></p>
    }
  `,
})
export class OrderDetailComponent implements OnChanges {
  private service = inject(OrderService);
  id = input.required<string>();
  order: Order | null = null;
  loading = true;
  error = '';

  ngOnChanges() {
    this.service.get(Number(this.id())).subscribe({
      next: o => { this.order = o; this.loading = false; },
      error: e => { this.error = errorMessage(e, 'Sipariş bulunamadı.'); this.loading = false; },
    });
  }
}
