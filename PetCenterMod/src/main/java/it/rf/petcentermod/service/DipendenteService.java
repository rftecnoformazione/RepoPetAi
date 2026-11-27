package it.rf.petcentermod.service;

import java.sql.SQLIntegrityConstraintViolationException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import it.rf.petcentermod.dto.DipendenteRequest;
import it.rf.petcentermod.dto.DipendenteResponse;
import it.rf.petcentermod.model.Dipendente;
import it.rf.petcentermod.repository.DipendenteRepository;

@Service
public class DipendenteService {

    @Autowired
    private DipendenteRepository repository;

    public DipendenteResponse salvaDipendente(DipendenteRequest request)
            throws SQLIntegrityConstraintViolationException {

        try {

            Dipendente d = new Dipendente();

            d.setNomeDipendente(request.getNomeDipendente());
            d.setCognomeDipendente(request.getCognomeDipendente());
            d.setUserDipendente(request.getUserDipendente());
            d.setPswDipendente(request.getPswDipendente());
            d.setCfDipendente(request.getCfDipendente());

            Dipendente salvato = repository.saveAndFlush(d);

            return new DipendenteResponse(
                    salvato.getIdDipendente(),
                    salvato.getNomeDipendente(),
                    salvato.getCognomeDipendente(),
                    salvato.getUserDipendente(),
                    salvato.getCfDipendente()
            );

        } catch (DataIntegrityViolationException e) {

            String messaggio = e.getMostSpecificCause().getMessage();

            if (messaggio != null) {

                if (messaggio.contains("uk_dipendente_user")) {

                    throw new SQLIntegrityConstraintViolationException(
                            "Username già presente nel database.", e);
                }

                if (messaggio.contains("uk_dipendente_cf")) {

                    throw new SQLIntegrityConstraintViolationException(
                            "Codice fiscale già presente nel database.", e);
                }
            }

            throw new SQLIntegrityConstraintViolationException(
                    "Violazione dei vincoli di integrità del database.", e);
        }
    }
}