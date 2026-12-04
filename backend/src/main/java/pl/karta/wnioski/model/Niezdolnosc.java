package pl.karta.wnioski.model;

/** Oświadczenie o niezdolności dziecka (ust. 6 pkt 7). */
public enum Niezdolnosc implements Slownik {
    CALKOWITA_NIEZDOLNOSC_DO_PRACY("Całkowita niezdolność do pracy"),
    NIEZDOLNOSC_DO_SAMODZIELNEJ_EGZYSTENCJI("Niezdolność do samodzielnej egzystencji");

    private final String nazwa;

    Niezdolnosc(String nazwa) {
        this.nazwa = nazwa;
    }

    @Override
    public String getNazwa() {
        return nazwa;
    }
}
