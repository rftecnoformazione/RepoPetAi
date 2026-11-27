package it.rf.gestpet.controller;

import it.rf.gestpet.model.Cliente;
import it.rf.gestpet.service.ClienteService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class MainController {

    static final String LOGIN_CLIENTE = "/cliente/login";

    @Autowired
    private ClienteService clienteService;

    @GetMapping("/")
    public String homePubblica() {
        return "home-pubblica";
    }

    @GetMapping(LOGIN_CLIENTE)
    public String loginCliente() {
        return "login-cliente";
    }

    @PostMapping(LOGIN_CLIENTE)
    public String autenticaCliente(@RequestParam(defaultValue = "") String email,
                                   @RequestParam(defaultValue = "") String password,
                                   HttpServletRequest request, HttpSession sessione, Model model) {
        Cliente cliente = clienteService.autentica(email, password).orElse(null);
        if (cliente == null) {
            model.addAttribute("errore", "Email o password non valide.");
            return "login-cliente";
        }

        request.changeSessionId();
        sessione.setAttribute("cliente", cliente);
        return "redirect:/cliente/home";
    }
}
