import { Component, OnInit, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Category, errorMessage } from '../../core/models';
import { CategoryService } from '../../core/services';
import { LoadingSpinnerComponent } from '../../shared/loading-spinner.component';

/** Category grid: the /categories page and also embedded on the home page. */
@Component({
  selector: 'app-category-list',
  imports: [RouterLink, LoadingSpinnerComponent],
  template: `
    <h1>Kategoriler</h1>
    @if (loading) { <app-loading-spinner /> }
    @if (error) { <p class="error">{{ error }}</p> }
    <div class="grid">
      @for (c of categories; track c.id) {
        <a class="card card-body" [routerLink]="['/categories', c.id]">
          <h3>{{ c.name }}</h3>
          <small class="muted">{{ c.description || 'Koleksiyonu keşfedin' }}</small>
        </a>
      } @empty {
        @if (!loading && !error) { <p class="muted">Kategori yok.</p> }
      }
    </div>
  `,
})
export class CategoryListComponent implements OnInit {
  private service = inject(CategoryService);
  categories: Category[] = [];
  loading = true;
  error = '';

  ngOnInit() {
    this.service.list().subscribe({
      next: c => { this.categories = c; this.loading = false; },
      error: e => { this.error = errorMessage(e, 'Kategoriler yüklenemedi.'); this.loading = false; },
    });
  }
}
