package pl.karta.wnioski.web;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pl.karta.wnioski.dto.WniosekRequest;
import pl.karta.wnioski.model.Wniosek;
import pl.karta.wnioski.service.WniosekService;

import java.util.List;

@RestController
@RequestMapping("/api/wnioski")
public class WniosekController {

    private final WniosekService service;

    public WniosekController(WniosekService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Wniosek> zloz(@Valid @RequestBody WniosekRequest request) {
        Wniosek w = service.zloz(request);
        var location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(w.getId()).toUri();
        return ResponseEntity.created(location).body(w);
    }

    @GetMapping
    public List<Wniosek> lista() {
        return service.lista();
    }

    @GetMapping("/{id}")
    public Wniosek pobierz(@PathVariable Long id) {
        return service.pobierz(id);
    }
}
