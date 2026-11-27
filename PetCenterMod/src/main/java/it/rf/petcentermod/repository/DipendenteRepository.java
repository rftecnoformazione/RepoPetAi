package it.rf.petcentermod.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import it.rf.petcentermod.model.Dipendente;

@Repository
public interface DipendenteRepository extends JpaRepository<Dipendente, Long> {

}
