import { CurrencyPipe } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Category, Product, ProductInput, errorMessage } from '../../core/models';
import { CategoryService, ProductService } from '../../core/services';

const empty = (): ProductInput => ({ name: '', description: '', price: 0, stock: 0, categoryId: 0, imageUrl: '' });

@Component({
  selector: 'app-manage-products',
  imports: [CurrencyPipe, FormsModule],
  template: `
    <h1>Ürün yönetimi</h1>
    <form class="form box" (ngSubmit)="save()">
      <h3>{{ editingId ? 'Ürünü düzenle #' + editingId : 'Yeni ürün' }}</h3>
      <label>Ad <input name="name" [(ngModel)]="form.name" required /></label>
      <label>Açıklama <textarea name="description" rows="3" [(ngModel)]="form.description"></textarea></label>
      <label>Fiyat (TRY) <input name="price" type="number" min="0" step="0.01" [(ngModel)]="form.price" required /></label>
      <label>Stok <input name="stock" type="number" min="0" [(ngModel)]="form.stock" required /></label>
      <label>Kategori
        <select name="categoryId" [(ngModel)]="form.categoryId" required>
          <option [ngValue]="0" disabled>Seçin</option>
          @for (c of categories; track c.id) { <option [ngValue]="c.id">{{ c.name }}</option> }
        </select>
      </label>
      <!-- TODO(aws): image upload via presigned URL (POST /api/products/{id}/image-upload-url) -->
      <label>Resim URL <input name="imageUrl" [(ngModel)]="form.imageUrl" placeholder="https://..." /></label>
      @if (error) { <p class="error">{{ error }}</p> }
      <div class="toolbar">
        <button class="btn" type="submit" [disabled]="!form.name || !form.categoryId">Kaydet</button>
        @if (editingId) { <button class="btn secondary" type="button" (click)="reset()">Vazgeç</button> }
      </div>
    </form>

    <table class="table">
      <thead><tr><th>#</th><th>Ad</th><th>Kategori</th><th>Fiyat</th><th>Stok</th><th></th></tr></thead>
      <tbody>
        @for (p of products; track p.id) {
          <tr>
            <td>{{ p.id }}</td>
            <td>{{ p.name }}</td>
            <td>{{ p.categoryName }}</td>
            <td>{{ p.price | currency: 'TRY' }}</td>
            <td>{{ p.stock }}</td>
            <td>
              <button class="btn small secondary" (click)="edit(p)">Düzenle</button>
              <button class="btn small danger" (click)="remove(p)">Sil</button>
            </td>
          </tr>
        }
      </tbody>
    </table>
  `,
})
export class ManageProductsComponent implements OnInit {
  private productService = inject(ProductService);
  private categoryService = inject(CategoryService);
  products: Product[] = [];
  categories: Category[] = [];
  form = empty();
  editingId: number | null = null;
  error = '';

  ngOnInit() {
    this.categoryService.list().subscribe(c => (this.categories = c));
    this.load();
  }

  load() { this.productService.list().subscribe(p => (this.products = p)); }

  edit(p: Product) {
    this.editingId = p.id;
    this.form = { name: p.name, description: p.description ?? '', price: p.price, stock: p.stock, categoryId: p.categoryId, imageUrl: p.imageUrl ?? '' };
  }

  reset() { this.editingId = null; this.form = empty(); this.error = ''; }

  save() {
    const body: ProductInput = { ...this.form, description: this.form.description || undefined, imageUrl: this.form.imageUrl || undefined };
    const req = this.editingId ? this.productService.update(this.editingId, body) : this.productService.create(body);
    req.subscribe({
      next: () => { this.reset(); this.load(); },
      error: e => (this.error = errorMessage(e, 'Ürün kaydedilemedi.')),
    });
  }

  remove(p: Product) {
    if (!confirm(`"${p.name}" silinsin mi?`)) return;
    this.productService.delete(p.id).subscribe({ next: () => this.load(), error: e => (this.error = errorMessage(e)) });
  }
}
