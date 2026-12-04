package pl.karta.wnioski.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AdresDto(
        @Size(max = 150) String ulica,
        @NotBlank(message = "Numer domu jest wymagany") @Size(max = 20) String nrDomu,
        @Size(max = 20) String nrLokalu,
        @NotBlank(message = "Kod pocztowy jest wymagany") @Size(max = 20) String kodPocztowy,
        @NotBlank(message = "Miejscowość jest wymagana") @Size(max = 100) String miejscowosc,
        @NotBlank(message = "Kraj jest wymagany") @Size(max = 60) String kraj) {
}
