package pl.karta.wnioski.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import pl.karta.wnioski.model.RodzajKarty;
import pl.karta.wnioski.model.TytulPrzyznania;

import java.util.List;

/** Dane wniosku o przyznanie Karty przesyłane z formularza. */
public record WniosekRequest(
        @NotBlank(message = "Nazwa Organu jest wymagana") @Size(max = 255) String organNazwa,
        @NotBlank(message = "Adres Organu jest wymagany") @Size(max = 500) String organAdres,
        @NotNull(message = "Tytuł przyznania Karty jest wymagany") TytulPrzyznania tytul,
        @Size(max = 255) String tytulOpis,
        @Valid @NotNull(message = "Dane wnioskodawcy są wymagane") DaneOsoboweDto wnioskodawca,
        @Size(max = 50) String numerDokumentuUprawniajacego,
        @Size(max = 50) String numerEwidencyjnyPsp,
        @Size(max = 50) String numerLegitymacjiOsp,
        @Size(max = 50) String numerLegitymacjiWeterana,
        @Size(max = 50) String numerLegitymacjiWeteranaPoszkodowanego,
        @Valid @NotNull(message = "Adres do korespondencji jest wymagany") AdresDto adresKorespondencyjny,
        @Pattern(regexp = "^$|^\\+?[0-9 ()-]{9,20}$", message = "Nieprawidłowy numer telefonu") String telefon,
        @Email(message = "Nieprawidłowy adres e-mail") @Size(max = 150) String email,
        Boolean dotyczyCzlonkowRodziny,
        @Valid @Size(max = 20, message = "Wniosek może obejmować maksymalnie 20 członków rodziny")
        List<CzlonekRodzinyDto> czlonkowieRodziny,
        Boolean oswiadczenieWladzaRodzicielska,
        Boolean klauzulaOdpowiedzialnosci,
        @NotNull(message = "Rodzaj Karty jest wymagany") RodzajKarty rodzajKarty,
        Boolean brakUprawnieniaDoKartyElektronicznej) {

    public WniosekRequest {
        dotyczyCzlonkowRodziny = Boolean.TRUE.equals(dotyczyCzlonkowRodziny);
        klauzulaOdpowiedzialnosci = Boolean.TRUE.equals(klauzulaOdpowiedzialnosci);
        brakUprawnieniaDoKartyElektronicznej = Boolean.TRUE.equals(brakUprawnieniaDoKartyElektronicznej);
    }
}
