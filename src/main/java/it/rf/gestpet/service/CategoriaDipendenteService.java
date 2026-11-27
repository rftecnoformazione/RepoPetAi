package it.rf.gestpet.service;

import it.rf.gestpet.model.CategoriaDipendente;
import it.rf.gestpet.repository.CategoriaDipendenteRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CategoriaDipendenteService {

    @Autowired
    private CategoriaDipendenteRepository categoriaDipendenteRepository;

    public List<CategoriaDipendente> findAll() {
        return categoriaDipendenteRepository.findAll();
    }

    public Optional<CategoriaDipendente> findById(Long idCategoria) {
        return categoriaDipendenteRepository.findById(idCategoria);
    }
}
