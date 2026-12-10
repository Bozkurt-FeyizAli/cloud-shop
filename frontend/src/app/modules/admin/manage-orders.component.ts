import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { Order, errorMessage } from '../../core/models';
import { OrderService } from '../../core/services';

/** Read-only list of everyone's orders. */
@Component({
  selector: 'app-manage-orders',
  imports: [CurrencyPipe, DatePipe],
  template: `
    <h1>Tüm siparişler</h1>
    @if (error) { <p class="error">{{ error }}</p> }
    <table class="table">
      <thead><tr><th>No</th><th>Tarih</th><th>Müşteri</th><th>Ürünler</th><th>Adres</th><th>Durum</th><th>Tutar</th></tr></thead>
      <tbody>
        @for (o of orders; track o.id) {
          <tr>
            <td>#{{ o.id }}</td>
            <td>{{ o.createdAt | date: 'short' }}</td>
            <td>{{ o.customerEmail }}</td>
            <td>@for (i of o.items; track i.productId) { <div>{{ i.quantity }} × {{ i.productName }}</div> }</td>
            <td class="pre">{{ o.shippingAddress }}</td>
            <td><span class="status">{{ o.status }}</span></td>
            <td>{{ o.totalAmount | currency: 'TRY' }}</td>
          </tr>
        } @empty {
          <tr><td colspan="7" class="muted">Sipariş yok.</td></tr>
        }
      </tbody>
    </table>
  `,
})
export class ManageOrdersComponent implements OnInit {
  private service = inject(OrderService);
  orders: Order[] = [];
  error = '';

  ngOnInit() {
    this.service.all().subscribe({ next: o => (this.orders = o), error: e => (this.error = errorMessage(e, 'Siparişler yüklenemedi.')) });
  }
}
