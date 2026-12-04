import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { catchError, map, of } from 'rxjs';
import { ApiService } from '../core/api.service';
import { NazwaPipe } from '../core/nazwa.pipe';
import { Wniosek } from '../core/model';

@Component({
  selector: 'app-wnioski-lista',
  imports: [RouterLink, DatePipe, NazwaPipe],
  template: `
    <h1>Złożone wnioski</h1>
    @if (wnioski(); as stan) {
      @if (stan.blad) {
        <div class="alert alert-error">Nie udało się pobrać listy wniosków.</div>
      } @else if (stan.dane.length === 0) {
        <div class="card">
          <p>Nie złożono jeszcze żadnego wniosku.</p>
          <a class="btn btn-primary" routerLink="/wniosek">Złóż wniosek</a>
        </div>
      } @else {
        <div class="card table-wrap">
          <table class="data">
            <thead>
              <tr>
                <th>Numer</th>
                <th>Data złożenia</th>
                <th>Wnioskodawca</th>
                <th>Tytuł</th>
                <th>Karta</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              @for (w of stan.dane; track w.id) {
                <tr>
                  <td><a [routerLink]="['/wnioski', w.id]">{{ w.numer }}</a></td>
                  <td>{{ w.dataZlozenia | date: 'dd.MM.yyyy HH:mm' }}</td>
                  <td>
                    {{ w.wnioskodawca.imiona }} {{ w.wnioskodawca.nazwisko }}
                    @if (w.czlonkowieRodziny.length) {
                      <br /><small class="muted">+ członkowie rodziny: {{ w.czlonkowieRodziny.length }}</small>
                    }
                  </td>
                  <td>{{ w.tytul | nazwa: slowniki()?.tytuly }}</td>
                  <td>{{ w.rodzajKarty | nazwa: slowniki()?.rodzajeKarty }}</td>
                  <td><span class="badge">{{ w.status | nazwa: slowniki()?.statusy }}</span></td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      }
    } @else {
      <p class="muted">Ładowanie…</p>
    }
  `,
  styles: `
    .table-wrap {
      overflow-x: auto;
    }
  `,
})
export class WnioskiLista {
  private readonly api = inject(ApiService);
  readonly slowniki = toSignal(this.api.slowniki().pipe(catchError(() => of(undefined))));
  readonly wnioski = toSignal(
    this.api.lista().pipe(
      map((dane) => ({ dane, blad: false })),
      catchError(() => of({ dane: [] as Wniosek[], blad: true })),
    ),
  );
}
