package it.rf.gestpet.repository;

import it.rf.gestpet.model.Pet;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PetRepository extends JpaRepository<Pet, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Pet p where p.idPet = :idPet")
    Optional<Pet> findByIdPerCambioProprietario(@Param("idPet") Long idPet);

    @Query("""
            select p.pet from Possiede p
            where p.cliente.idCliente = :idCliente and p.proprietario = true
            order by p.pet.nomePet, p.pet.idPet
            """)
    List<Pet> findPossedutiDa(@Param("idCliente") Long idCliente);
}
