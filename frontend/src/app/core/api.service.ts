import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, shareReplay } from 'rxjs';
import { Organ, Slowniki, Wniosek, WniosekRequest } from './model';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);
  private readonly slowniki$ = this.http.get<Slowniki>('/api/slowniki').pipe(shareReplay(1));

  slowniki(): Observable<Slowniki> {
    return this.slowniki$;
  }

  organy(): Observable<Organ[]> {
    return this.http.get<Organ[]>('/api/organy');
  }

  zloz(wniosek: WniosekRequest): Observable<Wniosek> {
    return this.http.post<Wniosek>('/api/wnioski', wniosek);
  }

  lista(): Observable<Wniosek[]> {
    return this.http.get<Wniosek[]>('/api/wnioski');
  }

  pobierz(id: number): Observable<Wniosek> {
    return this.http.get<Wniosek>(`/api/wnioski/${id}`);
  }
}
