package it.rf.gestpet.service;

import it.rf.gestpet.model.Servizio;
import it.rf.gestpet.repository.ServizioRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ServizioService {

    @Autowired
    private ServizioRepository servizioRepository;

    public List<Servizio> findAll() {
        return servizioRepository.findAll();
    }

    public Optional<Servizio> findById(Long idServizio) {
        return servizioRepository.findById(idServizio);
    }
}
