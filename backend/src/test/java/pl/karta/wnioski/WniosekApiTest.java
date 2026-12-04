package pl.karta.wnioski;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class WniosekApiTest {

    @Autowired
    MockMvc mvc;

    private static final String WNIOSKODAWCA = """
            "organNazwa": "Organ właściwy",
            "organAdres": "ul. Przykładowa 1, 00-001 Warszawa",
            "wnioskodawca": {"imiona": "Jan", "nazwisko": "Kowalski", "brakPesel": false, "pesel": "44051401359"},
            "adresKorespondencyjny": {"ulica": "Polna", "nrDomu": "5", "kodPocztowy": "00-950",
                                      "miejscowosc": "Warszawa", "kraj": "Polska"},
            "email": "jan@example.com",
            """;


    @Test
    void skladaPoprawnyWniosekWeterana() throws Exception {
        mvc.perform(post("/api/wnioski").contentType(MediaType.APPLICATION_JSON).content("{" + WNIOSKODAWCA + """
                        "tytul": "WETERAN",
                        "numerLegitymacjiWeterana": "W-123",
                        "rodzajKarty": "ELEKTRONICZNA"
                        }"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.numer", startsWith("KARTA/")))
                .andExpect(jsonPath("$.status").value("ZLOZONY"))
                .andExpect(jsonPath("$.numerLegitymacjiWeterana").value("W-123"))
                .andExpect(jsonPath("$.wnioskodawca.pesel").value("44051401359"));

        mvc.perform(get("/api/wnioski")).andExpect(status().isOk()).andExpect(jsonPath("$", not(empty())));
    }

    @Test
    void wymagaNumeruEwidencyjnegoStrazakaPsp() throws Exception {
        mvc.perform(post("/api/wnioski").contentType(MediaType.APPLICATION_JSON).content("{" + WNIOSKODAWCA + """
                        "tytul": "STRAZAK_PSP",
                        "rodzajKarty": "TRADYCYJNA"
                        }"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.bledy[*].pole", hasItem("numerEwidencyjnyPsp")));
    }

    @Test
    void odrzucaKarteElektronicznaBezUprawnienia() throws Exception {
        mvc.perform(post("/api/wnioski").contentType(MediaType.APPLICATION_JSON).content("{" + WNIOSKODAWCA + """
                        "tytul": "ZOLNIERZ",
                        "rodzajKarty": "ELEKTRONICZNA",
                        "brakUprawnieniaDoKartyElektronicznej": true
                        }"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.bledy[*].pole", hasItem("rodzajKarty")));
    }

    @Test
    void odrzucaNieprawidlowyPeselIWymagaDokumentuGdyBrakPesel() throws Exception {
        mvc.perform(post("/api/wnioski").contentType(MediaType.APPLICATION_JSON).content("""
                        {
                          "organNazwa": "Organ", "organAdres": "Adres", "tytul": "ZOLNIERZ", "rodzajKarty": "TRADYCYJNA",
                          "wnioskodawca": {"imiona": "Jan", "nazwisko": "Nowak", "pesel": "12345678901"},
                          "adresKorespondencyjny": {"nrDomu": "1", "kodPocztowy": "00-001", "miejscowosc": "X", "kraj": "Polska"}
                        }"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.bledy[*].pole", hasItem("wnioskodawca.pesel")));

        mvc.perform(post("/api/wnioski").contentType(MediaType.APPLICATION_JSON).content("""
                        {
                          "organNazwa": "Organ", "organAdres": "Adres", "tytul": "ZOLNIERZ", "rodzajKarty": "TRADYCYJNA",
                          "wnioskodawca": {"imiona": "Jan", "nazwisko": "Nowak", "brakPesel": true},
                          "adresKorespondencyjny": {"nrDomu": "1", "kodPocztowy": "00-001", "miejscowosc": "X", "kraj": "Polska"}
                        }"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.bledy[*].pole",
                        hasItems("wnioskodawca.typDokumentu", "wnioskodawca.numerDokumentu")));
    }

    @Test
    void wniosekZDzieckiemWymagaOswiadczenIKlauzuli() throws Exception {
        String czlonkowie = """
                "dotyczyCzlonkowRodziny": true,
                "czlonkowieRodziny": [{
                  "dane": {"imiona": "Anna", "nazwisko": "Kowalska", "pesel": "05312012343"},
                  "stanCywilny": "KAWALER_PANNA", "stopienPokrewienstwa": "DZIECKO",
                  "uczySiePowyzej18": true, "planowanyTerminUkonczeniaNauki": "2099-06-30",
                  "niezdolnosc": null
                }],
                """;
        mvc.perform(post("/api/wnioski").contentType(MediaType.APPLICATION_JSON).content("{" + WNIOSKODAWCA + czlonkowie + """
                        "tytul": "ZOLNIERZ", "rodzajKarty": "TRADYCYJNA"
                        }"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.bledy[*].pole",
                        hasItems("oswiadczenieWladzaRodzicielska", "klauzulaOdpowiedzialnosci")));

        mvc.perform(post("/api/wnioski").contentType(MediaType.APPLICATION_JSON).content("{" + WNIOSKODAWCA + czlonkowie + """
                        "tytul": "ZOLNIERZ", "rodzajKarty": "TRADYCYJNA",
                        "oswiadczenieWladzaRodzicielska": true, "klauzulaOdpowiedzialnosci": true
                        }"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.czlonkowieRodziny", hasSize(1)))
                .andExpect(jsonPath("$.czlonkowieRodziny[0].planowanyTerminUkonczeniaNauki").value("2099-06-30"))
                .andExpect(jsonPath("$.klauzula").value(
                        "Jestem świadomy odpowiedzialności karnej za złożenie fałszywego oświadczenia."));
    }

    @Test
    void zwracaSlowniki() throws Exception {
        mvc.perform(get("/api/slowniki"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tytuly[*].kod", hasItem("STRAZAK_RATOWNIK_OSP")))
                .andExpect(jsonPath("$.rodzajeKarty", hasSize(2)));
    }
}
