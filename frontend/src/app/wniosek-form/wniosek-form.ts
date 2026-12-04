import { Component, DestroyRef, ElementRef, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed, toSignal } from '@angular/core/rxjs-interop';
import { HttpErrorResponse } from '@angular/common/http';
import {
  AbstractControl,
  FormArray,
  FormBuilder,
  FormGroup,
  ReactiveFormsModule,
  ValidationErrors,
  Validators,
} from '@angular/forms';
import { NgTemplateOutlet } from '@angular/common';
import { RouterLink } from '@angular/router';
import { catchError, of } from 'rxjs';
import { ApiService } from '../core/api.service';
import { AuthService } from '../core/auth.service';
import { BladPola, OdpowiedzBledu, Organ, TytulPrzyznania, Wniosek, WniosekRequest } from '../core/model';
import { dataUrodzeniaZPesel, peselValidator, wiek } from '../core/pesel';

/** Tytuły, dla których wymagany jest szczególny numer dokumentu (ust. 5 pkt 6 lit. a–d). */
const NUMERY_SZCZEGOLNE: Partial<Record<TytulPrzyznania, { pole: string; etykieta: string }>> = {
  STRAZAK_PSP: { pole: 'numerEwidencyjnyPsp', etykieta: 'Numer ewidencyjny strażaka Państwowej Straży Pożarnej' },
  STRAZAK_RATOWNIK_OSP: {
    pole: 'numerLegitymacjiOsp',
    etykieta: 'Numer legitymacji strażaka ratownika OSP (art. 29 ust. 1 ustawy o ochotniczych strażach pożarnych)',
  },
  WETERAN: { pole: 'numerLegitymacjiWeterana', etykieta: 'Numer legitymacji weterana' },
  WETERAN_POSZKODOWANY: {
    pole: 'numerLegitymacjiWeteranaPoszkodowanego',
    etykieta: 'Numer legitymacji weterana poszkodowanego',
  },
};

const POLA_NUMEROW = Object.values(NUMERY_SZCZEGOLNE).map((n) => n!.pole);

function dataPrzyszla(c: AbstractControl): ValidationErrors | null {
  if (!c.value) return null;
  const dzis = new Date().toISOString().slice(0, 10);
  return c.value > dzis ? null : { dataPrzyszla: true };
}

/** Włącza (pokazuje i waliduje) albo wyłącza (ukrywa, pomija przy walidacji) kontrolkę. */
function przelacz(c: AbstractControl, aktywna: boolean): void {
  if (aktywna && c.disabled) c.enable({ emitEvent: false });
  if (!aktywna && c.enabled) {
    c.reset(undefined, { emitEvent: false });
    c.disable({ emitEvent: false });
  }
}

@Component({
  selector: 'app-wniosek-form',
  imports: [ReactiveFormsModule, RouterLink, NgTemplateOutlet],
  templateUrl: './wniosek-form.html',
  styleUrl: './wniosek-form.scss',
})
export class WniosekForm {
  private readonly fb = inject(FormBuilder).nonNullable;
  private readonly api = inject(ApiService);
  private readonly auth = inject(AuthService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly host = inject(ElementRef<HTMLElement>);

  readonly slowniki = toSignal(this.api.slowniki().pipe(catchError(() => of(null))), { initialValue: undefined });

  readonly organy = toSignal(this.api.organy().pipe(catchError(() => of(null))), { initialValue: undefined });

  readonly wyslano = signal(false);
  readonly wysylanie = signal(false);
  readonly zlozony = signal<Wniosek | null>(null);
  readonly bladOgolny = signal<string | null>(null);
  readonly bledyNiezmapowane = signal<BladPola[]>([]);
  readonly saDzieci = signal(false);

  readonly form = this.fb.group({
    organId: [null as number | null, Validators.required],
    tytul: ['' as TytulPrzyznania | '', Validators.required],
    tytulOpis: [{ value: '', disabled: true }, [Validators.required, Validators.maxLength(255)]],
    wnioskodawca: this.osobaGroup(),
    numerDokumentuUprawniajacego: ['', Validators.maxLength(50)],
    numerEwidencyjnyPsp: [{ value: '', disabled: true }, [Validators.required, Validators.maxLength(50)]],
    numerLegitymacjiOsp: [{ value: '', disabled: true }, [Validators.required, Validators.maxLength(50)]],
    numerLegitymacjiWeterana: [{ value: '', disabled: true }, [Validators.required, Validators.maxLength(50)]],
    numerLegitymacjiWeteranaPoszkodowanego: [
      { value: '', disabled: true },
      [Validators.required, Validators.maxLength(50)],
    ],
    adresKorespondencyjny: this.fb.group({
      ulica: ['', Validators.maxLength(150)],
      nrDomu: ['', [Validators.required, Validators.maxLength(20)]],
      nrLokalu: ['', Validators.maxLength(20)],
      kodPocztowy: ['', [Validators.required, Validators.maxLength(20)]],
      miejscowosc: ['', [Validators.required, Validators.maxLength(100)]],
      kraj: ['Polska', [Validators.required, Validators.maxLength(60)]],
    }),
    telefon: ['', Validators.pattern(/^\+?[0-9 ()-]{9,20}$/)],
    email: ['', [Validators.email, Validators.maxLength(150)]],
    dotyczyCzlonkowRodziny: [false],
    czlonkowieRodziny: this.fb.array<FormGroup>([]),
    oswiadczenieWladzaRodzicielska: [{ value: false, disabled: true }, Validators.requiredTrue],
    klauzulaOdpowiedzialnosci: [{ value: false, disabled: true }, Validators.requiredTrue],
    rodzajKarty: ['TRADYCYJNA' as 'TRADYCYJNA' | 'ELEKTRONICZNA', Validators.required],
    brakUprawnieniaDoKartyElektronicznej: [false],
  });

  private readonly organId = toSignal(this.form.controls.organId.valueChanges, { initialValue: null });
  /** Organ wybrany z listy – jego adres jest pokazywany pod polem wyboru. */
  readonly wybranyOrgan = computed<Organ | null>(
    () => this.organy()?.find((o) => o.id === this.organId()) ?? null,
  );

  readonly tytul = toSignal(this.form.controls.tytul.valueChanges, { initialValue: '' as TytulPrzyznania | '' });
  readonly numerSzczegolny = computed(() => {
    const t = this.tytul();
    return t ? (NUMERY_SZCZEGOLNE[t] ?? null) : null;
  });

  constructor() {
    const c = this.form.controls;
    this.wypelnijZTozsamosci();

    c.tytul.valueChanges.pipe(takeUntilDestroyed()).subscribe((t) => {
      przelacz(c.tytulOpis, t === 'INNY');
      const wymagane = t ? NUMERY_SZCZEGOLNE[t]?.pole : undefined;
      for (const pole of POLA_NUMEROW) przelacz(this.form.get(pole)!, pole === wymagane);
    });

    c.dotyczyCzlonkowRodziny.valueChanges.pipe(takeUntilDestroyed()).subscribe((tak) => {
      if (tak && this.czlonkowie.length === 0) this.dodajCzlonka();
      if (!tak) this.czlonkowie.clear();
      this.aktualizujOswiadczenia();
    });

    c.czlonkowieRodziny.valueChanges.pipe(takeUntilDestroyed()).subscribe(() => this.aktualizujOswiadczenia());

    // komunikat o błędach znika, gdy formularz zostanie poprawiony
    this.form.statusChanges.pipe(takeUntilDestroyed()).subscribe((status) => {
      if (status === 'VALID' && !this.wysylanie()) this.bladOgolny.set(null);
    });

    // ust. 8 – brak uprawnienia do karty elektronicznej => wyłącznie karta tradycyjna
    c.brakUprawnieniaDoKartyElektronicznej.valueChanges.pipe(takeUntilDestroyed()).subscribe((brak) => {
      if (brak) c.rodzajKarty.setValue('TRADYCYJNA');
    });
  }

  /** Czy dane wnioskodawcy pochodzą od dostawcy tożsamości (bank). */
  readonly tozsamoscPotwierdzona = computed(() => !!this.auth.uzytkownik()?.pesel);

  /**
   * Imiona, nazwisko i PESEL potwierdzone przy logowaniu wypełniają dane wnioskodawcy i są zablokowane
   * (serwer i tak wymaga zgodności PESEL z tożsamością).
   */
  private wypelnijZTozsamosci(): void {
    const u = this.auth.uzytkownik();
    if (!u) return;
    const w = this.form.controls.wnioskodawca;
    const ustaw = (pole: string, wartosc: string | boolean | null) => {
      if (wartosc === null) return;
      const c = w.get(pole)!;
      c.setValue(wartosc);
      c.disable({ emitEvent: false });
    };
    ustaw('imiona', u.imiona);
    ustaw('nazwisko', u.nazwisko);
    if (u.pesel) {
      ustaw('brakPesel', false);
      ustaw('pesel', u.pesel);
    }
  }

  get czlonkowie(): FormArray<FormGroup> {
    return this.form.controls.czlonkowieRodziny;
  }

  private osobaGroup(): FormGroup {
    const g = this.fb.group({
      imiona: ['', [Validators.required, Validators.maxLength(100)]],
      nazwisko: ['', [Validators.required, Validators.maxLength(100)]],
      brakPesel: [false],
      pesel: ['', [Validators.required, peselValidator]],
      typDokumentu: [{ value: '', disabled: true }, Validators.required],
      numerDokumentu: [{ value: '', disabled: true }, [Validators.required, Validators.maxLength(50)]],
    });
    g.controls.brakPesel.valueChanges.pipe(takeUntilDestroyed(this.destroyRef)).subscribe((brak) => {
      przelacz(g.controls.pesel, !brak);
      przelacz(g.controls.typDokumentu, brak);
      przelacz(g.controls.numerDokumentu, brak);
    });
    return g;
  }

  private czlonekGroup(): FormGroup {
    const g = this.fb.group({
      dane: this.osobaGroup(),
      stanCywilny: ['', Validators.required],
      stopienPokrewienstwa: ['', Validators.required],
      uczySiePowyzej18: [{ value: false, disabled: true }],
      planowanyTerminUkonczeniaNauki: [{ value: '', disabled: true }, [Validators.required, dataPrzyszla]],
      niezdolnosc: [{ value: '', disabled: true }],
    });
    const c = g.controls;
    c.stopienPokrewienstwa.valueChanges.pipe(takeUntilDestroyed(this.destroyRef)).subscribe((s) => {
      const dziecko = s === 'DZIECKO';
      przelacz(c.uczySiePowyzej18, dziecko);
      przelacz(c.niezdolnosc, dziecko);
      przelacz(c.planowanyTerminUkonczeniaNauki, dziecko && c.uczySiePowyzej18.value);
    });
    c.uczySiePowyzej18.valueChanges.pipe(takeUntilDestroyed(this.destroyRef)).subscribe((uczy) => {
      przelacz(c.planowanyTerminUkonczeniaNauki, !!uczy);
    });
    return g;
  }

  dodajCzlonka(): void {
    this.czlonkowie.push(this.czlonekGroup());
  }

  usunCzlonka(i: number): void {
    this.czlonkowie.removeAt(i);
    if (this.czlonkowie.length === 0) this.form.controls.dotyczyCzlonkowRodziny.setValue(false);
  }

  /** Oświadczenia z ust. 6 pkt 5 i klauzula z ust. 7 – gdy wnioskiem objęte są dzieci. */
  private aktualizujOswiadczenia(): void {
    const dzieci =
      this.form.controls.dotyczyCzlonkowRodziny.value &&
      this.czlonkowie.controls.some((g) => g.get('stopienPokrewienstwa')?.value === 'DZIECKO');
    this.saDzieci.set(dzieci);
    przelacz(this.form.controls.oswiadczenieWladzaRodzicielska, dzieci);
    przelacz(this.form.controls.klauzulaOdpowiedzialnosci, dzieci);
  }

  /** Wiek wyliczony z numeru PESEL (podpowiedź dla członków rodziny). */
  wiekZPesel(pesel: string | null | undefined): number | null {
    const d = dataUrodzeniaZPesel(pesel);
    return d ? wiek(d) : null;
  }

  blad(c: AbstractControl | null): string | null {
    if (!c || c.disabled || !c.errors || !(c.touched || this.wyslano())) return null;
    const e = c.errors;
    if (e['server']) return e['server'];
    if (e['required']) return c.value === false ? 'Wymagane potwierdzenie' : 'Pole jest wymagane';
    if (e['pesel']) return 'Nieprawidłowy numer PESEL (sprawdź cyfry i sumę kontrolną)';
    if (e['email']) return 'Nieprawidłowy adres e-mail';
    if (e['pattern']) return 'Nieprawidłowy format';
    if (e['maxlength']) return `Maksymalnie ${e['maxlength'].requiredLength} znaków`;
    if (e['dataPrzyszla']) return 'Data musi być datą przyszłą';
    return 'Nieprawidłowa wartość';
  }

  zloz(): void {
    this.wyslano.set(true);
    this.bladOgolny.set(null);
    this.bledyNiezmapowane.set([]);
    this.form.markAllAsTouched();
    if (this.form.invalid) {
      this.bladOgolny.set('Formularz zawiera błędy. Popraw zaznaczone pola.');
      this.przewinDoBledu();
      return;
    }
    this.wysylanie.set(true);
    this.api.zloz(this.doWyslania()).subscribe({
      next: (w) => {
        this.wysylanie.set(false);
        this.zlozony.set(w);
        window.scrollTo({ top: 0, behavior: 'smooth' });
      },
      error: (err: HttpErrorResponse) => {
        this.wysylanie.set(false);
        this.obsluzBladSerwera(err);
      },
    });
  }

  nowyWniosek(): void {
    this.zlozony.set(null);
    this.wyslano.set(false);
    this.czlonkowie.clear();
    this.form.reset();
    this.wypelnijZTozsamosci();
    window.scrollTo({ top: 0 });
  }

  private doWyslania(): WniosekRequest {
    const v = this.form.getRawValue();
    const puste = (s: string | null | undefined) => (s && s.trim() ? s.trim() : null);
    const osoba = (o: any) => ({
      imiona: o.imiona,
      nazwisko: o.nazwisko,
      brakPesel: !!o.brakPesel,
      pesel: o.brakPesel ? null : puste(o.pesel),
      typDokumentu: o.brakPesel ? o.typDokumentu || null : null,
      numerDokumentu: o.brakPesel ? puste(o.numerDokumentu) : null,
    });
    return {
      organId: v.organId!,
      tytul: v.tytul as TytulPrzyznania,
      tytulOpis: puste(v.tytulOpis),
      wnioskodawca: osoba(v.wnioskodawca),
      numerDokumentuUprawniajacego: puste(v.numerDokumentuUprawniajacego),
      numerEwidencyjnyPsp: puste(v.numerEwidencyjnyPsp),
      numerLegitymacjiOsp: puste(v.numerLegitymacjiOsp),
      numerLegitymacjiWeterana: puste(v.numerLegitymacjiWeterana),
      numerLegitymacjiWeteranaPoszkodowanego: puste(v.numerLegitymacjiWeteranaPoszkodowanego),
      adresKorespondencyjny: {
        ...v.adresKorespondencyjny,
        ulica: puste(v.adresKorespondencyjny.ulica),
        nrLokalu: puste(v.adresKorespondencyjny.nrLokalu),
      },
      telefon: puste(v.telefon),
      email: puste(v.email),
      dotyczyCzlonkowRodziny: v.dotyczyCzlonkowRodziny,
      czlonkowieRodziny: v.czlonkowieRodziny.map((c: any) => {
        const dziecko = c.stopienPokrewienstwa === 'DZIECKO';
        return {
          dane: osoba(c.dane),
          stanCywilny: c.stanCywilny,
          stopienPokrewienstwa: c.stopienPokrewienstwa,
          uczySiePowyzej18: dziecko && !!c.uczySiePowyzej18,
          planowanyTerminUkonczeniaNauki: dziecko && c.uczySiePowyzej18 ? c.planowanyTerminUkonczeniaNauki : null,
          niezdolnosc: dziecko ? c.niezdolnosc || null : null,
        };
      }),
      oswiadczenieWladzaRodzicielska: this.saDzieci() ? v.oswiadczenieWladzaRodzicielska : null,
      klauzulaOdpowiedzialnosci: this.saDzieci() && v.klauzulaOdpowiedzialnosci,
      rodzajKarty: v.rodzajKarty,
      brakUprawnieniaDoKartyElektronicznej: v.brakUprawnieniaDoKartyElektronicznej,
    };
  }

  private obsluzBladSerwera(err: HttpErrorResponse): void {
    const body = err.error as OdpowiedzBledu | null;
    if (err.status === 400 && body?.bledy) {
      const niezmapowane: BladPola[] = [];
      for (const b of body.bledy) {
        const sciezka = b.pole
          .split(/[.[\]]/)
          .filter(Boolean)
          .map((s) => (/^\d+$/.test(s) ? +s : s));
        const c = this.form.get(sciezka);
        if (c && c.enabled) {
          c.setErrors({ ...(c.errors ?? {}), server: b.komunikat });
          c.markAsTouched();
        } else {
          niezmapowane.push(b);
        }
      }
      this.bledyNiezmapowane.set(niezmapowane);
      this.bladOgolny.set(body.komunikat ?? 'Wniosek zawiera błędy.');
      this.przewinDoBledu();
    } else if (err.status === 0) {
      this.bladOgolny.set('Brak połączenia z serwerem. Spróbuj ponownie później.');
    } else {
      this.bladOgolny.set(body?.komunikat ?? `Wystąpił błąd serwera (${err.status}).`);
    }
  }

  private przewinDoBledu(): void {
    setTimeout(() => {
      const el = this.host.nativeElement.querySelector('.ng-invalid:not(form):not(fieldset):not([formgroupname]):not([formarrayname])') as HTMLElement | null;
      (el ?? this.host.nativeElement.querySelector('.alert'))?.scrollIntoView({ behavior: 'smooth', block: 'center' });
      el?.focus?.({ preventScroll: true });
    });
  }
}
