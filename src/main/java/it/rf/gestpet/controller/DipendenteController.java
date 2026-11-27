package it.rf.gestpet.controller;

import it.rf.gestpet.model.Dipendente;
import it.rf.gestpet.service.DipendenteService;
import it.rf.gestpet.service.ClienteService;
import it.rf.gestpet.service.PetService;
import it.rf.gestpet.service.PossiedeService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.util.Locale;
import java.util.UUID;
import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/dipendente")
public class DipendenteController {

    static final String SESSIONE_DIPENDENTE = "dipendente";
    static final String LOGIN = "/dipendente/login";
    static final String HOME = "/dipendente/home";
    static final String SEGRETERIA = "segreteria";
    static final String AMMINISTRATORE = "amministratore";
    static final String OPERATORE = "operatore";
    private static final String CAMBIO_PROPRIETARIO = "/cambio-proprietario";
    private static final String TOKEN_CAMBIO = "tokenCambioProprietario";

    @Autowired
    private DipendenteService dipendenteService;

    @Autowired
    private ClienteService clienteService;

    @Autowired
    private PetService petService;

    @Autowired
    private PossiedeService possiedeService;

    @GetMapping({"", "/login"})
    public String mostraLogin() {
        return "login-dipendente";
    }

    @PostMapping("/login")
    public String login(@RequestParam(defaultValue = "") String email,
                        @RequestParam(defaultValue = "") String password,
                        HttpServletRequest request, Model model) {
        Dipendente dipendente = dipendenteService.autentica(email, password).orElse(null);
        if (dipendente == null) {
            model.addAttribute("errore", "Email o password non valide.");
            return "login-dipendente";
        }

        String categoria = categoria(dipendente);
        if (!SEGRETERIA.equals(categoria) && !AMMINISTRATORE.equals(categoria) && !OPERATORE.equals(categoria)) {
            model.addAttribute("errore", "Nessuna area configurata per questa categoria.");
            return "login-dipendente";
        }

        HttpSession precedente = request.getSession(false);
        if (precedente != null) {
            precedente.invalidate();
        }
        HttpSession sessione = request.getSession();
        sessione.setAttribute(SESSIONE_DIPENDENTE, dipendente);
        return "redirect:" + HOME;
    }

    @GetMapping("/home")
    public String home(@SessionAttribute(name = SESSIONE_DIPENDENTE, required = false)
                       Dipendente dipendente) {
        if (dipendente == null) {
            return "redirect:" + LOGIN;
        }
        return OPERATORE.equals(categoria(dipendente)) ? "redirect:" + OrdiniController.LABORATORIO : "home-personale";
    }

    @GetMapping(CAMBIO_PROPRIETARIO)
    public String mostraCambioProprietario(HttpServletRequest request, Model model) {
        HttpSession sessione = sessionePersonale(request);
        if (sessione == null) {
            return "redirect:" + LOGIN;
        }
        if (sessione.getAttribute(TOKEN_CAMBIO) == null) {
            sessione.setAttribute(TOKEN_CAMBIO, UUID.randomUUID().toString());
        }
        model.addAttribute("tokenCambio", sessione.getAttribute(TOKEN_CAMBIO));
        model.addAttribute("animali", petService.findAll());
        model.addAttribute("clienti", clienteService.findAll());
        return "cambio-proprietario";
    }

    @PostMapping(CAMBIO_PROPRIETARIO)
    public String cambiaProprietario(@RequestParam(required = false) Long idPet,
                                    @RequestParam(required = false) Long idCliente,
                                    @RequestParam(defaultValue = "") String tokenCambio,
                                    HttpServletRequest request, RedirectAttributes redirect) {
        HttpSession sessione = sessionePersonale(request);
        if (sessione == null) {
            return "redirect:" + LOGIN;
        }
        if (!tokenCambio.equals(sessione.getAttribute(TOKEN_CAMBIO))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        try {
            if (idPet == null || idCliente == null) {
                throw new IllegalArgumentException("Seleziona un animale e un cliente.");
            }
            boolean cambiato = possiedeService.cambiaProprietario(idPet, idCliente, LocalDate.now());
            redirect.addFlashAttribute("messaggio", cambiato
                    ? "Proprietario aggiornato." : "Il cliente selezionato è già il proprietario.");
        } catch (IllegalArgumentException errore) {
            redirect.addFlashAttribute("messaggio", errore.getMessage());
        }
        return "redirect:/dipendente" + CAMBIO_PROPRIETARIO;
    }

    private HttpSession sessionePersonale(HttpServletRequest request) {
        HttpSession sessione = request.getSession(false);
        if (sessione == null || !(sessione.getAttribute(SESSIONE_DIPENDENTE) instanceof Dipendente dipendente)) {
            return null;
        }
        String ruolo = categoria(dipendente);
        if (!SEGRETERIA.equals(ruolo) && !AMMINISTRATORE.equals(ruolo)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return sessione;
    }

    @PostMapping("/logout")
    public String logout(HttpServletRequest request) {
        HttpSession sessione = request.getSession(false);
        if (sessione != null) {
            sessione.invalidate();
        }
        return "redirect:" + LOGIN;
    }

    static String categoria(Dipendente dipendente) {
        String nome = dipendente.getCategoria() == null ? null : dipendente.getCategoria().getNomeCategoria();
        return nome == null ? "" : nome.strip().toLowerCase(Locale.ROOT);
    }
}
