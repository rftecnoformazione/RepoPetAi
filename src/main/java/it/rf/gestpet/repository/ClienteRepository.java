package it.rf.gestpet.repository;

import it.rf.gestpet.model.Cliente;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    List<Cliente> findTop2ByEmailClienteIgnoreCase(String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Cliente c where c.idCliente = :id")
    Optional<Cliente> trovaConBlocco(@Param("id") Long id);
}
