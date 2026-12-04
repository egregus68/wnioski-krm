package pl.karta.wnioski;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import pl.karta.wnioski.model.Organ;
import pl.karta.wnioski.model.OrganRepository;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static pl.karta.wnioski.TestoweTozsamosci.zalogowany;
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

    @Autowired
    OrganRepository organy;

    /** Podstawia identyfikator pierwszego organu z listy wczytanej z konfiguracji. */
    private String zOrganem(String body) {
        return body.replace("ORGAN", organy.findAllByAktywnyTrueOrderByNazwaAsc().getFirst().getId().toString());
    }

    private static final String WNIOSKODAWCA = """
            "organId": ORGAN,
            "wnioskodawca": {"imiona": "Jan", "nazwisko": "Kowalski", "brakPesel": false, "pesel": "44051401359"},
            "adresKorespondencyjny": {"ulica": "Polna", "nrDomu": "5", "kodPocztowy": "00-950",
                                      "miejscowosc": "Warszawa", "kraj": "Polska"},
            "email": "jan@example.com",
            """;


    @Test
    void skladaPoprawnyWniosekWeterana() throws Exception {
        mvc.perform(post("/api/wnioski").with(zalogowany()).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(zOrganem("{" + WNIOSKODAWCA + """
                        "tytul": "WETERAN",
                        "numerLegitymacjiWeterana": "W-123",
                        "rodzajKarty": "ELEKTRONICZNA"
                        }""")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.numer", startsWith("KARTA/")))
                .andExpect(jsonPath("$.status").value("ZLOZONY"))
                .andExpect(jsonPath("$.numerLegitymacjiWeterana").value("W-123"))
                .andExpect(jsonPath("$.wnioskodawca.pesel").value("44051401359"))
                .andExpect(jsonPath("$.organNazwa").value("Minister Finansów"))
                .andExpect(jsonPath("$.organAdres").value("ul. Świętokrzyska 12, 00-916 Warszawa"));

        mvc.perform(get("/api/wnioski").with(zalogowany())).andExpect(status().isOk()).andExpect(jsonPath("$", not(empty())));
    }

    @Test
    void wymagaNumeruEwidencyjnegoStrazakaPsp() throws Exception {
        mvc.perform(post("/api/wnioski").with(zalogowany()).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(zOrganem("{" + WNIOSKODAWCA + """
                        "tytul": "STRAZAK_PSP",
                        "rodzajKarty": "TRADYCYJNA"
                        }""")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.bledy[*].pole", hasItem("numerEwidencyjnyPsp")));
    }

    @Test
    void odrzucaKarteElektronicznaBezUprawnienia() throws Exception {
        mvc.perform(post("/api/wnioski").with(zalogowany()).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(zOrganem("{" + WNIOSKODAWCA + """
                        "tytul": "ZOLNIERZ",
                        "rodzajKarty": "ELEKTRONICZNA",
                        "brakUprawnieniaDoKartyElektronicznej": true
                        }""")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.bledy[*].pole", hasItem("rodzajKarty")));
    }

    @Test
    void odrzucaNieprawidlowyPeselIWymagaDokumentuGdyBrakPesel() throws Exception {
        mvc.perform(post("/api/wnioski").with(zalogowany()).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(zOrganem("""
                        {
                          "organId": ORGAN, "tytul": "ZOLNIERZ", "rodzajKarty": "TRADYCYJNA",
                          "wnioskodawca": {"imiona": "Jan", "nazwisko": "Nowak", "pesel": "12345678901"},
                          "adresKorespondencyjny": {"nrDomu": "1", "kodPocztowy": "00-001", "miejscowosc": "X", "kraj": "Polska"}
                        }""")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.bledy[*].pole", hasItem("wnioskodawca.pesel")));

        mvc.perform(post("/api/wnioski").with(TestoweTozsamosci.bezPesel()).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(zOrganem("""
                        {
                          "organId": ORGAN, "tytul": "ZOLNIERZ", "rodzajKarty": "TRADYCYJNA",
                          "wnioskodawca": {"imiona": "Jan", "nazwisko": "Nowak", "brakPesel": true},
                          "adresKorespondencyjny": {"nrDomu": "1", "kodPocztowy": "00-001", "miejscowosc": "X", "kraj": "Polska"}
                        }""")))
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
        mvc.perform(post("/api/wnioski").with(zalogowany()).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(zOrganem("{" + WNIOSKODAWCA + czlonkowie + """
                        "tytul": "ZOLNIERZ", "rodzajKarty": "TRADYCYJNA"
                        }""")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.bledy[*].pole",
                        hasItems("oswiadczenieWladzaRodzicielska", "klauzulaOdpowiedzialnosci")));

        mvc.perform(post("/api/wnioski").with(zalogowany()).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(zOrganem("{" + WNIOSKODAWCA + czlonkowie + """
                        "tytul": "ZOLNIERZ", "rodzajKarty": "TRADYCYJNA",
                        "oswiadczenieWladzaRodzicielska": true, "klauzulaOdpowiedzialnosci": true
                        }""")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.czlonkowieRodziny", hasSize(1)))
                .andExpect(jsonPath("$.czlonkowieRodziny[0].planowanyTerminUkonczeniaNauki").value("2099-06-30"))
                .andExpect(jsonPath("$.klauzula").value(
                        "Jestem świadomy odpowiedzialności karnej za złożenie fałszywego oświadczenia."));
    }

    @Test
    void zwracaAktywneOrganyPosortowane() throws Exception {
        mvc.perform(get("/api/organy"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(4))))
                .andExpect(jsonPath("$[0].nazwa").value("Minister Finansów"))
                .andExpect(jsonPath("$[0].adres", not(emptyString())));
    }

    @Test
    void odrzucaNieistniejacyLubNieaktywnyOrgan() throws Exception {
        String body = """
                {
                  "organId": %d, "tytul": "ZOLNIERZ", "rodzajKarty": "TRADYCYJNA",
                  "wnioskodawca": {"imiona": "Jan", "nazwisko": "Nowak", "pesel": "44051401359"},
                  "adresKorespondencyjny": {"nrDomu": "1", "kodPocztowy": "00-001", "miejscowosc": "X", "kraj": "Polska"}
                }""";
        mvc.perform(post("/api/wnioski").with(zalogowany()).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body.formatted(999_999)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.bledy[*].pole", hasItem("organId")));

        Organ nieaktywny = new Organ("Organ zlikwidowany", "ul. Testowa 1, 00-001 Warszawa");
        nieaktywny.setAktywny(false);
        nieaktywny = organy.save(nieaktywny);
        mvc.perform(get("/api/organy")).andExpect(jsonPath("$[*].nazwa", not(hasItem("Organ zlikwidowany"))));
        mvc.perform(post("/api/wnioski").with(zalogowany()).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(body.formatted(nieaktywny.getId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.bledy[*].pole", hasItem("organId")));
    }

    @Test
    void wymagaWyboruOrganu() throws Exception {
        mvc.perform(post("/api/wnioski").with(zalogowany()).with(csrf()).contentType(MediaType.APPLICATION_JSON).content("""
                        {
                          "tytul": "ZOLNIERZ", "rodzajKarty": "TRADYCYJNA",
                          "wnioskodawca": {"imiona": "Jan", "nazwisko": "Nowak", "pesel": "44051401359"},
                          "adresKorespondencyjny": {"nrDomu": "1", "kodPocztowy": "00-001", "miejscowosc": "X", "kraj": "Polska"}
                        }"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.bledy[*].pole", hasItem("organId")));
    }

    @Test
    void zwracaSlowniki() throws Exception {
        mvc.perform(get("/api/slowniki"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tytuly[*].kod", hasItem("STRAZAK_RATOWNIK_OSP")))
                .andExpect(jsonPath("$.rodzajeKarty", hasSize(2)));
    }
}
