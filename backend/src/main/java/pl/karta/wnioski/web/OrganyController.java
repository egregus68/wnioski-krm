package pl.karta.wnioski.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.karta.wnioski.model.Organ;
import pl.karta.wnioski.model.OrganRepository;

import java.util.List;

/** Lista aktywnych organów właściwych do przyznania Karty. */
@RestController
@RequestMapping("/api/organy")
public class OrganyController {

    private final OrganRepository repository;

    public OrganyController(OrganRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Organ> lista() {
        return repository.findAllByAktywnyTrueOrderByNazwaAsc();
    }
}
