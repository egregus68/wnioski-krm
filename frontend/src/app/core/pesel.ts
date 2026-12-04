import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';

const WAGI = [1, 3, 7, 9, 1, 3, 7, 9, 1, 3];

/** Data urodzenia zakodowana w numerze PESEL lub null, gdy numer jest niepoprawny. */
export function dataUrodzeniaZPesel(pesel: string | null | undefined): Date | null {
  if (!pesel || !/^\d{11}$/.test(pesel)) return null;
  const rr = +pesel.slice(0, 2);
  const mm = +pesel.slice(2, 4);
  const dd = +pesel.slice(4, 6);
  const stulecie = [1900, 2000, 2100, 2200, 1800][Math.floor(mm / 20)];
  const miesiac = mm % 20;
  const d = new Date(stulecie + rr, miesiac - 1, dd);
  return d.getFullYear() === stulecie + rr && d.getMonth() === miesiac - 1 && d.getDate() === dd ? d : null;
}

export function poprawnyPesel(pesel: string): boolean {
  if (!/^\d{11}$/.test(pesel)) return false;
  const suma = WAGI.reduce((acc, w, i) => acc + w * +pesel[i], 0);
  return (10 - (suma % 10)) % 10 === +pesel[10] && dataUrodzeniaZPesel(pesel) !== null;
}

export function wiek(dataUrodzenia: Date, dzis = new Date()): number {
  let lata = dzis.getFullYear() - dataUrodzenia.getFullYear();
  const m = dzis.getMonth() - dataUrodzenia.getMonth();
  if (m < 0 || (m === 0 && dzis.getDate() < dataUrodzenia.getDate())) lata--;
  return lata;
}

export const peselValidator: ValidatorFn = (c: AbstractControl): ValidationErrors | null => {
  const v = (c.value ?? '').toString().trim();
  return !v || poprawnyPesel(v) ? null : { pesel: true };
};
