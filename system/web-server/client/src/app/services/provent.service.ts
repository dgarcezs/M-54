import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CashProvent } from '../models/models';

@Injectable({ providedIn: 'root' })
export class ProventService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = 'http://localhost:8080/api/provents';

  list(portfolioId?: number): Observable<CashProvent[]> {
    const params = portfolioId !== undefined ? new HttpParams().set('portfolioId', portfolioId) : undefined;
    return this.http.get<CashProvent[]>(this.baseUrl, { params });
  }

  create(provent: CashProvent): Observable<CashProvent> {
    return this.http.post<CashProvent>(this.baseUrl, provent);
  }

  update(id: number, provent: CashProvent): Observable<CashProvent> {
    return this.http.put<CashProvent>(`${this.baseUrl}/${id}`, provent);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
