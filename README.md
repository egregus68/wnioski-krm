# Wnioski o przyznanie Karty

Aplikacja do składania wniosków o przyznanie Karty, zgodnie z ust. 5–8 przepisów:

- **frontend/** – Angular 22 (komponenty standalone, formularze reaktywne, sygnały)
- **backend/** – Spring Boot 4.1 (Java 21, Spring MVC, Bean Validation, Spring Data JPA, H2)

## Uruchomienie (tryb deweloperski)

Wymagania: JDK 21+, Maven 3.9+, Node.js 22+.

```bash
cd backend && mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

Profil `dev` włącza **logowanie testowe** (imię, nazwisko i PESEL wpisywane ręcznie) zamiast logowania przez bank.

```bash
cd frontend && npm install && npm start
```

Aplikacja: http://localhost:4200 (żądania `/api` są przekierowywane na `localhost:8080` przez `proxy.conf.json`).
Konsola bazy H2: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:file:./data/karta-wnioski`, użytkownik `sa`).

## Testy

```bash
cd backend && mvn test
```

```bash
cd frontend && npx ng test --watch=false
```

## Logowanie przez bank (OpenID Connect)

Wniosek może złożyć tylko zalogowana osoba. Tożsamość potwierdza dostawca zgodny z OpenID Connect,
np. operator usługi „zaloguj się przez swój bank”. Backend działa jako klient OIDC i trzyma sesję po stronie serwera
(wzorzec BFF): przeglądarka dostaje tylko ciasteczko sesji, bez tokenów. Żądania modyfikujące chroni token CSRF.

- Imiona, nazwisko i PESEL z tokenu ID wypełniają dane wnioskodawcy i są zablokowane do edycji.
  Serwer odrzuca wniosek, w którym PESEL wnioskodawcy różni się od potwierdzonego.
- Każdy widzi wyłącznie własne wnioski (lista „Moje wnioski”). Cudzy wniosek zwraca 404.
- Atrybut z PESEL-em, który nie jest poprawnym numerem PESEL, jest pomijany.

### Symulacja logowania przez bank: lokalny Keycloak

Repozytorium zawiera gotowy Keycloak (`docker-compose.yml` i `keycloak/realm-karta.json`), który udaje dostawcę
tożsamości. Pozwala przejść całą ścieżkę: przycisk „Zaloguj się przez swój bank”, strona logowania dostawcy,
powrót z imieniem, nazwiskiem i PESEL-em, wylogowanie także u dostawcy.

```bash
docker compose up -d
```

```bash
cd backend && mvn spring-boot:run -Dspring-boot.run.profiles=keycloak
```

```bash
cd frontend && npm start
```

Backend trzeba uruchomić dopiero po starcie Keycloaka, bo przy starcie pobiera jego konfigurację.
Profil `keycloak` włącza profil `oidc` z ustawieniami z `application-keycloak.yml`. Można dodać `dev`
(`-Dspring-boot.run.profiles=keycloak,dev`), żeby mieć na stronie logowania oba sposoby.

Testowi użytkownicy (hasło dla wszystkich: `test`):

| Login | Imię i nazwisko | PESEL |
|---|---|---|
| `jan.kowalski` | Jan Kowalski | 44051401359 |
| `anna.nowak` | Anna Nowak | 05312012343 |
| `piotr.wisniewski` | Piotr Wiśniewski | 78122405678 |
| `maria.wojcik` | Maria Wójcik | 92030511120 |
| `tomasz.bezpesel` | Tomasz Zieliński | brak (dostawca nie przekazuje PESEL-u, wnioskodawca wpisuje go sam) |

Konsola administracyjna: http://localhost:8180 (`admin` / `admin`). Tam dodasz kolejnych użytkowników
(atrybut `pesel` jest w zakładce *Attributes*). Realm wczytuje się z pliku przy każdym starcie kontenera,
więc zmiany z konsoli giną po restarcie. Trwałe zmiany wprowadzaj w `keycloak/realm-karta.json`.

To symulacja ogólnego dostawcy OpenID Connect, a nie Profilu Zaufanego ani Węzła Krajowego (login.gov.pl),
który działa na SAML 2.0. Strona logowania jest celowo neutralna i oznaczona jako testowa.
Sekret klienta i hasła w tych plikach są wyłącznie deweloperskie.

### Prawdziwy dostawca

Uruchomienie z prawdziwym dostawcą (profil `oidc`, dane ze zmiennych środowiskowych):

```bash
export OIDC_ISSUER_URI=https://dostawca.example/  OIDC_CLIENT_ID=...  OIDC_CLIENT_SECRET=...
```

```bash
cd backend && mvn spring-boot:run -Dspring-boot.run.profiles=oidc
```

U dostawcy zarejestruj adres zwrotny `https://<adres-aplikacji>/login/oauth2/code/bank`
(lokalnie: `http://localhost:4200/login/oauth2/code/bank`, przez proxy Angulara)
oraz adres po wylogowaniu `https://<adres-aplikacji>/logowanie`.
Nazwy atrybutów zależą od dostawcy. Ustawia się je w `app.auth.claim-pesel`, `claim-imiona` i `claim-nazwisko`
(domyślnie `pesel`, `given_name`, `family_name`). Opcjonalnie: `OIDC_SCOPES` (zakresy dające dostęp do PESEL-u),
`OIDC_NAZWA` (napis na przycisku). Na produkcji ustaw `app.auth.adres-po-zalogowaniu` na adres aplikacji.

| Ścieżka | Opis |
|---|---|
| `GET /api/auth/me` | zalogowana osoba (albo `null`), dostępni dostawcy, czy działa logowanie testowe |
| `GET /oauth2/authorization/bank` | rozpoczęcie logowania u dostawcy |
| `POST /api/auth/logowanie-testowe` | logowanie testowe (tylko `app.auth.logowanie-testowe=true`) |
| `POST /api/auth/wyloguj` | zakończenie sesji; 200 z `przekierowanie` (adres wylogowania u dostawcy) albo 204 |

## API

| Metoda | Ścieżka             | Opis                                                      |
|--------|---------------------|-----------------------------------------------------------|
| GET    | `/api/organy`       | aktywne organy właściwe do przyznania Karty (lista wyboru) |
| GET    | `/api/slowniki`     | słowniki formularza (tytuły, stany cywilne, …) i klauzula |
| POST   | `/api/wnioski`      | złożenie wniosku (wymaga logowania; 201 albo 400 z listą `bledy[pole, komunikat]`) |
| GET    | `/api/wnioski`      | wnioski zalogowanej osoby (wymaga logowania)              |
| GET    | `/api/wnioski/{id}` | szczegóły własnego wniosku (wymaga logowania)             |

## Odwzorowanie przepisów

| Przepis | Formularz / reguła |
|---|---|
| ust. 5 pkt 1–2 | Organ wybierany z listy (`organId`). Serwer kopiuje do wniosku jego nazwę i adres z chwili złożenia |
| ust. 5 pkt 3 | tytuł przyznania Karty (słownik `TytulPrzyznania`; „Inny” wymaga opisu) |
| ust. 5 pkt 4–5 | imiona, nazwisko, PESEL (suma kontrolna i data) albo, gdy nie nadano PESEL, rodzaj i numer dokumentu tożsamości |
| ust. 5 pkt 6 | numer dokumentu uprawniającego (opcjonalny); lit. a–d: numer ewidencyjny PSP, legitymacja OSP, legitymacja weterana albo weterana poszkodowanego, wymagane zależnie od tytułu |
| ust. 5 pkt 7–9 | adres do korespondencji (wymagany), telefon i e-mail (opcjonalne) |
| ust. 6 pkt 1–4 | członkowie rodziny (do 20): dane, PESEL albo dokument, stan cywilny, stopień pokrewieństwa |
| ust. 6 pkt 5 | oświadczenie o władzy rodzicielskiej, wymagane, gdy wnioskiem objęto dziecko |
| ust. 6 pkt 6 | dziecko powyżej 18 lat uczące się: planowany termin ukończenia nauki (data przyszła) |
| ust. 6 pkt 7 | oświadczenie o całkowitej niezdolności do pracy lub niezdolności do samodzielnej egzystencji (dla dziecka) |
| ust. 7 | klauzula „Jestem świadomy odpowiedzialności karnej za złożenie fałszywego oświadczenia.”, wymagana przy oświadczeniach |
| ust. 8 | karta tradycyjna albo elektroniczna; brak uprawnienia do karty elektronicznej oznacza wyłącznie kartę tradycyjną |

Reguły walidacji działają w przeglądarce i są powtórzone na serwerze (`WniosekValidator`). Błędy z serwera trafiają do odpowiednich pól formularza.

## Do uzupełnienia

- Lista tytułów (`TytulPrzyznania`) i stanów cywilnych jest przykładowa. Należy ją dostosować do pełnego tekstu ustawy (art. 4).
- **Lista organów jest przykładowa** (4 ministerstwa). Trzeba ją zweryfikować z przepisami. Startowa lista jest w `backend/src/main/resources/application.yml` (`app.organy`) i trafia do tabeli `organ` tylko wtedy, gdy ta jest pusta. Później organy edytuje się w bazie. Ustawienie `aktywny = false` ukrywa organ w formularzu, a złożone wnioski zachowują jego nazwę i adres.
- Logowanie wymaga umowy z dostawcą tożsamości: client ID, secret, adres wystawcy i zakresy dające PESEL.
  Jeśli dostawca udostępnia `end_session_endpoint`, wylogowanie kończy też sesję u niego.
- Brak obsługi statusów po stronie Organu. Baza H2 i sesje w pamięci serwera służą do celów deweloperskich.
