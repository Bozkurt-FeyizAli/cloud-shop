# API sözleşmesi (backend ↔ frontend)

Tüm uçlar `/api` altında. Gövdeler JSON. Giriş gerektiren uçlar
`Authorization: Bearer <Entra access token>` ister; backend token'ı Entra ID'nin
public key'leriyle doğrular (imza, issuer, audience, süre).

Roller Entra **app role** olarak gelir (token'daki `roles` claim'i). Tek rol var:
`Admin`. Rolü olmayan her giriş yapmış kullanıcı müşteridir.

## Herkese açık
| Metot | Yol | Cevap |
|---|---|---|
| GET | `/api/health` | `{ "status": "ok" }` |
| GET | `/api/categories` | `Category[]` |
| GET | `/api/categories/{id}` | `Category` |
| GET | `/api/products?categoryId=&q=` | `Product[]` (ikisi de isteğe bağlı) |
| GET | `/api/products/{id}` | `Product` |

## Giriş yapmış kullanıcı
| Metot | Yol | Gövde | Cevap |
|---|---|---|---|
| GET | `/api/me` | – | `Me` (ilk çağrıda kullanıcı DB'ye kaydedilir) |
| GET | `/api/cart` | – | `Cart` |
| POST | `/api/cart/items` | `{ productId, quantity }` | `Cart` |
| PATCH | `/api/cart/items/{itemId}` | `{ quantity }` | `Cart` |
| DELETE | `/api/cart/items/{itemId}` | – | `Cart` |
| POST | `/api/orders` | `{ shippingAddress }` | `Order` (sepetten oluşturur, stoktan düşer, sepeti boşaltır) |
| GET | `/api/orders` | – | `Order[]` (sadece kendi siparişleri) |
| GET | `/api/orders/{id}` | – | `Order` (başkasınınsa 404) |

## Sadece Admin
| Metot | Yol | Gövde |
|---|---|---|
| POST | `/api/categories` | `{ name, description }` |
| PUT | `/api/categories/{id}` | `{ name, description }` |
| DELETE | `/api/categories/{id}` | – |
| POST | `/api/products` | `ProductInput` |
| PUT | `/api/products/{id}` | `ProductInput` |
| DELETE | `/api/products/{id}` | – (soft delete) |
| GET | `/api/admin/orders` | – → `Order[]` (herkesin siparişleri) |
| POST | `/api/products/{id}/image-upload-url` | `{ contentType }` → `UploadUrl` (JPEG/PNG/WebP; S3 kapalıysa 503) |
| PUT | `/api/products/{id}/image` | `{ key }` → `Product` (key sadece bu ürün için verilmiş olabilir) |

### Resim yükleme akışı
1. `POST .../image-upload-url` → API (Azure) 5 dakikalık presigned S3 PUT linki üretir.
2. Tarayıcı dosyayı `uploadUrl`'e `PUT` eder (`headers` ile) — dosya API'den geçmez, doğrudan S3'e (AWS).
3. `PUT .../image` `{ key }` → ürüne bağlanır. S3 olayı Lambda'yı tetikler → `thumbs/...jpg`.
4. Ürün yanıtlarında `imageUrl`/`thumbnailUrl` 1 saatlik presigned GET linkleridir (bucket private).
   Küçük resim henüz yoksa link 404 verir; arayüz asıl resme düşer.

## Tipler
```ts
Category     { id: number; name: string; description: string | null }
Product      { id: number; name: string; description: string | null; price: number;
               stock: number; imageUrl: string | null; thumbnailUrl: string | null;
               categoryId: number; categoryName: string; createdAt: string }
ProductInput { name: string; description?: string; price: number; stock: number;
               categoryId: number }
UploadUrl    { uploadUrl: string; key: string; headers: Record<string, string> }
Me           { id: number; email: string; displayName: string; admin: boolean }
CartItem     { id: number; productId: number; productName: string; imageUrl: string | null;
               unitPrice: number; quantity: number; lineTotal: number }
Cart         { items: CartItem[]; total: number }
OrderItem    { productId: number; productName: string; unitPrice: number; quantity: number }
Order        { id: number; status: string; totalAmount: number; shippingAddress: string;
               createdAt: string; customerEmail: string; items: OrderItem[] }
```

Hata cevabı: `{ "status": 404, "message": "..." }` (400, 403, 404, 409).
