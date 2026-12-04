package pl.karta.wnioski.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDate;

/** Członek rodziny objęty wnioskiem (ust. 6). */
@Entity
@Table(name = "czlonek_rodziny")
public class CzlonekRodziny {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "wniosek_id")
    private Wniosek wniosek;

    @Embedded
    private DaneOsobowe dane;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StanCywilny stanCywilny;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StopienPokrewienstwa stopienPokrewienstwa;

    /** Dziecko powyżej 18. roku życia uczące się w szkole lub uczelni (ust. 6 pkt 6). */
    private boolean uczySiePowyzej18;

    /** Oświadczenie o planowanym terminie ukończenia nauki (ust. 6 pkt 6). */
    private LocalDate planowanyTerminUkonczeniaNauki;

    /** Oświadczenie o całkowitej niezdolności do pracy lub niezdolności do samodzielnej egzystencji (ust. 6 pkt 7). */
    @Enumerated(EnumType.STRING)
    private Niezdolnosc niezdolnosc;

    public Long getId() { return id; }
    public Wniosek getWniosek() { return wniosek; }
    public void setWniosek(Wniosek wniosek) { this.wniosek = wniosek; }
    public DaneOsobowe getDane() { return dane; }
    public void setDane(DaneOsobowe dane) { this.dane = dane; }
    public StanCywilny getStanCywilny() { return stanCywilny; }
    public void setStanCywilny(StanCywilny stanCywilny) { this.stanCywilny = stanCywilny; }
    public StopienPokrewienstwa getStopienPokrewienstwa() { return stopienPokrewienstwa; }
    public void setStopienPokrewienstwa(StopienPokrewienstwa s) { this.stopienPokrewienstwa = s; }
    public boolean isUczySiePowyzej18() { return uczySiePowyzej18; }
    public void setUczySiePowyzej18(boolean uczySiePowyzej18) { this.uczySiePowyzej18 = uczySiePowyzej18; }
    public LocalDate getPlanowanyTerminUkonczeniaNauki() { return planowanyTerminUkonczeniaNauki; }
    public void setPlanowanyTerminUkonczeniaNauki(LocalDate d) { this.planowanyTerminUkonczeniaNauki = d; }
    public Niezdolnosc getNiezdolnosc() { return niezdolnosc; }
    public void setNiezdolnosc(Niezdolnosc niezdolnosc) { this.niezdolnosc = niezdolnosc; }
}
