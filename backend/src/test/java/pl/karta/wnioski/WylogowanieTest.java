package pl.karta.wnioski;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Wylogowanie z aplikacji kończy też sesję u dostawcy OIDC, jeśli ten udostępnia end_session_endpoint. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class WylogowanieTest {

    static final ClientRegistration BANK = rejestracja("bank", Map.of(
            "end_session_endpoint", "http://localhost:8180/realms/karta/protocol/openid-connect/logout"));
    static final ClientRegistration BEZ_WYLOGOWANIA = rejestracja("inny", Map.of());

    @TestConfiguration
    static class Dostawcy {
        @Bean
        ClientRegistrationRepository clientRegistrationRepository() {
            return new InMemoryClientRegistrationRepository(BANK, BEZ_WYLOGOWANIA);
        }
    }

    @Autowired
    MockMvc mvc;

    static ClientRegistration rejestracja(String id, Map<String, Object> metadane) {
        return ClientRegistration.withRegistrationId(id)
                .clientName("Zaloguj się przez swój bank")
                .clientId("wnioski-krm").clientSecret("sekret")
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .redirectUri("{baseUrl}/login/oauth2/code/{registrationId}")
                .scope("openid", "profile")
                .authorizationUri("http://localhost:8180/auth")
                .tokenUri("http://localhost:8180/token")
                .jwkSetUri("http://localhost:8180/certs")
                .providerConfigurationMetadata(metadane)
                .build();
    }

    @Test
    void zwracaAdresWylogowaniaUDostawcy() throws Exception {
        mvc.perform(post("/api/auth/wyloguj").with(csrf())
                        .with(oidcLogin().clientRegistration(BANK).idToken(t -> t.claim("pesel", "44051401359"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.przekierowanie", startsWith(
                        "http://localhost:8180/realms/karta/protocol/openid-connect/logout?id_token_hint=")))
                .andExpect(jsonPath("$.przekierowanie",
                        containsString("post_logout_redirect_uri=http://localhost/logowanie")));
    }

    @Test
    void bezEndpointuWylogowaniaZwraca204() throws Exception {
        mvc.perform(post("/api/auth/wyloguj").with(csrf()).with(oidcLogin().clientRegistration(BEZ_WYLOGOWANIA)))
                .andExpect(status().isNoContent());
    }

    @Test
    void stronaLogowaniaPokazujeDostawcowZKonfiguracji() throws Exception {
        mvc.perform(get("/api/auth/me"))
                .andExpect(jsonPath("$.dostawcy[*].adres", hasItem("/oauth2/authorization/bank")));
    }
}
