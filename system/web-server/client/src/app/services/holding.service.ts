import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Holding } from '../models/models';

@Injectable({ providedIn: 'root' })
export class HoldingService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = 'http://localhost:8080/api/holdings';

  list(): Observable<Holding[]> {
    return this.http.get<Holding[]>(this.baseUrl);
  }

  get(assetId: number): Observable<Holding> {
    return this.http.get<Holding>(`${this.baseUrl}/${assetId}`);
  }

  recalculate(): Observable<Holding[]> {
    return this.http.post<Holding[]>(`${this.baseUrl}/recalculate`, {});
  }
}
