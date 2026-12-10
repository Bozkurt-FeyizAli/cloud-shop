import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Order, errorMessage } from '../../core/models';
import { OrderService } from '../../core/services';
import { LoadingSpinnerComponent } from '../../shared/loading-spinner.component';

@Component({
  selector: 'app-order-list',
  imports: [CurrencyPipe, DatePipe, RouterLink, LoadingSpinnerComponent],
  template: `
    <h1>Siparişlerim</h1>
    @if (loading) { <app-loading-spinner /> }
    @if (error) { <p class="error">{{ error }}</p> }
    @if (!loading && !error) {
      <table class="table">
        <thead><tr><th>No</th><th>Tarih</th><th>Durum</th><th>Tutar</th></tr></thead>
        <tbody>
          @for (o of orders; track o.id) {
            <tr>
              <td><a [routerLink]="['/orders', o.id]">#{{ o.id }}</a></td>
              <td>{{ o.createdAt | date: 'medium' }}</td>
              <td><span class="status">{{ o.status }}</span></td>
              <td>{{ o.totalAmount | currency: 'TRY' }}</td>
            </tr>
          } @empty {
            <tr><td colspan="4" class="muted">Henüz siparişiniz yok.</td></tr>
          }
        </tbody>
      </table>
    }
  `,
})
export class OrderListComponent implements OnInit {
  private service = inject(OrderService);
  orders: Order[] = [];
  loading = true;
  error = '';

  ngOnInit() {
    this.service.mine().subscribe({
      next: o => { this.orders = o; this.loading = false; },
      error: e => { this.error = errorMessage(e, 'Siparişler yüklenemedi.'); this.loading = false; },
    });
  }
}
