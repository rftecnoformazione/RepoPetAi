package it.rf.gestpet.repository;

import it.rf.gestpet.model.StatoOrdine;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StatoOrdineRepository extends JpaRepository<StatoOrdine, Long> {
    Optional<StatoOrdine> findFirstByNomeStatoOrdineOrderByIdStatoOrdineAsc(String nomeStatoOrdine);
}
