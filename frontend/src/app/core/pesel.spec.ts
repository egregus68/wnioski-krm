import { FormControl } from '@angular/forms';
import { dataUrodzeniaZPesel, peselValidator, poprawnyPesel } from './pesel';

describe('PESEL', () => {
  it('akceptuje poprawne numery', () => {
    expect(poprawnyPesel('44051401359')).toBe(true);
    expect(poprawnyPesel('08231501239')).toBe(true);
  });

  it('odrzuca błędną sumę kontrolną i format', () => {
    expect(poprawnyPesel('44051401358')).toBe(false);
    expect(poprawnyPesel('123')).toBe(false);
  });

  it('odczytuje datę urodzenia z XXI wieku', () => {
    expect(dataUrodzeniaZPesel('08231501239')?.toISOString().slice(0, 10)).toBe(
      new Date(2008, 2, 15).toISOString().slice(0, 10),
    );
  });

  it('validator przepuszcza wartość pustą', () => {
    expect(peselValidator(new FormControl(''))).toBeNull();
    expect(peselValidator(new FormControl('11111111111'))).toEqual({ pesel: true });
  });
});
