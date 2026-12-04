# Wnioski o przyznanie Karty

Aplikacja do składania wniosków o przyznanie Karty, zgodnie z ust. 5–8 przepisów:

- **frontend/** – Angular 22 (komponenty standalone, formularze reaktywne, sygnały)
- **backend/** – Spring Boot 4.1 (Java 21, Spring MVC, Bean Validation, Spring Data JPA, H2)

## Uruchomienie (tryb deweloperski)

Wymagania: JDK 21+, Maven 3.9+, Node.js 22+.

```bash
cd backend && mvn spring-boot:run
```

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

## API

| Metoda | Ścieżka             | Opis                                                      |
|--------|---------------------|-----------------------------------------------------------|
| GET    | `/api/organy`       | aktywne organy właściwe do przyznania Karty (lista wyboru) |
| GET    | `/api/slowniki`     | słowniki formularza (tytuły, stany cywilne, …) i klauzula |
| POST   | `/api/wnioski`      | złożenie wniosku (201 albo 400 z listą `bledy[pole, komunikat]`) |
| GET    | `/api/wnioski`      | lista złożonych wniosków                                  |
| GET    | `/api/wnioski/{id}` | szczegóły wniosku                                         |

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
- Brak uwierzytelniania (np. login.gov.pl) i obsługi statusów po stronie Organu. Baza H2 służy do celów deweloperskich.
