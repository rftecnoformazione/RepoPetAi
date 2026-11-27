package it.rf.gestpet.service;

import it.rf.gestpet.model.Possiede;
import it.rf.gestpet.repository.ClienteRepository;
import it.rf.gestpet.repository.PetRepository;
import it.rf.gestpet.repository.PossiedeRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PossiedeService {

    @Autowired
    private PossiedeRepository possiedeRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private PetRepository petRepository;

    @Transactional
    public boolean cambiaProprietario(Long idPet, Long idCliente, LocalDate dataAssegnazione) {
        var pet = petRepository.findByIdPerCambioProprietario(idPet);
        var cliente = clienteRepository.findById(idCliente);
        if (cliente.isEmpty() || pet.isEmpty()) {
            throw new IllegalArgumentException("Seleziona un animale e un cliente esistenti.");
        }

        List<Possiede> attuali = possiedeRepository.findByPet_IdPetAndProprietarioTrue(idPet);
        if (attuali.size() == 1 && idCliente.equals(attuali.getFirst().getCliente().getIdCliente())) {
            return false;
        }

        attuali.forEach(assegnazione -> assegnazione.setProprietario(false));
        Possiede assegnazione = new Possiede();
        assegnazione.setPet(pet.get());
        assegnazione.setCliente(cliente.get());
        assegnazione.setDataAssegnazione(dataAssegnazione);
        assegnazione.setProprietario(true);
        possiedeRepository.save(assegnazione);
        return true;
    }

    public List<Possiede> findAll() {
        return possiedeRepository.findAll();
    }

    public Optional<Possiede> findById(Long idPossiede) {
        return possiedeRepository.findById(idPossiede);
    }
}
