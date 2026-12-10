import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-footer',
  imports: [RouterLink],
  template: `
    <footer class="footer">
      <span>&copy; {{ year }} Cloud Shop</span>
      <a routerLink="/products">Ürünler</a>
      <a routerLink="/categories">Kategoriler</a>
    </footer>
  `,
})
export class FooterComponent {
  year = new Date().getFullYear();
}
