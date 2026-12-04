package pl.karta.wnioski.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pl.karta.wnioski.dto.BladPola;
import pl.karta.wnioski.dto.OdpowiedzBledu;
import pl.karta.wnioski.service.BladWalidacjiException;
import pl.karta.wnioski.service.NieZnalezionoException;

import java.util.List;

@RestControllerAdvice
public class ObslugaBledow {

    private static final Logger log = LoggerFactory.getLogger(ObslugaBledow.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<OdpowiedzBledu> walidacja(MethodArgumentNotValidException e) {
        List<BladPola> bledy = e.getBindingResult().getFieldErrors().stream()
                .map(f -> new BladPola(f.getField(), f.getDefaultMessage()))
                .toList();
        return blad(HttpStatus.BAD_REQUEST, "Wniosek zawiera błędy", bledy);
    }

    @ExceptionHandler(BladWalidacjiException.class)
    public ResponseEntity<OdpowiedzBledu> walidacjaBiznesowa(BladWalidacjiException e) {
        return blad(HttpStatus.BAD_REQUEST, e.getMessage(), e.getBledy());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<OdpowiedzBledu> nieczytelne(HttpMessageNotReadableException e) {
        log.warn("Nieczytelne żądanie: {}", e.getMessage());
        return blad(HttpStatus.BAD_REQUEST, "Nieprawidłowy format danych wniosku", List.of());
    }

    @ExceptionHandler(NieZnalezionoException.class)
    public ResponseEntity<OdpowiedzBledu> nieZnaleziono(NieZnalezionoException e) {
        return blad(HttpStatus.NOT_FOUND, e.getMessage(), List.of());
    }

    private static ResponseEntity<OdpowiedzBledu> blad(HttpStatus status, String komunikat, List<BladPola> bledy) {
        return ResponseEntity.status(status).body(new OdpowiedzBledu(status.value(), komunikat, bledy));
    }
}
