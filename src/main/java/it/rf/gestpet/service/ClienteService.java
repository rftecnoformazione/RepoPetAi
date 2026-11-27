package it.rf.gestpet.service;

import it.rf.gestpet.model.Cliente;
import it.rf.gestpet.repository.ClienteRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClienteService {

    @Autowired
    private ClienteRepository clienteRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public List<Cliente> findAll() {
        return clienteRepository.findAll();
    }

    public Optional<Cliente> findById(Long idCliente) {
        return clienteRepository.findById(idCliente);
    }

    @Transactional(readOnly = true)
    public Optional<Cliente> autentica(String email, String password) {
        if (email.isBlank() || password.isBlank()) {
            return Optional.empty();
        }

        List<Cliente> clienti = clienteRepository.findTop2ByEmailClienteIgnoreCase(email.strip());
        if (clienti.size() != 1) {
            return Optional.empty();
        }

        Cliente cliente = clienti.getFirst();
        if (!password.equals(cliente.getPasswordCliente())) {
            return Optional.empty();
        }

        entityManager.detach(cliente);
        cliente.setPasswordCliente(null);
        return Optional.of(cliente);
    }
}
