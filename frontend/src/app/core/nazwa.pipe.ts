import { Pipe, PipeTransform } from '@angular/core';
import { PozycjaSlownika } from './model';

/** Zamienia kod słownikowy na czytelną nazwę: {{ kod | nazwa: slownik }} */
@Pipe({ name: 'nazwa' })
export class NazwaPipe implements PipeTransform {
  transform(kod: string | null | undefined, slownik: PozycjaSlownika[] | undefined): string {
    if (!kod) return '—';
    return slownik?.find((p) => p.kod === kod)?.nazwa ?? kod;
  }
}
