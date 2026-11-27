package it.rf.gestpet.service;

import it.rf.gestpet.model.Dipendente;
import it.rf.gestpet.repository.DipendenteRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DipendenteService {

    @Autowired
    private DipendenteRepository dipendenteRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public List<Dipendente> findAll() {
        return dipendenteRepository.findAll();
    }

    public Optional<Dipendente> findById(Long idDipendente) {
        return dipendenteRepository.findById(idDipendente);
    }

    @Transactional(readOnly = true)
    public Optional<Dipendente> autentica(String email, String password) {
        if (email.isBlank() || password.isBlank()) {
            return Optional.empty();
        }

        List<Dipendente> dipendenti = dipendenteRepository.findTop2ByUserDipendenteIgnoreCase(email.strip());
        if (dipendenti.size() != 1) {
            return Optional.empty();
        }

        Dipendente dipendente = dipendenti.getFirst();
        if (!password.equals(dipendente.getPasswordDipendente())) {
            return Optional.empty();
        }

        entityManager.detach(dipendente);
        dipendente.setPasswordDipendente(null);
        return Optional.of(dipendente);
    }
}
