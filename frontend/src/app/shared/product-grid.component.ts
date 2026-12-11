import { CurrencyPipe } from '@angular/common';
import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Product } from '../core/models';

@Component({
  selector: 'app-product-grid',
  imports: [RouterLink, CurrencyPipe],
  template: `
    <div class="grid">
      @for (p of products(); track p.id) {
        <a class="card" [routerLink]="['/products', p.id]">
          @if (p.thumbnailUrl || p.imageUrl; as src) {
            <img class="card-img" [src]="src" [alt]="p.name" (error)="useOriginal($event, p)" />
          } @else {
            <div class="card-img placeholder">Resim yok</div>
          }
          <div class="card-body">
            <h3>{{ p.name }}</h3>
            <small class="muted">{{ p.categoryName }}</small>
            <div class="price">{{ p.price | currency: 'TRY' }}</div>
            @if (p.stock <= 0) { <small class="error">Stokta yok</small> }
          </div>
        </a>
      } @empty {
        <p class="muted">Ürün bulunamadı.</p>
      }
    </div>
  `,
})
export class ProductGridComponent {
  products = input.required<Product[]>();

  /** The Lambda may not have produced the thumbnail yet: fall back to the original image. */
  useOriginal(event: Event, p: Product) {
    const img = event.target as HTMLImageElement;
    if (p.imageUrl && img.src !== p.imageUrl) img.src = p.imageUrl;
  }
}
