package pl.karta.wnioski.service;

public class NieZnalezionoException extends RuntimeException {
    public NieZnalezionoException(String message) {
        super(message);
    }
}
