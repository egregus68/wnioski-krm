package pl.karta.wnioski.dto;

import java.util.List;

public record OdpowiedzBledu(int status, String komunikat, List<BladPola> bledy) {
}
