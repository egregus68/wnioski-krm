package pl.karta.wnioski.auth;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Component;
import pl.karta.wnioski.validation.PeselValidator;

import java.util.Optional;

/** Zamienia uwierzytelnienie Spring Security na {@link Uzytkownik}. */
@Component
public class UzytkownikResolver {

    private final AuthProperties props;

    public UzytkownikResolver(AuthProperties props) {
        this.props = props;
    }

    public Optional<Uzytkownik> biezacy() {
        return z(SecurityContextHolder.getContext().getAuthentication());
    }

    public Uzytkownik wymagany() {
        return biezacy().orElseThrow(() -> new IllegalStateException("Brak zalogowanego użytkownika"));
    }

    public Optional<Uzytkownik> z(Authentication auth) {
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return Optional.empty();
        }
        if (auth.getPrincipal() instanceof Uzytkownik u) {
            return Optional.of(u);
        }
        if (auth.getPrincipal() instanceof OAuth2User o) {
            String dostawca = auth instanceof OAuth2AuthenticationToken t ? t.getAuthorizedClientRegistrationId() : "oidc";
            String pesel = tekst(o.getAttribute(props.claimPesel()));
            if (pesel != null && !PeselValidator.isValid(pesel)) {
                pesel = null; // nie ufamy wartości, która nie jest poprawnym numerem PESEL
            }
            String id = pesel != null ? pesel : o.getName() + "@" + dostawca;
            return Optional.of(new Uzytkownik(id, tekst(o.getAttribute(props.claimImiona())),
                    tekst(o.getAttribute(props.claimNazwisko())), pesel, dostawca));
        }
        return Optional.empty();
    }

    private static String tekst(Object v) {
        return v == null || v.toString().isBlank() ? null : v.toString().trim();
    }
}
