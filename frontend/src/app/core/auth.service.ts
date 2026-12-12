import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, catchError, firstValueFrom, map, of, tap } from 'rxjs';

export interface Uzytkownik {
  identyfikator: string;
  imiona: string | null;
  nazwisko: string | null;
  pesel: string | null;
  dostawca: string;
}

export interface Dostawca {
  id: string;
  nazwa: string;
  adres: string;
}

export interface StanLogowania {
  uzytkownik: Uzytkownik | null;
  dostawcy: Dostawca[];
  logowanieTestowe: boolean;
}

const KLUCZ_POWROTU = 'logowanie.powrot';

/** Sesja użytkownika przechowywana po stronie serwera (ciasteczko sesji, bez tokenów w przeglądarce). */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly _stan = signal<StanLogowania | null>(null);

  readonly stan = this._stan.asReadonly();
  readonly uzytkownik = computed(() => this._stan()?.uzytkownik ?? null);
  readonly zalogowany = computed(() => this.uzytkownik() !== null);

  /** Pobiera stan sesji z serwera (wynik jest zapamiętywany). */
  odswiez(): Observable<StanLogowania> {
    return this.http.get<StanLogowania>('/api/auth/me').pipe(
      catchError(() => of<StanLogowania>({ uzytkownik: null, dostawcy: [], logowanieTestowe: false })),
      tap((s) => this._stan.set(s)),
    );
  }

  async zaladowany(): Promise<StanLogowania> {
    return this._stan() ?? firstValueFrom(this.odswiez());
  }

  /** Przekierowanie do dostawcy tożsamości (np. bank) – cała strona opuszcza aplikację. */
  zalogujPrzez(d: Dostawca, powrot: string): void {
    // serwer po zalogowaniu wraca na stronę główną – adres powrotu zapamiętujemy w przeglądarce
    sessionStorage.setItem(KLUCZ_POWROTU, powrot);
    window.location.href = d.adres;
  }

  /** Adres zapamiętany przed przekierowaniem do dostawcy (jednorazowo). */
  pobierzPowrot(): string | null {
    const p = sessionStorage.getItem(KLUCZ_POWROTU);
    sessionStorage.removeItem(KLUCZ_POWROTU);
    return p && p.startsWith('/') && !p.startsWith('//') ? p : null;
  }

  zalogujTestowo(dane: { imiona: string; nazwisko: string; pesel: string }): Observable<Uzytkownik> {
    return this.http
      .post<Uzytkownik>('/api/auth/logowanie-testowe', dane)
      .pipe(tap((u) => this._stan.update((s) => (s ? { ...s, uzytkownik: u } : s))));
  }

  /**
   * Kończy sesję w aplikacji. Zwraca adres wylogowania u dostawcy tożsamości (np. Keycloak),
   * pod który trzeba przejść, by zakończyć także sesję u dostawcy, albo null.
   */
  wyloguj(): Observable<string | null> {
    return this.http.post<{ przekierowanie?: string } | null>('/api/auth/wyloguj', null).pipe(
      map((odp) => odp?.przekierowanie ?? null),
      catchError(() => of(null)),
      tap(() => this.wyczysc()),
    );
  }

  /** Sesja wygasła albo użytkownik się wylogował. */
  wyczysc(): void {
    this._stan.update((s) => (s ? { ...s, uzytkownik: null } : s));
  }
}
