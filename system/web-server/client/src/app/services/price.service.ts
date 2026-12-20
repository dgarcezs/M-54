import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AssetPrice } from '../models/models';

@Injectable({ providedIn: 'root' })
export class PriceService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = 'http://localhost:8080/api/prices';

  list(assetId?: number): Observable<AssetPrice[]> {
    const params = assetId !== undefined ? new HttpParams().set('assetId', assetId) : undefined;
    return this.http.get<AssetPrice[]>(this.baseUrl, { params });
  }

  create(price: AssetPrice): Observable<AssetPrice> {
    return this.http.post<AssetPrice>(this.baseUrl, price);
  }

  update(id: number, price: AssetPrice): Observable<AssetPrice> {
    return this.http.put<AssetPrice>(`${this.baseUrl}/${id}`, price);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }

  importQuotes(date?: string): Observable<{ imported: number; skipped: number; errors: string[] }> {
    const params = date ? new HttpParams().set('date', date) : undefined;
    return this.http.post<{ imported: number; skipped: number; errors: string[] }>(`${this.baseUrl}/import`, {}, { params });
  }
}
