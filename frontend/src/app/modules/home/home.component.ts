import { Component, OnInit, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Product } from '../../core/models';
import { ProductService } from '../../core/services';
import { ProductGridComponent } from '../../shared/product-grid.component';
import { CategoryListComponent } from '../category/category-list.component';

@Component({
  selector: 'app-home',
  imports: [RouterLink, ProductGridComponent, CategoryListComponent],
  template: `
    <section class="hero">
      <h1>Cloud Shop'a hoş geldiniz</h1>
      <p>Elektronik, moda ve daha fazlasında en iyi fırsatlar.</p>
      <a class="btn" routerLink="/products">Alışverişe başla</a>
    </section>

    <app-category-list />

    <h1>Yeni ürünler</h1>
    <app-product-grid [products]="newest" />
  `,
})
export class HomeComponent implements OnInit {
  private products = inject(ProductService);
  newest: Product[] = [];

  ngOnInit() {
    this.products.list().subscribe({
      next: list => (this.newest = [...list].sort((a, b) => b.createdAt.localeCompare(a.createdAt)).slice(0, 8)),
      error: () => (this.newest = []),
    });
  }
}
