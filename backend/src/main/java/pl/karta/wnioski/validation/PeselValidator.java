package pl.karta.wnioski.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.Optional;

public class PeselValidator implements ConstraintValidator<Pesel, String> {

    private static final int[] WAGI = {1, 3, 7, 9, 1, 3, 7, 9, 1, 3};

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return value == null || value.isBlank() || isValid(value);
    }

    public static boolean isValid(String pesel) {
        if (pesel == null || !pesel.matches("\\d{11}")) {
            return false;
        }
        int suma = 0;
        for (int i = 0; i < 10; i++) {
            suma += WAGI[i] * (pesel.charAt(i) - '0');
        }
        int kontrolna = (10 - suma % 10) % 10;
        return kontrolna == pesel.charAt(10) - '0' && dataUrodzenia(pesel).isPresent();
    }

    /** Odczytuje datę urodzenia zakodowaną w numerze PESEL. */
    public static Optional<LocalDate> dataUrodzenia(String pesel) {
        if (pesel == null || !pesel.matches("\\d{11}")) {
            return Optional.empty();
        }
        int rr = Integer.parseInt(pesel.substring(0, 2));
        int mm = Integer.parseInt(pesel.substring(2, 4));
        int dd = Integer.parseInt(pesel.substring(4, 6));
        int stulecie = switch (mm / 20) {
            case 0 -> 1900;
            case 1 -> 2000;
            case 2 -> 2100;
            case 3 -> 2200;
            default -> 1800;
        };
        try {
            return Optional.of(LocalDate.of(stulecie + rr, mm % 20, dd));
        } catch (DateTimeException e) {
            return Optional.empty();
        }
    }
}
