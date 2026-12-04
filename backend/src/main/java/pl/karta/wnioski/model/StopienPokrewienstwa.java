package pl.karta.wnioski.model;

/** Stopień pokrewieństwa członka rodziny w stosunku do wnioskodawcy (ust. 6 pkt 4). */
public enum StopienPokrewienstwa implements Slownik {
    MALZONEK("Małżonek / małżonka"),
    DZIECKO("Dziecko (w rozumieniu art. 4 pkt 7)"),
    RODZIC("Rodzic"),
    INNY("Inny");

    private final String nazwa;

    StopienPokrewienstwa(String nazwa) {
        this.nazwa = nazwa;
    }

    @Override
    public String getNazwa() {
        return nazwa;
    }
}
