package pl.karta.wnioski;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import pl.karta.wnioski.model.OrganRepository;

import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestPropertySource(properties = "app.auth.logowanie-testowe=true")
class AuthApiTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    OrganRepository organy;

    private String wniosek(String pesel) {
        long organId = organy.findAllByAktywnyTrueOrderByNazwaAsc().getFirst().getId();
        return """
                {
                  "organId": %d, "tytul": "ZOLNIERZ", "rodzajKarty": "TRADYCYJNA",
                  "wnioskodawca": {"imiona": "X", "nazwisko": "Y", "pesel": "%s"},
                  "adresKorespondencyjny": {"nrDomu": "1", "kodPocztowy": "00-001", "miejscowosc": "X", "kraj": "Polska"}
                }""".formatted(organId, pesel);
    }

    @Test
    void wnioskiWymagajaZalogowania() throws Exception {
        mvc.perform(get("/api/wnioski")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/wnioski").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(wniosek("44051401359")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void slownikiIOrganySaPubliczne() throws Exception {
        mvc.perform(get("/api/slowniki")).andExpect(status().isOk());
        mvc.perform(get("/api/organy")).andExpect(status().isOk());
    }

    @Test
    void anonimowyStanLogowania() throws Exception {
        mvc.perform(get("/api/auth/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uzytkownik").value(nullValue()))
                .andExpect(jsonPath("$.logowanieTestowe").value(true))
                .andExpect(jsonPath("$.dostawcy", hasSize(0)));
    }

    @Test
    void zadanieModyfikujaceBezTokenaCsrfJestOdrzucane() throws Exception {
        mvc.perform(post("/api/wnioski").with(TestoweTozsamosci.zalogowany())
                        .contentType(MediaType.APPLICATION_JSON).content(wniosek("44051401359")))
                .andExpect(status().isForbidden());
    }

    @Test
    void logowanieTestoweTworzySesjeIWnioskiSaWidoczneTylkoDlaWlasciciela() throws Exception {
        MockHttpSession sesja = new MockHttpSession();
        mvc.perform(post("/api/auth/logowanie-testowe").session(sesja).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"imiona\":\"Anna\",\"nazwisko\":\"Nowak\",\"pesel\":\"05312012343\"}"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/auth/me").session(sesja))
                .andExpect(jsonPath("$.uzytkownik.pesel").value("05312012343"))
                .andExpect(jsonPath("$.uzytkownik.dostawca").value("test"));

        // PESEL we wniosku musi być zgodny z tożsamością
        mvc.perform(post("/api/wnioski").session(sesja).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(wniosek("44051401359")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.bledy[*].pole", hasItem("wnioskodawca.pesel")));

        String odp = mvc.perform(post("/api/wnioski").session(sesja).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(wniosek("05312012343")))
                .andExpect(status().isCreated())
                // imiona i nazwisko pochodzą z potwierdzonej tożsamości, nie z formularza
                .andExpect(jsonPath("$.wnioskodawca.imiona").value("Anna"))
                .andExpect(jsonPath("$.potwierdzonoPrzez").value("test"))
                .andExpect(jsonPath("$.wlasciciel").doesNotExist())
                .andReturn().getResponse().getContentAsString();
        String id = odp.replaceAll("(?s).*\"id\":(\\d+).*", "$1");

        mvc.perform(get("/api/wnioski").session(sesja)).andExpect(jsonPath("$", hasSize(1)));

        // inna osoba nie widzi cudzego wniosku
        mvc.perform(get("/api/wnioski/" + id).with(TestoweTozsamosci.zalogowany())).andExpect(status().isNotFound());
        mvc.perform(get("/api/wnioski").with(TestoweTozsamosci.zalogowany()))
                .andExpect(jsonPath("$[*].id", not(hasItem(Integer.valueOf(id)))));

        mvc.perform(post("/api/auth/wyloguj").session(sesja).with(csrf())).andExpect(status().isNoContent());
        mvc.perform(get("/api/wnioski").session(sesja)).andExpect(status().isUnauthorized());
    }

    @Test
    void logowanieTestoweDzialaBezIstniejacejSesji() throws Exception {
        mvc.perform(post("/api/auth/logowanie-testowe").with(csrf())
                        .with(r -> { r.setSession(null); return r; })
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"imiona\":\"Anna\",\"nazwisko\":\"Nowak\",\"pesel\":\"05312012343\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void logowanieTestoweOdrzucaNiepoprawnyPesel() throws Exception {
        mvc.perform(post("/api/auth/logowanie-testowe").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"imiona\":\"Anna\",\"nazwisko\":\"Nowak\",\"pesel\":\"12345678901\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void tozsamoscZDostawcyOidcJestOdczytywanaZAtrybutow() throws Exception {
        mvc.perform(get("/api/auth/me").with(oidcLogin().idToken(t -> t
                        .subject("abc-123")
                        .claim("pesel", "44051401359")
                        .claim("given_name", "Jan")
                        .claim("family_name", "Kowalski"))))
                .andExpect(jsonPath("$.uzytkownik.pesel").value("44051401359"))
                .andExpect(jsonPath("$.uzytkownik.imiona").value("Jan"))
                .andExpect(jsonPath("$.uzytkownik.identyfikator").value("44051401359"));
    }

    @Test
    void niepoprawnyPeselOdDostawcyJestPomijany() throws Exception {
        mvc.perform(get("/api/auth/me").with(oidcLogin().idToken(t -> t
                        .subject("abc-123")
                        .claim("pesel", "11111111111"))))
                .andExpect(jsonPath("$.uzytkownik.pesel").value(nullValue()))
                .andExpect(jsonPath("$.uzytkownik.identyfikator", startsWith("abc-123@")));
    }
}
