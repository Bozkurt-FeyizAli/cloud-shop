import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-checkout-success',
  imports: [RouterLink],
  template: `
    <div class="center">
      <h1>Siparişiniz alındı!</h1>
      <p>Sipariş numaranız: <strong>#{{ id() }}</strong></p>
      <a class="btn" [routerLink]="['/orders', id()]">Siparişi görüntüle</a>
      <a class="btn secondary" routerLink="/products">Alışverişe devam et</a>
    </div>
  `,
})
export class CheckoutSuccessComponent {
  id = input.required<string>();
}
