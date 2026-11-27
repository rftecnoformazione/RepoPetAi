package it.rf.gestpet.repository;

import it.rf.gestpet.model.Ordine;
import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrdineRepository extends JpaRepository<Ordine, Long> {
    @EntityGraph(attributePaths = {"cliente", "pet", "statoOrdine"})
    List<Ordine> findByDataErogazioneServiziOrderByIdOrdineAsc(LocalDate dataErogazione);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Ordine o where o.idOrdine = :id")
    Optional<Ordine> trovaConBlocco(@Param("id") Long id);

    @Query("""
            select o from Ordine o left join o.statoOrdine s
            where o.cliente.idCliente = :cliente
              and (s.idStatoOrdine is null or s.nomeStatoOrdine is null or s.nomeStatoOrdine <> :concluso)
            order by o.idOrdine desc
            """)
    List<Ordine> trovaAperti(@Param("cliente") Long idCliente, @Param("concluso") String concluso);

    @EntityGraph(attributePaths = {"cliente", "pet", "statoOrdine"})
    @Query("""
            select o from Ordine o join o.statoOrdine s
            where s.nomeStatoOrdine = :stato
              and (:data is null or o.dataErogazioneServizi = :data)
            order by o.dataErogazioneServizi, o.oraInizio, o.idOrdine
            """)
    List<Ordine> cercaPerStato(@Param("stato") String stato, @Param("data") LocalDate data);

    @EntityGraph(attributePaths = {"cliente", "pet", "statoOrdine"})
    @Query("""
            select o from Ordine o join o.statoOrdine stato
            where stato.nomeStatoOrdine in :stati and exists (
                select e.idErogazione from Eroga e
                where e.servizio.ordine = o and e.dipendente.idDipendente = :operatore
            )
            order by o.dataErogazioneServizi, o.oraInizio, o.idOrdine
            """)
    List<Ordine> trovaAssegnati(@Param("operatore") Long idOperatore, @Param("stati") List<String> stati);
}
