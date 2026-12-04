package pl.karta.wnioski.model;

public enum StatusWniosku implements Slownik {
    ZLOZONY("Złożony"),
    W_REALIZACJI("W realizacji"),
    ROZPATRZONY("Rozpatrzony");

    private final String nazwa;

    StatusWniosku(String nazwa) {
        this.nazwa = nazwa;
    }

    @Override
    public String getNazwa() {
        return nazwa;
    }
}
