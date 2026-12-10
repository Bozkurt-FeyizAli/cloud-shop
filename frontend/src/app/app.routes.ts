import { Routes } from '@angular/router';
import { adminGuard, signedInGuard } from './core/auth';

export const routes: Routes = [
  { path: '', loadComponent: () => import('./modules/home/home.component').then(m => m.HomeComponent) },
  { path: 'products', loadComponent: () => import('./modules/products/product-list.component').then(m => m.ProductListComponent) },
  { path: 'products/:id', loadComponent: () => import('./modules/products/product-detail.component').then(m => m.ProductDetailComponent) },
  { path: 'categories', loadComponent: () => import('./modules/category/category-list.component').then(m => m.CategoryListComponent) },
  // Category detail = product list filtered by the category
  { path: 'categories/:categoryId', loadComponent: () => import('./modules/products/product-list.component').then(m => m.ProductListComponent) },
  { path: 'cart', canActivate: [signedInGuard], loadComponent: () => import('./modules/cart/cart.component').then(m => m.CartComponent) },
  { path: 'checkout', canActivate: [signedInGuard], loadComponent: () => import('./modules/checkout/checkout.component').then(m => m.CheckoutComponent) },
  { path: 'checkout/success/:id', canActivate: [signedInGuard], loadComponent: () => import('./modules/checkout/checkout-success.component').then(m => m.CheckoutSuccessComponent) },
  { path: 'orders', canActivate: [signedInGuard], loadComponent: () => import('./modules/user/order-list.component').then(m => m.OrderListComponent) },
  { path: 'orders/:id', canActivate: [signedInGuard], loadComponent: () => import('./modules/user/order-detail.component').then(m => m.OrderDetailComponent) },
  {
    path: 'admin',
    canActivate: [adminGuard],
    children: [
      { path: '', redirectTo: 'products', pathMatch: 'full' },
      { path: 'products', loadComponent: () => import('./modules/admin/manage-products.component').then(m => m.ManageProductsComponent) },
      { path: 'categories', loadComponent: () => import('./modules/admin/manage-categories.component').then(m => m.ManageCategoriesComponent) },
      { path: 'orders', loadComponent: () => import('./modules/admin/manage-orders.component').then(m => m.ManageOrdersComponent) },
    ],
  },
  { path: 'unauthorized', loadComponent: () => import('./modules/error-pages/error-pages').then(m => m.UnauthorizedComponent) },
  { path: '**', loadComponent: () => import('./modules/error-pages/error-pages').then(m => m.NotFoundComponent) },
];
