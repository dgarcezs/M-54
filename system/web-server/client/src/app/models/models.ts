export interface AuxType {
  id?: number;
  code: string;
  description?: string | null;
  createdAt?: string;
}

export interface Asset {
  id?: number;
  ticker: string;
  name: string;
  type: string;
  currency: string;
  sector?: string | null;
  description?: string | null;
  averagePrice?: number | null;
  createdAt?: string;
}

export interface Holding {
  id?: number;
  portfolioId: number;
  assetId: number;
  holdingDate: string;
  quantity: number;
  averagePrice: number;
  unitPrice?: number | null;
  totalValue?: number | null;
  totalCost: number;
  updatedAt?: string;
}

export interface AssetPrice {
  id?: number;
  assetId: number;
  priceDate: string;
  unitPrice: number;
  createdAt?: string;
}

export interface Portfolio {
  id?: number;
  description: string;
  startDate: string;
  currentDate?: string | null;
  createdAt?: string;
  updatedAt?: string;
}

export interface CashProvent {
  id?: number;
  portfolioId: number;
  assetId: number;
  paymentDate: string;
  type: string;
  baseQuantity: number;
  grossValue: number;
  taxAmount: number;
  taxRate: number;
  netValue: number;
  createdAt?: string;
}

export type TransactionType = 'BUY' | 'SELL' | 'CARREGAMENTO';

export interface AssetTransaction {
  id?: number;
  assetId: number;
  portfolioId?: number | null;
  type: TransactionType;
  quantity: number;
  unitPrice: number;
  fees: number;
  tradeDate: string;
  notes?: string | null;
  createdAt?: string;
  totalAmount?: number;
}
