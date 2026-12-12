package pl.karta.wnioski.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;

/**
 * Po wylogowaniu z aplikacji zwraca adres wylogowania u dostawcy OIDC (RP-initiated logout),
 * jeśli dostawca go udostępnia. Przeglądarka przechodzi pod ten adres, kończąc też sesję u dostawcy;
 * w przeciwnym razie odpowiedź 204.
 */
public class WylogowanieHandler implements LogoutSuccessHandler {

    private final ObjectProvider<ClientRegistrationRepository> rejestracje;
    private final AuthProperties props;

    public WylogowanieHandler(ObjectProvider<ClientRegistrationRepository> rejestracje, AuthProperties props) {
        this.rejestracje = rejestracje;
        this.props = props;
    }

    @Override
    public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response, Authentication auth)
            throws IOException {
        String adres = adresWylogowaniaUDostawcy(request, auth);
        if (adres == null) {
            response.setStatus(HttpStatus.NO_CONTENT.value());
            return;
        }
        response.setStatus(HttpStatus.OK.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"przekierowanie\":\"" + adres.replace("\\", "\\\\").replace("\"", "\\\"") + "\"}");
    }

    private String adresWylogowaniaUDostawcy(HttpServletRequest request, Authentication auth) {
        if (!(auth instanceof OAuth2AuthenticationToken token) || !(token.getPrincipal() instanceof OidcUser user)) {
            return null;
        }
        ClientRegistrationRepository repo = rejestracje.getIfAvailable();
        ClientRegistration r = repo == null ? null : repo.findByRegistrationId(token.getAuthorizedClientRegistrationId());
        Object endSession = r == null ? null
                : r.getProviderDetails().getConfigurationMetadata().get("end_session_endpoint");
        if (endSession == null) {
            return null;
        }
        return UriComponentsBuilder.fromUriString(endSession.toString())
                .queryParam("id_token_hint", user.getIdToken().getTokenValue())
                .queryParam("post_logout_redirect_uri", adresPoWylogowaniu(request))
                .encode()
                .build()
                .toUriString();
    }

    /** Strona logowania aplikacji – musi być zarejestrowana u dostawcy jako dozwolony adres po wylogowaniu. */
    private String adresPoWylogowaniu(HttpServletRequest request) {
        String baza = props.adresPoZalogowaniu();
        if (!baza.startsWith("http")) {
            baza = ServletUriComponentsBuilder.fromContextPath(request).path(baza).build().toUriString();
        }
        return (baza.endsWith("/") ? baza : baza + "/") + "logowanie";
    }
}
