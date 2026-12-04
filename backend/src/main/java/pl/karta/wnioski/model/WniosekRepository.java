package pl.karta.wnioski.model;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WniosekRepository extends JpaRepository<Wniosek, Long> {
    List<Wniosek> findAllByOrderByDataZlozeniaDesc();
}
