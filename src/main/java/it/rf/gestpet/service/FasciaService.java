package it.rf.gestpet.service;

import it.rf.gestpet.model.Fascia;
import it.rf.gestpet.repository.FasciaRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class FasciaService {

    @Autowired
    private FasciaRepository fasciaRepository;

    public List<Fascia> findAll() {
        return fasciaRepository.findAll();
    }

    public Optional<Fascia> findById(Long idFascia) {
        return fasciaRepository.findById(idFascia);
    }
}
