import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Asset, AssetType } from '../models/models';

@Injectable({ providedIn: 'root' })
export class AssetService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = 'http://localhost:8080/api/assets';

  list(type?: AssetType): Observable<Asset[]> {
    const params = type ? new HttpParams().set('type', type) : undefined;
    return this.http.get<Asset[]>(this.baseUrl, { params });
  }

  get(id: number): Observable<Asset> {
    return this.http.get<Asset>(`${this.baseUrl}/${id}`);
  }

  create(asset: Asset): Observable<Asset> {
    return this.http.post<Asset>(this.baseUrl, asset);
  }

  update(id: number, asset: Asset): Observable<Asset> {
    return this.http.put<Asset>(`${this.baseUrl}/${id}`, asset);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
