import { Component, inject, input } from '@angular/core';
import { rxResource, toSignal } from '@angular/core/rxjs-interop';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { catchError, of } from 'rxjs';
import { ApiService } from '../core/api.service';
import { NazwaPipe } from '../core/nazwa.pipe';
import { Adres, DaneOsobowe } from '../core/model';

@Component({
  selector: 'app-wniosek-szczegoly',
  imports: [RouterLink, DatePipe, NazwaPipe],
  templateUrl: './wniosek-szczegoly.html',
  styles: `
    .head {
      display: flex;
      justify-content: space-between;
      align-items: flex-end;
      gap: 1rem;
      flex-wrap: wrap;
    }
    h2 {
      font-size: 1.05rem;
      margin: 0 0 0.75rem;
      color: var(--c-primary);
    }
    h3 {
      font-size: 1rem;
      margin: 1rem 0 0.5rem;
    }
    .oswiadczenie {
      margin: 0.5rem 0;
    }
  `,
})
export class WniosekSzczegoly {
  private readonly api = inject(ApiService);
  readonly id = input.required<string>();
  readonly s = toSignal(this.api.slowniki().pipe(catchError(() => of(undefined))));
  readonly wniosek = rxResource({
    params: () => +this.id(),
    stream: ({ params }) => this.api.pobierz(params),
  });

  tozsamosc(d: DaneOsobowe): string {
    if (d.pesel) return `PESEL ${d.pesel}`;
    const typ = this.s()?.typyDokumentow.find((t) => t.kod === d.typDokumentu)?.nazwa ?? d.typDokumentu;
    return `${typ} nr ${d.numerDokumentu}`;
  }

  adres(a: Adres): string {
    const ulica = [a.ulica, a.nrDomu].filter(Boolean).join(' ') + (a.nrLokalu ? `/${a.nrLokalu}` : '');
    return `${ulica}, ${a.kodPocztowy} ${a.miejscowosc}, ${a.kraj}`;
  }

  drukuj(): void {
    window.print();
  }
}
