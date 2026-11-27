package it.rf.gestpet.repository;

import it.rf.gestpet.model.Dipendente;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DipendenteRepository extends JpaRepository<Dipendente, Long> {
    List<Dipendente> findTop2ByUserDipendenteIgnoreCase(String email);

    List<Dipendente> findByCategoria_NomeCategoriaIgnoreCaseAndDisponibilitaTrueOrderByCognomeDipendenteAscNomeDipendenteAsc(
            String categoria);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from Dipendente d where d.idDipendente = :id")
    Optional<Dipendente> trovaConBlocco(@Param("id") Long id);
}
