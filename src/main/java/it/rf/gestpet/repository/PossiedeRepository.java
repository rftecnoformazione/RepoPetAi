package it.rf.gestpet.repository;

import it.rf.gestpet.model.Possiede;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PossiedeRepository extends JpaRepository<Possiede, Long> {
    List<Possiede> findByPet_IdPetAndProprietarioTrue(Long idPet);
}
