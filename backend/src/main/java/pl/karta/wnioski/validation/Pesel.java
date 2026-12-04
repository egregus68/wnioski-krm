package pl.karta.wnioski.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/** Numer PESEL: 11 cyfr, poprawna data urodzenia i suma kontrolna. Wartość pusta jest akceptowana. */
@Documented
@Constraint(validatedBy = PeselValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface Pesel {
    String message() default "Nieprawidłowy numer PESEL";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
