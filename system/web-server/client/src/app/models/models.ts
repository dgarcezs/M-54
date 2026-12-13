export type AssetType = 'STOCK' | 'BOND' | 'ETF' | 'CRYPTO' | 'FUND' | 'OTHER';

export interface Asset {
  id?: number;
  ticker: string;
  name: string;
  type: AssetType;
  currency: string;
  sector?: string | null;
  description?: string | null;
  averagePrice?: number | null;
  createdAt?: string;
}

export interface Holding {
  id?: number;
  assetId: number;
  quantity: number;
  averagePrice: number;
  totalCost: number;
  updatedAt?: string;
}

export type TransactionType = 'BUY' | 'SELL';

export interface AssetTransaction {
  id?: number;
  assetId: number;
  type: TransactionType;
  quantity: number;
  unitPrice: number;
  fees: number;
  tradeDate: string;
  notes?: string | null;
  createdAt?: string;
  totalAmount?: number;
}
