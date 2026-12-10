import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Category, errorMessage } from '../../core/models';
import { CategoryService } from '../../core/services';

@Component({
  selector: 'app-manage-categories',
  imports: [FormsModule],
  template: `
    <h1>Kategori yönetimi</h1>
    <form class="form box" (ngSubmit)="save()">
      <h3>{{ editingId ? 'Kategoriyi düzenle #' + editingId : 'Yeni kategori' }}</h3>
      <label>Ad <input name="name" [(ngModel)]="name" required /></label>
      <label>Açıklama <input name="description" [(ngModel)]="description" /></label>
      @if (error) { <p class="error">{{ error }}</p> }
      <div class="toolbar">
        <button class="btn" type="submit" [disabled]="!name">Kaydet</button>
        @if (editingId) { <button class="btn secondary" type="button" (click)="reset()">Vazgeç</button> }
      </div>
    </form>

    <table class="table">
      <thead><tr><th>#</th><th>Ad</th><th>Açıklama</th><th></th></tr></thead>
      <tbody>
        @for (c of categories; track c.id) {
          <tr>
            <td>{{ c.id }}</td>
            <td>{{ c.name }}</td>
            <td>{{ c.description }}</td>
            <td>
              <button class="btn small secondary" (click)="edit(c)">Düzenle</button>
              <button class="btn small danger" (click)="remove(c)">Sil</button>
            </td>
          </tr>
        }
      </tbody>
    </table>
  `,
})
export class ManageCategoriesComponent implements OnInit {
  private service = inject(CategoryService);
  categories: Category[] = [];
  name = '';
  description = '';
  editingId: number | null = null;
  error = '';

  ngOnInit() { this.load(); }
  load() { this.service.list().subscribe(c => (this.categories = c)); }

  edit(c: Category) { this.editingId = c.id; this.name = c.name; this.description = c.description ?? ''; }
  reset() { this.editingId = null; this.name = this.description = this.error = ''; }

  save() {
    const body = { name: this.name, description: this.description };
    const req = this.editingId ? this.service.update(this.editingId, body) : this.service.create(body);
    req.subscribe({ next: () => { this.reset(); this.load(); }, error: e => (this.error = errorMessage(e, 'Kategori kaydedilemedi.')) });
  }

  remove(c: Category) {
    if (!confirm(`"${c.name}" silinsin mi?`)) return;
    this.service.delete(c.id).subscribe({ next: () => this.load(), error: e => (this.error = errorMessage(e, 'Kategori silinemedi.')) });
  }
}
