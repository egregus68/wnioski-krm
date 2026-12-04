package pl.karta.wnioski.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import pl.karta.wnioski.model.Niezdolnosc;
import pl.karta.wnioski.model.StanCywilny;
import pl.karta.wnioski.model.StopienPokrewienstwa;

import java.time.LocalDate;

public record CzlonekRodzinyDto(
        @Valid @NotNull(message = "Dane członka rodziny są wymagane") DaneOsoboweDto dane,
        @NotNull(message = "Stan cywilny jest wymagany") StanCywilny stanCywilny,
        @NotNull(message = "Stopień pokrewieństwa jest wymagany") StopienPokrewienstwa stopienPokrewienstwa,
        Boolean uczySiePowyzej18,
        LocalDate planowanyTerminUkonczeniaNauki,
        Niezdolnosc niezdolnosc) {

    public CzlonekRodzinyDto {
        uczySiePowyzej18 = Boolean.TRUE.equals(uczySiePowyzej18);
    }
}
