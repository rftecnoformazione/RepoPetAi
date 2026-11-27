package it.rf.gestpet.service;

import it.rf.gestpet.model.Pet;
import it.rf.gestpet.repository.PetRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PetService {

    @Autowired
    private PetRepository petRepository;

    public List<Pet> findAll() {
        return petRepository.findAll();
    }

    public Optional<Pet> findById(Long idPet) {
        return petRepository.findById(idPet);
    }

    public List<Pet> findPossedutiDa(Long idCliente) {
        return petRepository.findPossedutiDa(idCliente);
    }
}
