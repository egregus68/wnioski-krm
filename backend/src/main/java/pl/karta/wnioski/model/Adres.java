package pl.karta.wnioski.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** Adres do korespondencji wnioskodawcy (ust. 5 pkt 7). */
@Embeddable
public class Adres {

    @Column(name = "adr_ulica")
    private String ulica;
    @Column(name = "adr_nr_domu", nullable = false)
    private String nrDomu;
    @Column(name = "adr_nr_lokalu")
    private String nrLokalu;
    @Column(name = "adr_kod_pocztowy", nullable = false)
    private String kodPocztowy;
    @Column(name = "adr_miejscowosc", nullable = false)
    private String miejscowosc;
    @Column(name = "adr_kraj", nullable = false)
    private String kraj;

    public String getUlica() { return ulica; }
    public void setUlica(String ulica) { this.ulica = ulica; }
    public String getNrDomu() { return nrDomu; }
    public void setNrDomu(String nrDomu) { this.nrDomu = nrDomu; }
    public String getNrLokalu() { return nrLokalu; }
    public void setNrLokalu(String nrLokalu) { this.nrLokalu = nrLokalu; }
    public String getKodPocztowy() { return kodPocztowy; }
    public void setKodPocztowy(String kodPocztowy) { this.kodPocztowy = kodPocztowy; }
    public String getMiejscowosc() { return miejscowosc; }
    public void setMiejscowosc(String miejscowosc) { this.miejscowosc = miejscowosc; }
    public String getKraj() { return kraj; }
    public void setKraj(String kraj) { this.kraj = kraj; }
}
