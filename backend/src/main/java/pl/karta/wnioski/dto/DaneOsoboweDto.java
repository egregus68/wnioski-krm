package pl.karta.wnioski.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import pl.karta.wnioski.model.TypDokumentu;
import pl.karta.wnioski.validation.Pesel;

public record DaneOsoboweDto(
        @NotBlank(message = "Imię (imiona) jest wymagane") @Size(max = 100) String imiona,
        @NotBlank(message = "Nazwisko jest wymagane") @Size(max = 100) String nazwisko,
        /* true – nie nadano numeru PESEL, wymagany dokument tożsamości */
        Boolean brakPesel,
        @Pesel String pesel,
        TypDokumentu typDokumentu,
        @Size(max = 50) String numerDokumentu) {

    public DaneOsoboweDto {
        brakPesel = Boolean.TRUE.equals(brakPesel);
    }
}
