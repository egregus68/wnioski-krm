package pl.karta.wnioski.model;

public enum StanCywilny implements Slownik {
    KAWALER_PANNA("Kawaler / panna"),
    ZONATY_ZAMEZNA("Żonaty / zamężna"),
    ROZWIEDZIONY("Rozwiedziony / rozwiedziona"),
    WDOWIEC_WDOWA("Wdowiec / wdowa"),
    SEPARACJA("W separacji");

    private final String nazwa;

    StanCywilny(String nazwa) {
        this.nazwa = nazwa;
    }

    @Override
    public String getNazwa() {
        return nazwa;
    }
}
