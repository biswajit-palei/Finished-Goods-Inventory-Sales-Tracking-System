export interface SalesOrderLineRequest {
  finishedGoodId: number;
  quantity: number;
}

export interface SalesOrderRequest {
  customerName: string;
  items: SalesOrderLineRequest[];
}

export interface SalesOrderResponse {
  id: number;
  customerName: string;
  createdAt: string;
  lines: Array<{
    finishedGoodId: number;
    sku: string;
    name: string;
    quantity: number;
  }>;
}
