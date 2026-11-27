package it.rf.gestpet.repository;

import it.rf.gestpet.model.Eroga;
import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ErogaRepository extends JpaRepository<Eroga, Long> {
    @EntityGraph(attributePaths = {"fascia", "dipendente"})
    List<Eroga> findByDataErogazione(LocalDate dataErogazione);

    @EntityGraph(attributePaths = {"fascia", "dipendente", "servizio", "servizio.tipoServizio"})
    List<Eroga> findByServizio_Ordine_IdOrdineOrderByFascia_OraInizioAsc(Long idOrdine);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Eroga e where e.servizio.ordine.idOrdine = :id")
    List<Eroga> trovaPerOrdineConBlocco(@Param("id") Long idOrdine);

}
