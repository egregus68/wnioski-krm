package pl.karta.wnioski.auth;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;

/**
 * Sesja po stronie serwera (wzorzec BFF): aplikacja Angular nie widzi tokenów dostawcy tożsamości,
 * a jedynie ciasteczko sesji. Żądania modyfikujące chroni token CSRF (ciasteczko XSRF-TOKEN).
 */
@Configuration
@EnableConfigurationProperties(AuthProperties.class)
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, AuthProperties props,
                                            ObjectProvider<ClientRegistrationRepository> rejestracje) throws Exception {
        http
                .authorizeHttpRequests(a -> a
                        .requestMatchers("/api/wnioski/**").authenticated()
                        .anyRequest().permitAll())
                .csrf(csrf -> csrf.spa().ignoringRequestMatchers("/h2-console/**"))
                .headers(h -> h.frameOptions(f -> f.sameOrigin())) // konsola H2
                .exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .logout(l -> l
                        .logoutUrl("/api/auth/wyloguj")
                        .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT)));

        // logowanie przez dostawcę OIDC (bank) – tylko gdy skonfigurowano co najmniej jedną rejestrację
        if (rejestracje.getIfAvailable() != null) {
            http.oauth2Login(o -> o
                    .defaultSuccessUrl(props.adresPoZalogowaniu(), true)
                    .failureUrl(props.adresPoZalogowaniu() + "logowanie?blad=1"));
        }
        return http.build();
    }
}
