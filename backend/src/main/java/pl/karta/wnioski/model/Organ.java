package pl.karta.wnioski.model;

import jakarta.persistence.*;

/** Organ właściwy do przyznania Karty (ust. 5 pkt 1–2), wybierany z listy w formularzu. */
@Entity
@Table(name = "organ")
public class Organ {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nazwa;

    @Column(nullable = false, length = 500)
    private String adres;

    /** Organy nieaktywne nie są pokazywane w formularzu, ale zostają w złożonych wnioskach. */
    @Column(nullable = false)
    private boolean aktywny = true;

    protected Organ() {
    }

    public Organ(String nazwa, String adres) {
        this.nazwa = nazwa;
        this.adres = adres;
    }

    public Long getId() { return id; }
    public String getNazwa() { return nazwa; }
    public void setNazwa(String nazwa) { this.nazwa = nazwa; }
    public String getAdres() { return adres; }
    public void setAdres(String adres) { this.adres = adres; }
    public boolean isAktywny() { return aktywny; }
    public void setAktywny(boolean aktywny) { this.aktywny = aktywny; }
}
