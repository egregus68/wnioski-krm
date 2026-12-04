package pl.karta.wnioski.model;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrganRepository extends JpaRepository<Organ, Long> {
    List<Organ> findAllByAktywnyTrueOrderByNazwaAsc();

    Optional<Organ> findByIdAndAktywnyTrue(Long id);
}
