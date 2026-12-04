package pl.karta.wnioski.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;
import pl.karta.wnioski.validation.Pesel;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UzytkownikResolver resolver;
    private final AuthProperties props;
    private final ObjectProvider<ClientRegistrationRepository> rejestracje;
    private final SecurityContextRepository contextRepository = new HttpSessionSecurityContextRepository();

    public AuthController(UzytkownikResolver resolver, AuthProperties props,
                          ObjectProvider<ClientRegistrationRepository> rejestracje) {
        this.resolver = resolver;
        this.props = props;
        this.rejestracje = rejestracje;
    }

    public record Dostawca(String id, String nazwa, String adres) { }

    public record StanLogowania(Uzytkownik uzytkownik, List<Dostawca> dostawcy, boolean logowanieTestowe) { }

    public record LogowanieTestowe(
            @NotBlank(message = "Imię jest wymagane") @Size(max = 100) String imiona,
            @NotBlank(message = "Nazwisko jest wymagane") @Size(max = 100) String nazwisko,
            @NotBlank(message = "PESEL jest wymagany") @Pesel String pesel) { }

    /** Stan sesji oraz dostępne sposoby logowania. */
    @GetMapping("/me")
    public StanLogowania me() {
        return new StanLogowania(resolver.biezacy().orElse(null), dostawcy(), props.logowanieTestowe());
    }

    /** Logowanie testowe – dostępne wyłącznie, gdy app.auth.logowanie-testowe=true. */
    @PostMapping("/logowanie-testowe")
    public ResponseEntity<Uzytkownik> logowanieTestowe(@Valid @RequestBody LogowanieTestowe dane,
                                                       HttpServletRequest request, HttpServletResponse response) {
        if (!props.logowanieTestowe()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        Uzytkownik u = new Uzytkownik(dane.pesel(), dane.imiona().trim(), dane.nazwisko().trim(), dane.pesel(), "test");
        var auth = UsernamePasswordAuthenticationToken.authenticated(u, null, AuthorityUtils.createAuthorityList("ROLE_USER"));
        if (request.getSession(false) != null) {
            request.changeSessionId(); // ochrona przed przejęciem istniejącej sesji (session fixation)
        }
        SecurityContext ctx = SecurityContextHolder.createEmptyContext();
        ctx.setAuthentication(auth);
        SecurityContextHolder.setContext(ctx);
        contextRepository.saveContext(ctx, request, response);
        return ResponseEntity.ok(u);
    }

    private List<Dostawca> dostawcy() {
        List<Dostawca> lista = new ArrayList<>();
        if (rejestracje.getIfAvailable() instanceof Iterable<?> it) {
            for (Object o : it) {
                ClientRegistration r = (ClientRegistration) o;
                lista.add(new Dostawca(r.getRegistrationId(), r.getClientName(),
                        "/oauth2/authorization/" + r.getRegistrationId()));
            }
        }
        return lista;
    }
}
