package it.rf.gestpet.service;

import it.rf.gestpet.model.Eroga;
import it.rf.gestpet.repository.ErogaRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ErogaService {

    @Autowired
    private ErogaRepository erogaRepository;

    public List<Eroga> findAll() {
        return erogaRepository.findAll();
    }

    public Optional<Eroga> findById(Long idErogazione) {
        return erogaRepository.findById(idErogazione);
    }
}
