package it.rf.gestpet.controller;

import it.rf.gestpet.model.Cliente;
import it.rf.gestpet.service.PetService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class ClienteController {

    @Autowired
    private PetService petService;

    @PostMapping("/cliente/logout")
    public String logout(HttpServletRequest request) {
        HttpSession sessione = request.getSession(false);
        if (sessione != null) {
            sessione.invalidate();
        }
        return "redirect:" + MainController.LOGIN_CLIENTE;
    }

    @GetMapping("/cliente/home")
    public String home(HttpSession sessione) {
        Cliente cliente = (Cliente) sessione.getAttribute("cliente");
        if (cliente == null) {
            return "redirect:/cliente/login";
        }
        return "home-cliente";
    }

    @GetMapping("/cliente/animali")
    public String animali(HttpSession sessione, Model model) {
        Cliente cliente = (Cliente) sessione.getAttribute("cliente");
        if (cliente == null) {
            return "redirect:/cliente/login";
        }

        model.addAttribute("animali", petService.findPossedutiDa(cliente.getIdCliente()));
        return "animali-posseduti";
    }
}
