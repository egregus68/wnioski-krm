package pl.karta.wnioski.model;

/**
 * Tytuł, z jakiego ma zostać przyznana Karta (ust. 5 pkt 3).
 * Dla wybranych tytułów wymagany jest dodatkowy numer dokumentu (ust. 5 pkt 6 lit. a–d).
 */
public enum TytulPrzyznania implements Slownik {
    ZOLNIERZ("Żołnierz zawodowy / żołnierz rezerwy"),
    FUNKCJONARIUSZ("Funkcjonariusz służb mundurowych"),
    STRAZAK_PSP("Strażak Państwowej Straży Pożarnej"),
    STRAZAK_RATOWNIK_OSP("Strażak ratownik OSP"),
    WETERAN("Weteran"),
    WETERAN_POSZKODOWANY("Weteran poszkodowany"),
    EMERYT_RENCISTA("Emeryt / rencista"),
    INNY("Inny tytuł");

    private final String nazwa;

    TytulPrzyznania(String nazwa) {
        this.nazwa = nazwa;
    }

    @Override
    public String getNazwa() {
        return nazwa;
    }
}
