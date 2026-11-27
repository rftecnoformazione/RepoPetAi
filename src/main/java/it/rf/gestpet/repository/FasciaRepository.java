package it.rf.gestpet.repository;

import it.rf.gestpet.model.Fascia;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FasciaRepository extends JpaRepository<Fascia, Long> {
    List<Fascia> findAllByOrderByOraInizioAsc();
}
