// Types from docs/api.md
export interface Category { id: number; name: string; description: string | null; }

export interface Product {
  id: number; name: string; description: string | null; price: number; stock: number;
  imageUrl: string | null; thumbnailUrl: string | null;
  categoryId: number; categoryName: string; createdAt: string;
}

export interface ProductInput {
  name: string; description?: string; price: number; stock: number; categoryId: number;
}

/** Presigned S3 upload: PUT the file to uploadUrl with these headers, then attach `key`. */
export interface UploadUrl { uploadUrl: string; key: string; headers: Record<string, string>; }

export interface Me { id: number; email: string; displayName: string; admin: boolean; }

export interface CartItem {
  id: number; productId: number; productName: string; imageUrl: string | null;
  unitPrice: number; quantity: number; lineTotal: number;
}

export interface Cart { items: CartItem[]; total: number; }

export interface OrderItem { productId: number; productName: string; unitPrice: number; quantity: number; }

export interface Order {
  id: number; status: string; totalAmount: number; shippingAddress: string;
  createdAt: string; customerEmail: string; items: OrderItem[];
}

/** Error body is { status, message }; falls back to a generic Turkish message. */
export function errorMessage(err: any, fallback = 'Bir hata oluştu.'): string {
  return err?.error?.message || fallback;
}
