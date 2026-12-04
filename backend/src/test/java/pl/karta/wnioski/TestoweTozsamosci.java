package pl.karta.wnioski;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import pl.karta.wnioski.auth.Uzytkownik;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;

final class TestoweTozsamosci {

    static final Uzytkownik JAN = new Uzytkownik("44051401359", "Jan", "Kowalski", "44051401359", "test");

    private TestoweTozsamosci() {
    }

    static RequestPostProcessor zalogowany() {
        return jako(JAN);
    }

    /** Dostawca, który nie przekazał numeru PESEL. */
    static RequestPostProcessor bezPesel() {
        return jako(new Uzytkownik("sub-123@bank", "Jan", "Nowak", null, "bank"));
    }

    static RequestPostProcessor jako(Uzytkownik u) {
        return authentication(UsernamePasswordAuthenticationToken.authenticated(
                u, null, AuthorityUtils.createAuthorityList("ROLE_USER")));
    }
}
