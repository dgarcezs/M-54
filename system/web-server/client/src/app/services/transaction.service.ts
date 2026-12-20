import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AssetTransaction, TransactionType } from '../models/models';

@Injectable({ providedIn: 'root' })
export class TransactionService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = 'http://localhost:8080/api/transactions';

  list(assetId?: number, type?: TransactionType, portfolioId?: number): Observable<AssetTransaction[]> {
    let params = new HttpParams();
    if (assetId !== undefined) params = params.set('assetId', assetId);
    if (portfolioId !== undefined) params = params.set('portfolioId', portfolioId);
    if (type) params = params.set('type', type);
    return this.http.get<AssetTransaction[]>(this.baseUrl, { params });
  }

  get(id: number): Observable<AssetTransaction> {
    return this.http.get<AssetTransaction>(`${this.baseUrl}/${id}`);
  }

  create(transaction: AssetTransaction): Observable<AssetTransaction> {
    return this.http.post<AssetTransaction>(this.baseUrl, transaction);
  }

  update(id: number, transaction: AssetTransaction): Observable<AssetTransaction> {
    return this.http.put<AssetTransaction>(`${this.baseUrl}/${id}`, transaction);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
