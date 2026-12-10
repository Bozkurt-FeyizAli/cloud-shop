import { CurrencyPipe } from '@angular/common';
import { Component, OnChanges, inject, input } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth';
import { Product, errorMessage } from '../../core/models';
import { CartService, ProductService } from '../../core/services';
import { LoadingSpinnerComponent } from '../../shared/loading-spinner.component';

@Component({
  selector: 'app-product-detail',
  imports: [CurrencyPipe, FormsModule, RouterLink, LoadingSpinnerComponent],
  template: `
    @if (loading) { <app-loading-spinner /> }
    @if (error) { <p class="error">{{ error }}</p> }
    @if (product; as p) {
      <div class="detail">
        @if (p.imageUrl) { <img class="detail-img" [src]="p.imageUrl" [alt]="p.name" /> }
        @else { <div class="detail-img placeholder">Resim yok</div> }
        <div>
          <h1>{{ p.name }}</h1>
          <a class="muted" [routerLink]="['/categories', p.categoryId]">{{ p.categoryName }}</a>
          <p>{{ p.description }}</p>
          <div class="price big">{{ p.price | currency: 'TRY' }}</div>
          @if (p.stock > 0) {
            <p class="muted">{{ p.stock < 10 ? 'Son ' + p.stock + ' ürün!' : 'Stokta var' }}</p>
            <div class="toolbar">
              <input type="number" min="1" [max]="p.stock" [(ngModel)]="quantity" style="width: 5rem" />
              <button class="btn" [disabled]="adding" (click)="addToCart(p)">Sepete ekle</button>
            </div>
          } @else {
            <p class="error">Stokta yok</p>
          }
          @if (message) { <p class="success">{{ message }} <a routerLink="/cart">Sepete git</a></p> }
        </div>
      </div>
    }
  `,
})
export class ProductDetailComponent implements OnChanges {
  private products = inject(ProductService);
  private cart = inject(CartService);
  private auth = inject(AuthService);

  id = input.required<string>();
  product: Product | null = null;
  quantity = 1;
  loading = true;
  adding = false;
  error = '';
  message = '';

  ngOnChanges() {
    this.loading = true;
    this.products.get(Number(this.id())).subscribe({
      next: p => { this.product = p; this.loading = false; },
      error: e => { this.error = errorMessage(e, 'Ürün bulunamadı.'); this.loading = false; },
    });
  }

  addToCart(p: Product) {
    if (!this.auth.signedIn()) return this.auth.login(`/products/${p.id}`);
    this.adding = true;
    this.error = this.message = '';
    this.cart.add(p, this.quantity).subscribe({
      next: () => { this.message = 'Sepete eklendi.'; this.adding = false; },
      error: e => { this.error = errorMessage(e, 'Sepete eklenemedi.'); this.adding = false; },
    });
  }
}
