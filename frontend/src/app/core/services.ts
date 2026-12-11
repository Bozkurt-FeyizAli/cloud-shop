import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { Observable, map, switchMap, tap } from 'rxjs';
import { environment } from '../../environments/environment';
import { AnalyticsService } from './analytics.service';
import { Cart, Category, Order, Product, ProductInput, UploadUrl } from './models';

const api = environment.apiUrl;

@Injectable({ providedIn: 'root' })
export class CategoryService {
  private http = inject(HttpClient);
  list() { return this.http.get<Category[]>(`${api}/categories`); }
  get(id: number) { return this.http.get<Category>(`${api}/categories/${id}`); }
  // Admin
  create(body: { name: string; description: string }) { return this.http.post<Category>(`${api}/categories`, body); }
  update(id: number, body: { name: string; description: string }) { return this.http.put<Category>(`${api}/categories/${id}`, body); }
  delete(id: number) { return this.http.delete<void>(`${api}/categories/${id}`); }
}

@Injectable({ providedIn: 'root' })
export class ProductService {
  private http = inject(HttpClient);
  private analytics = inject(AnalyticsService);
  list(filter: { categoryId?: number | null; q?: string | null } = {}) {
    const params: Record<string, string> = {};
    if (filter.categoryId) params['categoryId'] = String(filter.categoryId);
    if (filter.q) params['q'] = filter.q;
    return this.http.get<Product[]>(`${api}/products`, { params });
  }
  get(id: number) { return this.http.get<Product>(`${api}/products/${id}`); }
  // Admin
  create(body: ProductInput) { return this.http.post<Product>(`${api}/products`, body); }
  update(id: number, body: ProductInput) { return this.http.put<Product>(`${api}/products/${id}`, body); }
  delete(id: number) { return this.http.delete<void>(`${api}/products/${id}`); }

  /**
   * Image upload in three steps (the file never passes through our API):
   * 1. API (Azure) returns a presigned S3 PUT URL,  2. browser uploads the file straight to S3 (AWS),
   * 3. API stores the object key on the product. S3 then triggers the thumbnail Lambda.
   */
  uploadImage(id: number, file: File): Observable<Product> {
    return this.http.post<UploadUrl>(`${api}/products/${id}/image-upload-url`, { contentType: file.type }).pipe(
      switchMap(u => this.http.put(u.uploadUrl, file, { headers: u.headers }).pipe(map(() => u.key))),
      switchMap(key => this.http.put<Product>(`${api}/products/${id}/image`, { key })),
      tap(() => this.analytics.track('upload_product_image', { product_id: id, content_type: file.type, file_size: file.size })),
    );
  }
}

/** Cart of the signed-in user (server side). The latest cart is kept in a signal for the header badge. */
@Injectable({ providedIn: 'root' })
export class CartService {
  private http = inject(HttpClient);
  private analytics = inject(AnalyticsService);
  readonly cart = signal<Cart | null>(null);

  private keep = (o: Observable<Cart>) => o.pipe(tap(c => this.cart.set(c)));

  load() { return this.keep(this.http.get<Cart>(`${api}/cart`)); }
  add(product: Product, quantity = 1) {
    return this.keep(this.http.post<Cart>(`${api}/cart/items`, { productId: product.id, quantity })).pipe(
      tap(() => this.analytics.track('add_to_cart', {
        product_id: product.id, product_name: product.name, value: product.price * quantity,
      })),
    );
  }
  setQuantity(itemId: number, quantity: number) {
    return this.keep(this.http.patch<Cart>(`${api}/cart/items/${itemId}`, { quantity }));
  }
  remove(itemId: number) { return this.keep(this.http.delete<Cart>(`${api}/cart/items/${itemId}`)); }
}

@Injectable({ providedIn: 'root' })
export class OrderService {
  private http = inject(HttpClient);
  private cart = inject(CartService);
  private analytics = inject(AnalyticsService);

  /** Creates the order from the cart; the server empties the cart. */
  checkout(shippingAddress: string) {
    return this.http.post<Order>(`${api}/orders`, { shippingAddress }).pipe(
      tap(order => {
        this.cart.cart.set({ items: [], total: 0 });
        this.analytics.track('purchase_complete', { order_id: order.id, value: order.totalAmount });
      }),
    );
  }
  mine() { return this.http.get<Order[]>(`${api}/orders`); }
  get(id: number) { return this.http.get<Order>(`${api}/orders/${id}`); }
  // Admin
  all() { return this.http.get<Order[]>(`${api}/admin/orders`); }
}
