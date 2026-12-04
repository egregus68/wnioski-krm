package pl.karta.wnioski.model;

/** Rodzaj wnioskowanej Karty (ust. 8). */
public enum RodzajKarty implements Slownik {
    TRADYCYJNA("Karta tradycyjna"),
    ELEKTRONICZNA("Karta elektroniczna");

    private final String nazwa;

    RodzajKarty(String nazwa) {
        this.nazwa = nazwa;
    }

    @Override
    public String getNazwa() {
        return nazwa;
    }
}
