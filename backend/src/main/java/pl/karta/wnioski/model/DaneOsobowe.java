package pl.karta.wnioski.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

/**
 * Imię (imiona), nazwisko oraz PESEL – a gdy nie nadano numeru PESEL – dokument tożsamości.
 * Wspólne dla wnioskodawcy (ust. 5 pkt 4–5) i członka rodziny (ust. 6 pkt 1–2).
 */
@Embeddable
public class DaneOsobowe {

    @Column(nullable = false)
    private String imiona;
    @Column(nullable = false)
    private String nazwisko;
    @Column(length = 11)
    private String pesel;
    @Enumerated(EnumType.STRING)
    private TypDokumentu typDokumentu;
    private String numerDokumentu;

    public String getImiona() { return imiona; }
    public void setImiona(String imiona) { this.imiona = imiona; }
    public String getNazwisko() { return nazwisko; }
    public void setNazwisko(String nazwisko) { this.nazwisko = nazwisko; }
    public String getPesel() { return pesel; }
    public void setPesel(String pesel) { this.pesel = pesel; }
    public TypDokumentu getTypDokumentu() { return typDokumentu; }
    public void setTypDokumentu(TypDokumentu typDokumentu) { this.typDokumentu = typDokumentu; }
    public String getNumerDokumentu() { return numerDokumentu; }
    public void setNumerDokumentu(String numerDokumentu) { this.numerDokumentu = numerDokumentu; }
}
