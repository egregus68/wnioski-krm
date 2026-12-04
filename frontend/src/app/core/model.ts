export interface PozycjaSlownika {
  kod: string;
  nazwa: string;
}

export interface Slowniki {
  tytuly: PozycjaSlownika[];
  typyDokumentow: PozycjaSlownika[];
  stanyCywilne: PozycjaSlownika[];
  stopniePokrewienstwa: PozycjaSlownika[];
  niezdolnosci: PozycjaSlownika[];
  rodzajeKarty: PozycjaSlownika[];
  statusy: PozycjaSlownika[];
  klauzula: string;
}

export interface Organ {
  id: number;
  nazwa: string;
  adres: string;
}

export type TytulPrzyznania =
  | 'ZOLNIERZ'
  | 'FUNKCJONARIUSZ'
  | 'STRAZAK_PSP'
  | 'STRAZAK_RATOWNIK_OSP'
  | 'WETERAN'
  | 'WETERAN_POSZKODOWANY'
  | 'EMERYT_RENCISTA'
  | 'INNY';

export type RodzajKarty = 'TRADYCYJNA' | 'ELEKTRONICZNA';

export interface DaneOsobowe {
  imiona: string;
  nazwisko: string;
  brakPesel?: boolean;
  pesel: string | null;
  typDokumentu: string | null;
  numerDokumentu: string | null;
}

export interface Adres {
  ulica: string | null;
  nrDomu: string;
  nrLokalu: string | null;
  kodPocztowy: string;
  miejscowosc: string;
  kraj: string;
}

export interface CzlonekRodziny {
  id?: number;
  dane: DaneOsobowe;
  stanCywilny: string;
  stopienPokrewienstwa: string;
  uczySiePowyzej18: boolean;
  planowanyTerminUkonczeniaNauki: string | null;
  niezdolnosc: string | null;
}

export interface WniosekRequest {
  organId: number;
  tytul: TytulPrzyznania;
  tytulOpis: string | null;
  wnioskodawca: DaneOsobowe;
  numerDokumentuUprawniajacego: string | null;
  numerEwidencyjnyPsp: string | null;
  numerLegitymacjiOsp: string | null;
  numerLegitymacjiWeterana: string | null;
  numerLegitymacjiWeteranaPoszkodowanego: string | null;
  adresKorespondencyjny: Adres;
  telefon: string | null;
  email: string | null;
  dotyczyCzlonkowRodziny: boolean;
  czlonkowieRodziny: CzlonekRodziny[];
  oswiadczenieWladzaRodzicielska: boolean | null;
  klauzulaOdpowiedzialnosci: boolean;
  rodzajKarty: RodzajKarty;
  brakUprawnieniaDoKartyElektronicznej: boolean;
}

export interface Wniosek extends Omit<WniosekRequest, 'oswiadczenieWladzaRodzicielska'> {
  id: number;
  organNazwa: string;
  organAdres: string;
  numer: string;
  dataZlozenia: string;
  potwierdzonoPrzez: string | null;
  status: string;
  oswiadczenieWladzaRodzicielska: boolean | null;
  klauzula: string | null;
}

export interface BladPola {
  pole: string;
  komunikat: string;
}

export interface OdpowiedzBledu {
  status: number;
  komunikat: string;
  bledy: BladPola[];
}
