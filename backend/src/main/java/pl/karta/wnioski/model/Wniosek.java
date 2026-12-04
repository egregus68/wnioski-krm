package pl.karta.wnioski.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Wniosek o przyznanie Karty. */
@Entity
@Table(name = "wniosek")
public class Wniosek {

    public static final String KLAUZULA =
            "Jestem świadomy odpowiedzialności karnej za złożenie fałszywego oświadczenia.";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String numer;

    /** Identyfikator zalogowanej osoby, która złożyła wniosek (PESEL albo sub@dostawca). */
    @com.fasterxml.jackson.annotation.JsonIgnore
    @Column(nullable = false)
    private String wlasciciel;

    /** Dostawca tożsamości użyty przy składaniu wniosku (np. identyfikator banku/OIDC albo "test"). */
    private String potwierdzonoPrzez;

    @Column(nullable = false)
    private LocalDateTime dataZlozenia;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusWniosku status;

    // ust. 5 pkt 1–2 – identyfikator organu oraz kopia jego nazwy i adresu z chwili złożenia wniosku
    private Long organId;
    @Column(nullable = false)
    private String organNazwa;
    @Column(nullable = false, length = 500)
    private String organAdres;

    // ust. 5 pkt 3
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TytulPrzyznania tytul;
    private String tytulOpis;

    // ust. 5 pkt 4–5
    @Embedded
    private DaneOsobowe wnioskodawca;

    // ust. 5 pkt 6
    private String numerDokumentuUprawniajacego;
    private String numerEwidencyjnyPsp;
    private String numerLegitymacjiOsp;
    private String numerLegitymacjiWeterana;
    private String numerLegitymacjiWeteranaPoszkodowanego;

    // ust. 5 pkt 7–9
    @Embedded
    private Adres adresKorespondencyjny;
    private String telefon;
    private String email;

    // ust. 6
    private boolean dotyczyCzlonkowRodziny;

    @OneToMany(mappedBy = "wniosek", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("id")
    private List<CzlonekRodziny> czlonkowieRodziny = new ArrayList<>();

    /** ust. 6 pkt 5 – nie jest/nie był pozbawiony ani ograniczony we władzy rodzicielskiej. */
    private Boolean oswiadczenieWladzaRodzicielska;

    // ust. 7
    private boolean klauzulaOdpowiedzialnosci;

    // ust. 8
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RodzajKarty rodzajKarty;
    private boolean brakUprawnieniaDoKartyElektronicznej;

    public void dodajCzlonka(CzlonekRodziny c) {
        c.setWniosek(this);
        czlonkowieRodziny.add(c);
    }

    public String getKlauzula() {
        return klauzulaOdpowiedzialnosci ? KLAUZULA : null;
    }

    public Long getId() { return id; }
    public String getNumer() { return numer; }
    public void setNumer(String numer) { this.numer = numer; }
    public String getWlasciciel() { return wlasciciel; }
    public void setWlasciciel(String wlasciciel) { this.wlasciciel = wlasciciel; }
    public String getPotwierdzonoPrzez() { return potwierdzonoPrzez; }
    public void setPotwierdzonoPrzez(String potwierdzonoPrzez) { this.potwierdzonoPrzez = potwierdzonoPrzez; }
    public LocalDateTime getDataZlozenia() { return dataZlozenia; }
    public void setDataZlozenia(LocalDateTime dataZlozenia) { this.dataZlozenia = dataZlozenia; }
    public StatusWniosku getStatus() { return status; }
    public void setStatus(StatusWniosku status) { this.status = status; }
    public Long getOrganId() { return organId; }
    public void setOrganId(Long organId) { this.organId = organId; }
    public String getOrganNazwa() { return organNazwa; }
    public void setOrganNazwa(String organNazwa) { this.organNazwa = organNazwa; }
    public String getOrganAdres() { return organAdres; }
    public void setOrganAdres(String organAdres) { this.organAdres = organAdres; }
    public TytulPrzyznania getTytul() { return tytul; }
    public void setTytul(TytulPrzyznania tytul) { this.tytul = tytul; }
    public String getTytulOpis() { return tytulOpis; }
    public void setTytulOpis(String tytulOpis) { this.tytulOpis = tytulOpis; }
    public DaneOsobowe getWnioskodawca() { return wnioskodawca; }
    public void setWnioskodawca(DaneOsobowe wnioskodawca) { this.wnioskodawca = wnioskodawca; }
    public String getNumerDokumentuUprawniajacego() { return numerDokumentuUprawniajacego; }
    public void setNumerDokumentuUprawniajacego(String v) { this.numerDokumentuUprawniajacego = v; }
    public String getNumerEwidencyjnyPsp() { return numerEwidencyjnyPsp; }
    public void setNumerEwidencyjnyPsp(String v) { this.numerEwidencyjnyPsp = v; }
    public String getNumerLegitymacjiOsp() { return numerLegitymacjiOsp; }
    public void setNumerLegitymacjiOsp(String v) { this.numerLegitymacjiOsp = v; }
    public String getNumerLegitymacjiWeterana() { return numerLegitymacjiWeterana; }
    public void setNumerLegitymacjiWeterana(String v) { this.numerLegitymacjiWeterana = v; }
    public String getNumerLegitymacjiWeteranaPoszkodowanego() { return numerLegitymacjiWeteranaPoszkodowanego; }
    public void setNumerLegitymacjiWeteranaPoszkodowanego(String v) { this.numerLegitymacjiWeteranaPoszkodowanego = v; }
    public Adres getAdresKorespondencyjny() { return adresKorespondencyjny; }
    public void setAdresKorespondencyjny(Adres adres) { this.adresKorespondencyjny = adres; }
    public String getTelefon() { return telefon; }
    public void setTelefon(String telefon) { this.telefon = telefon; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public boolean isDotyczyCzlonkowRodziny() { return dotyczyCzlonkowRodziny; }
    public void setDotyczyCzlonkowRodziny(boolean v) { this.dotyczyCzlonkowRodziny = v; }
    public List<CzlonekRodziny> getCzlonkowieRodziny() { return czlonkowieRodziny; }
    public Boolean getOswiadczenieWladzaRodzicielska() { return oswiadczenieWladzaRodzicielska; }
    public void setOswiadczenieWladzaRodzicielska(Boolean v) { this.oswiadczenieWladzaRodzicielska = v; }
    public boolean isKlauzulaOdpowiedzialnosci() { return klauzulaOdpowiedzialnosci; }
    public void setKlauzulaOdpowiedzialnosci(boolean v) { this.klauzulaOdpowiedzialnosci = v; }
    public RodzajKarty getRodzajKarty() { return rodzajKarty; }
    public void setRodzajKarty(RodzajKarty rodzajKarty) { this.rodzajKarty = rodzajKarty; }
    public boolean isBrakUprawnieniaDoKartyElektronicznej() { return brakUprawnieniaDoKartyElektronicznej; }
    public void setBrakUprawnieniaDoKartyElektronicznej(boolean v) { this.brakUprawnieniaDoKartyElektronicznej = v; }
}
