package it.rf.gestpet.repository;

import it.rf.gestpet.model.TipoServizio;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TipoServizioRepository extends JpaRepository<TipoServizio, Long> {
    @Query("""
            select tipo from TipoServizio tipo
            left join tipo.servizi servizio on servizio.ordine.idOrdine = :idOrdine
            where servizio.idServizio is null
            order by tipo.idTipoServizio
            """)
    List<TipoServizio> findNonInclusi(@Param("idOrdine") Long idOrdine);
}
