export interface FinishedGoodRequest {
  sku: string;
  name: string;
  availableStock: number;
  reorderThreshold: number;
}
