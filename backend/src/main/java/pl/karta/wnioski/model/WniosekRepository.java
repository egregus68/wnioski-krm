package pl.karta.wnioski.model;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WniosekRepository extends JpaRepository<Wniosek, Long> {
    List<Wniosek> findAllByWlascicielOrderByDataZlozeniaDesc(String wlasciciel);

    Optional<Wniosek> findByIdAndWlasciciel(Long id, String wlasciciel);
}
