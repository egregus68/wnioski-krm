package pl.karta.wnioski.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.karta.wnioski.dto.PozycjaSlownika;
import pl.karta.wnioski.model.*;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Słowniki wykorzystywane przez formularz wniosku. */
@RestController
@RequestMapping("/api/slowniki")
public class SlownikiController {

    @GetMapping
    public Map<String, Object> slowniki() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("tytuly", pozycje(TytulPrzyznania.values()));
        m.put("typyDokumentow", pozycje(TypDokumentu.values()));
        m.put("stanyCywilne", pozycje(StanCywilny.values()));
        m.put("stopniePokrewienstwa", pozycje(StopienPokrewienstwa.values()));
        m.put("niezdolnosci", pozycje(Niezdolnosc.values()));
        m.put("rodzajeKarty", pozycje(RodzajKarty.values()));
        m.put("statusy", pozycje(StatusWniosku.values()));
        m.put("klauzula", Wniosek.KLAUZULA);
        return m;
    }

    private static List<PozycjaSlownika> pozycje(Slownik[] wartosci) {
        return Arrays.stream(wartosci).map(s -> new PozycjaSlownika(s.name(), s.getNazwa())).toList();
    }
}
