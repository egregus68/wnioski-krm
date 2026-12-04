package pl.karta.wnioski.service;

import org.springframework.stereotype.Component;
import pl.karta.wnioski.dto.BladPola;
import pl.karta.wnioski.dto.CzlonekRodzinyDto;
import pl.karta.wnioski.dto.DaneOsoboweDto;
import pl.karta.wnioski.dto.WniosekRequest;
import pl.karta.wnioski.model.RodzajKarty;
import pl.karta.wnioski.model.StopienPokrewienstwa;
import pl.karta.wnioski.model.TytulPrzyznania;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Reguły warunkowe wniosku, których nie da się wyrazić prostymi adnotacjami Bean Validation.
 */
@Component
public class WniosekValidator {

    private final Clock clock;

    public WniosekValidator(Clock clock) {
        this.clock = clock;
    }

    /**
     * @param organIstnieje czy organ o podanym {@code organId} istnieje i jest aktywny
     */
    public void waliduj(WniosekRequest w, boolean organIstnieje) {
        List<BladPola> bledy = new ArrayList<>();

        // ust. 5 pkt 1–2 – organ z listy
        if (!organIstnieje) {
            bledy.add(new BladPola("organId", "Wybrany Organ nie istnieje lub nie przyjmuje wniosków"));
        }

        // ust. 5 pkt 3 – tytuł
        if (w.tytul() == TytulPrzyznania.INNY && puste(w.tytulOpis())) {
            bledy.add(new BladPola("tytulOpis", "Opisz tytuł, z jakiego ma zostać przyznana Karta"));
        }

        // ust. 5 pkt 4–5 – wnioskodawca
        walidujTozsamosc("wnioskodawca", w.wnioskodawca(), bledy);

        // ust. 5 pkt 6 lit. a–d – numery dokumentów wymagane dla wybranych tytułów
        if (w.tytul() != null) {
            switch (w.tytul()) {
                case STRAZAK_PSP -> wymagane(w.numerEwidencyjnyPsp(), "numerEwidencyjnyPsp",
                        "Numer ewidencyjny strażaka PSP jest wymagany", bledy);
                case STRAZAK_RATOWNIK_OSP -> wymagane(w.numerLegitymacjiOsp(), "numerLegitymacjiOsp",
                        "Numer legitymacji strażaka ratownika OSP jest wymagany", bledy);
                case WETERAN -> wymagane(w.numerLegitymacjiWeterana(), "numerLegitymacjiWeterana",
                        "Numer legitymacji weterana jest wymagany", bledy);
                case WETERAN_POSZKODOWANY -> wymagane(w.numerLegitymacjiWeteranaPoszkodowanego(),
                        "numerLegitymacjiWeteranaPoszkodowanego",
                        "Numer legitymacji weterana poszkodowanego jest wymagany", bledy);
                default -> { }
            }
        }

        // ust. 6 – członkowie rodziny
        List<CzlonekRodzinyDto> czlonkowie = w.czlonkowieRodziny() == null ? List.of() : w.czlonkowieRodziny();
        boolean saDzieci = false;
        if (w.dotyczyCzlonkowRodziny()) {
            if (czlonkowie.isEmpty()) {
                bledy.add(new BladPola("czlonkowieRodziny", "Dodaj co najmniej jednego członka rodziny"));
            }
            LocalDate dzis = LocalDate.now(clock);
            for (int i = 0; i < czlonkowie.size(); i++) {
                CzlonekRodzinyDto c = czlonkowie.get(i);
                String p = "czlonkowieRodziny[" + i + "]";
                if (c == null) {
                    continue;
                }
                walidujTozsamosc(p + ".dane", c.dane(), bledy);
                boolean dziecko = c.stopienPokrewienstwa() == StopienPokrewienstwa.DZIECKO;
                saDzieci |= dziecko;
                if (!dziecko && (c.uczySiePowyzej18() || c.niezdolnosc() != null)) {
                    bledy.add(new BladPola(p + ".stopienPokrewienstwa",
                            "Oświadczenia o nauce i niezdolności dotyczą wyłącznie dzieci wnioskodawcy"));
                }
                if (dziecko && c.uczySiePowyzej18()) {
                    if (c.planowanyTerminUkonczeniaNauki() == null) {
                        bledy.add(new BladPola(p + ".planowanyTerminUkonczeniaNauki",
                                "Podaj planowany termin ukończenia nauki"));
                    } else if (!c.planowanyTerminUkonczeniaNauki().isAfter(dzis)) {
                        bledy.add(new BladPola(p + ".planowanyTerminUkonczeniaNauki",
                                "Planowany termin ukończenia nauki musi być datą przyszłą"));
                    }
                }
            }
        } else if (!czlonkowie.isEmpty()) {
            bledy.add(new BladPola("dotyczyCzlonkowRodziny",
                    "Zaznacz, że wniosek składany jest w imieniu członka rodziny"));
        }

        // ust. 6 pkt 5 – oświadczenie o władzy rodzicielskiej
        if (saDzieci && !Boolean.TRUE.equals(w.oswiadczenieWladzaRodzicielska())) {
            bledy.add(new BladPola("oswiadczenieWladzaRodzicielska",
                    "Oświadczenie o władzy rodzicielskiej jest wymagane, gdy wnioskiem objęte są dzieci"));
        }

        // ust. 7 – klauzula odpowiedzialności karnej przy oświadczeniach
        if (saDzieci && !w.klauzulaOdpowiedzialnosci()) {
            bledy.add(new BladPola("klauzulaOdpowiedzialnosci",
                    "Oświadczenia składa się pod rygorem odpowiedzialności karnej – potwierdź klauzulę"));
        }

        // ust. 8 – brak uprawnienia do karty elektronicznej => wyłącznie karta tradycyjna
        if (w.brakUprawnieniaDoKartyElektronicznej() && w.rodzajKarty() == RodzajKarty.ELEKTRONICZNA) {
            bledy.add(new BladPola("rodzajKarty",
                    "Osoba nieposiadająca uprawnienia do karty elektronicznej może wnioskować wyłącznie o kartę tradycyjną"));
        }

        if (!bledy.isEmpty()) {
            throw new BladWalidacjiException(bledy);
        }
    }

    private void walidujTozsamosc(String prefix, DaneOsoboweDto d, List<BladPola> bledy) {
        if (d == null) {
            return;
        }
        if (d.brakPesel()) {
            if (d.typDokumentu() == null) {
                bledy.add(new BladPola(prefix + ".typDokumentu", "Wybierz rodzaj dokumentu tożsamości"));
            }
            wymagane(d.numerDokumentu(), prefix + ".numerDokumentu",
                    "Numer dokumentu tożsamości jest wymagany, gdy nie nadano numeru PESEL", bledy);
        } else {
            wymagane(d.pesel(), prefix + ".pesel", "Numer PESEL jest wymagany", bledy);
        }
    }

    private static void wymagane(String wartosc, String pole, String komunikat, List<BladPola> bledy) {
        if (puste(wartosc)) {
            bledy.add(new BladPola(pole, komunikat));
        }
    }

    private static boolean puste(String s) {
        return s == null || s.isBlank();
    }
}
