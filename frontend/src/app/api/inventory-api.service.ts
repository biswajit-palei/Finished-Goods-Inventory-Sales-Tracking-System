import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { FinishedGood } from '../models/finished-good';
import { FinishedGoodRequest } from '../models/finished-good-request';
import { ManagerNotification } from '../models/notification';
import { SalesOrderRequest, SalesOrderResponse } from '../models/sales-order';

@Injectable({ providedIn: 'root' })
export class InventoryApiService {
  constructor(private readonly http: HttpClient) {}

  getFinishedGoods(): Observable<FinishedGood[]> {
    return this.http.get<FinishedGood[]>('/api/finished-goods');
  }

  createFinishedGood(request: FinishedGoodRequest): Observable<FinishedGood> {
    return this.http.post<FinishedGood>('/api/finished-goods', request);
  }

  getNotifications(): Observable<ManagerNotification[]> {
    return this.http.get<ManagerNotification[]>('/api/notifications');
  }

  createSalesOrder(request: SalesOrderRequest): Observable<SalesOrderResponse> {
    return this.http.post<SalesOrderResponse>('/api/sales-orders', request);
  }
}
