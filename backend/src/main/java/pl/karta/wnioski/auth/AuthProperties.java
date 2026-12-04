package pl.karta.wnioski.auth;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Ustawienia logowania (app.auth.*).
 *
 * @param logowanieTestowe   włącza testowe logowanie bez dostawcy tożsamości (tylko środowisko deweloperskie!)
 * @param adresPoZalogowaniu dokąd przekierować przeglądarkę po zalogowaniu przez dostawcę OIDC
 * @param claimPesel         nazwa atrybutu (claim) z numerem PESEL w tokenie dostawcy
 * @param claimImiona        nazwa atrybutu z imieniem (imionami)
 * @param claimNazwisko      nazwa atrybutu z nazwiskiem
 */
@ConfigurationProperties("app.auth")
public record AuthProperties(
        @DefaultValue("false") boolean logowanieTestowe,
        @DefaultValue("/") String adresPoZalogowaniu,
        @DefaultValue("pesel") String claimPesel,
        @DefaultValue("given_name") String claimImiona,
        @DefaultValue("family_name") String claimNazwisko) {
}
