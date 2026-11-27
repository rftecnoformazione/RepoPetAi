package it.rf.gestpet.controller;

import it.rf.gestpet.model.Dipendente;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class GestioneDipendentiController {

    static final String PERCORSO = "/gestione-dipendenti";

    @GetMapping(PERCORSO)
    public String area(@SessionAttribute(name = DipendenteController.SESSIONE_DIPENDENTE, required = false)
                       Dipendente dipendente,
                       Model model) {
        if (dipendente == null) {
            return "redirect:" + DipendenteController.LOGIN;
        }
        if (!DipendenteController.AMMINISTRATORE.equals(DipendenteController.categoria(dipendente))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        model.addAttribute("titolo", "Area gestione dipendenti");
        return "area-dipendente";
    }
}
