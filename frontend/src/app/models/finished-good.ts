export interface FinishedGood {
  id: number;
  sku: string;
  name: string;
  availableStock: number;
  reorderThreshold: number;
  lowStockFlag: boolean;
}
