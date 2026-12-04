package pl.karta.wnioski.model;

/** Rodzaj dokumentu potwierdzającego tożsamość – gdy nie nadano numeru PESEL. */
public enum TypDokumentu implements Slownik {
    DOWOD_OSOBISTY("Dowód osobisty"),
    PASZPORT("Paszport"),
    KARTA_POBYTU("Karta pobytu"),
    INNY("Inny dokument tożsamości");

    private final String nazwa;

    TypDokumentu(String nazwa) {
        this.nazwa = nazwa;
    }

    @Override
    public String getNazwa() {
        return nazwa;
    }
}
