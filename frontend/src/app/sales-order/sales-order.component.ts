import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormArray, FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { forkJoin, timer } from 'rxjs';
import { InventoryApiService } from '../api/inventory-api.service';
import { FinishedGood } from '../models/finished-good';
import { ManagerNotification } from '../models/notification';

@Component({
  selector: 'app-sales-order',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './sales-order.component.html',
  styleUrl: './sales-order.component.css'
})
export class SalesOrderComponent implements OnInit {
  finishedGoods: FinishedGood[] = [];
  notifications: ManagerNotification[] = [];
  statusMessage = '';
  errorMessage = '';
  managerMessage = '';
  managerError = '';
  submitting = false;
  addingItem = false;

  readonly form = this.fb.group({
    customerName: ['', [Validators.required, Validators.maxLength(80)]],
    items: this.fb.array([this.createLine()])
  });

  readonly itemForm = this.fb.group({
    sku: ['', [Validators.required, Validators.maxLength(40)]],
    name: ['', [Validators.required, Validators.maxLength(120)]],
    availableStock: [0, [Validators.required, Validators.min(0)]],
    reorderThreshold: [0, [Validators.required, Validators.min(0)]]
  });

  constructor(
    private readonly fb: FormBuilder,
    private readonly api: InventoryApiService
  ) {}

  get items(): FormArray<FormGroup> {
    return this.form.get('items') as FormArray<FormGroup>;
  }

  ngOnInit(): void {
    this.refreshDashboard();
  }

  addLine(): void {
    this.items.push(this.createLine());
  }

  removeLine(index: number): void {
    if (this.items.length > 1) {
      this.items.removeAt(index);
    }
  }

  addFinishedGood(): void {
    if (this.itemForm.invalid) {
      this.itemForm.markAllAsTouched();
      return;
    }

    this.addingItem = true;
    this.managerMessage = '';
    this.managerError = '';

    const value = this.itemForm.getRawValue();
    this.api.createFinishedGood({
      sku: value.sku ?? '',
      name: value.name ?? '',
      availableStock: Number(value.availableStock),
      reorderThreshold: Number(value.reorderThreshold)
    }).subscribe({
      next: (good) => {
        this.managerMessage = `${good.sku} added to finished goods.`;
        this.itemForm.reset({
          sku: '',
          name: '',
          availableStock: 0,
          reorderThreshold: 0
        });
        this.refreshDashboard();
      },
      error: (error) => {
        this.managerError = error.error?.message ?? 'Unable to add finished good.';
      },
      complete: () => {
        this.addingItem = false;
      }
    });
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.submitting = true;
    this.errorMessage = '';
    this.statusMessage = '';

    const value = this.form.getRawValue();
    this.api.createSalesOrder({
      customerName: value.customerName ?? '',
      items: value.items.map((item) => ({
        finishedGoodId: Number(item['finishedGoodId']),
        quantity: Number(item['quantity'])
      }))
    }).subscribe({
      next: (order) => {
        this.statusMessage = `Sales order #${order.id} posted. Stock updated.`;
        this.form.reset();
        this.items.clear();
        this.items.push(this.createLine());
        timer(250).subscribe(() => this.refreshDashboard());
      },
      error: (error) => {
        this.errorMessage = error.error?.message ?? 'Unable to post sales order.';
      },
      complete: () => {
        this.submitting = false;
      }
    });
  }

  stockLabel(good: FinishedGood): string {
    return good.lowStockFlag ? 'Low stock' : 'Healthy';
  }

  private refreshDashboard(): void {
    forkJoin({
      goods: this.api.getFinishedGoods(),
      notifications: this.api.getNotifications()
    }).subscribe(({ goods, notifications }) => {
      this.finishedGoods = goods;
      this.notifications = notifications;
    });
  }

  private createLine(): FormGroup {
    return this.fb.group({
      finishedGoodId: [null, Validators.required],
      quantity: [1, [Validators.required, Validators.min(1)]]
    });
  }
}
