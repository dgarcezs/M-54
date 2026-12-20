import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AuxType } from '../models/models';

@Injectable({ providedIn: 'root' })
export class ProventTypeService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = 'http://localhost:8080/api/provent-types';

  list(): Observable<AuxType[]> {
    return this.http.get<AuxType[]>(this.baseUrl);
  }

  create(type: AuxType): Observable<AuxType> {
    return this.http.post<AuxType>(this.baseUrl, type);
  }

  update(id: number, type: AuxType): Observable<AuxType> {
    return this.http.put<AuxType>(`${this.baseUrl}/${id}`, type);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
