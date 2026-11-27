package it.rf.gestpet.service;

import it.rf.gestpet.model.TipoServizio;
import it.rf.gestpet.repository.TipoServizioRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TipoServizioService {

    @Autowired
    private TipoServizioRepository tipoServizioRepository;

    public List<TipoServizio> findAll() {
        return tipoServizioRepository.findAll();
    }

    public List<TipoServizio> findNonInclusi(Long idOrdine) {
        return tipoServizioRepository.findNonInclusi(idOrdine);
    }

    public Optional<TipoServizio> findById(Long idTipoServizio) {
        return tipoServizioRepository.findById(idTipoServizio);
    }
}
