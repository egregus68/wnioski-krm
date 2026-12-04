package pl.karta.wnioski.service;

import pl.karta.wnioski.dto.BladPola;

import java.util.List;

public class BladWalidacjiException extends RuntimeException {

    private final List<BladPola> bledy;

    public BladWalidacjiException(List<BladPola> bledy) {
        super("Wniosek zawiera błędy");
        this.bledy = List.copyOf(bledy);
    }

    public List<BladPola> getBledy() {
        return bledy;
    }
}
