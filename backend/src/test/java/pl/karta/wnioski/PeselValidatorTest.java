package pl.karta.wnioski;

import org.junit.jupiter.api.Test;
import pl.karta.wnioski.validation.PeselValidator;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class PeselValidatorTest {

    @Test
    void akceptujePoprawnyPesel() {
        assertTrue(PeselValidator.isValid("44051401359"));
        assertTrue(PeselValidator.isValid("08231501239"));
    }

    @Test
    void odrzucaBlednaSumeKontrolnaIFormat() {
        assertFalse(PeselValidator.isValid("44051401358"));
        assertFalse(PeselValidator.isValid("4405140135"));
        assertFalse(PeselValidator.isValid("4405140135a"));
    }

    @Test
    void odczytujeDateUrodzeniaZXXIWieku() {
        assertEquals(LocalDate.of(2008, 3, 15), PeselValidator.dataUrodzenia("08231501239").orElseThrow());
    }
}
