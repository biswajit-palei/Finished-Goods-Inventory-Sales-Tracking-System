import { Component } from '@angular/core';
import { SalesOrderComponent } from './sales-order/sales-order.component';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [SalesOrderComponent],
  template: '<app-sales-order />'
})
export class AppComponent {}
