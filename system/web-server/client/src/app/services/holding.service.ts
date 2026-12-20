import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Holding } from '../models/models';

@Injectable({ providedIn: 'root' })
export class HoldingService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = 'http://localhost:8080/api/holdings';

  list(portfolioId?: number): Observable<Holding[]> {
    const params = portfolioId !== undefined ? new HttpParams().set('portfolioId', portfolioId) : undefined;
    return this.http.get<Holding[]>(this.baseUrl, { params });
  }
}
