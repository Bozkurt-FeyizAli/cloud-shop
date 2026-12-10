import { Component, OnChanges, OnInit, inject, input } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { Category, Product, errorMessage } from '../../core/models';
import { CategoryService, ProductService } from '../../core/services';
import { LoadingSpinnerComponent } from '../../shared/loading-spinner.component';
import { ProductGridComponent } from '../../shared/product-grid.component';

/**
 * /products?q=&categoryId=  and  /categories/:categoryId (category detail).
 * Inputs come from route params / query params (withComponentInputBinding).
 */
@Component({
  selector: 'app-product-list',
  imports: [FormsModule, ProductGridComponent, LoadingSpinnerComponent],
  template: `
    <h1>{{ category?.name || 'Ürünler' }}</h1>
    @if (category?.description) { <p class="muted">{{ category?.description }}</p> }

    <form class="toolbar" (ngSubmit)="search()">
      <input name="q" [(ngModel)]="text" placeholder="Ürün ara..." />
      <select name="cat" [(ngModel)]="selectedCategory" (ngModelChange)="search()">
        <option [ngValue]="null">Tüm kategoriler</option>
        @for (c of categories; track c.id) { <option [ngValue]="c.id">{{ c.name }}</option> }
      </select>
      <button class="btn" type="submit">Ara</button>
    </form>

    @if (loading) { <app-loading-spinner /> }
    @else if (error) { <p class="error">{{ error }}</p> }
    @else { <app-product-grid [products]="products" /> }
  `,
})
export class ProductListComponent implements OnInit, OnChanges {
  private productService = inject(ProductService);
  private categoryService = inject(CategoryService);
  private router = inject(Router);

  q = input<string>();
  categoryId = input<string>();

  categories: Category[] = [];
  category: Category | null = null;
  products: Product[] = [];
  text = '';
  selectedCategory: number | null = null;
  loading = true;
  error = '';

  ngOnInit() {
    this.categoryService.list().subscribe({ next: c => (this.categories = c), error: () => {} });
  }

  ngOnChanges() {
    this.text = this.q() ?? '';
    this.selectedCategory = this.categoryId() ? Number(this.categoryId()) : null;
    this.category = null;
    if (this.selectedCategory) {
      this.categoryService.get(this.selectedCategory).subscribe({ next: c => (this.category = c), error: () => {} });
    }
    this.loading = true;
    this.error = '';
    this.productService.list({ categoryId: this.selectedCategory, q: this.text }).subscribe({
      next: p => { this.products = p; this.loading = false; },
      error: e => { this.error = errorMessage(e, 'Ürünler yüklenemedi.'); this.loading = false; },
    });
  }

  search() {
    this.router.navigate(['/products'], {
      queryParams: { q: this.text || null, categoryId: this.selectedCategory || null },
    });
  }
}
