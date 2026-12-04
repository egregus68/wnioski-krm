package pl.karta.wnioski.auth;

import java.io.Serializable;

/**
 * Zalogowana osoba, potwierdzona przez dostawcę tożsamości (bank przez OIDC) albo logowanie testowe.
 *
 * @param identyfikator stały klucz właściciela wniosków: PESEL, a gdy dostawca go nie przekazał – "sub@dostawca"
 * @param dostawca      identyfikator rejestracji OIDC albo "test"
 */
public record Uzytkownik(String identyfikator, String imiona, String nazwisko, String pesel, String dostawca)
        implements Serializable {
}
