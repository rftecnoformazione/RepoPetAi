package it.rf.gestpet.controller;

import it.rf.gestpet.model.Cliente;
import it.rf.gestpet.model.Dipendente;
import it.rf.gestpet.model.Ordine;
import it.rf.gestpet.model.Pet;
import it.rf.gestpet.service.ClienteService;
import it.rf.gestpet.service.OrdineService;
import it.rf.gestpet.service.PetService;
import it.rf.gestpet.service.TipoServizioService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.WebUtils;

@Controller
public class OrdiniController {

    static final String PERCORSO = "/ordini";
    private static final String NUOVO = PERCORSO + "/nuovo";
    private static final String MODIFICA = PERCORSO + "/modifica";
    static final String LABORATORIO = PERCORSO + "/laboratorio";
    private static final String TOKEN_ORDINE = "tokenOrdine";
    private static final String SCELTE_ORDINE = "scelteOrdine";

    private final ClienteService clienteService;
    private final PetService petService;
    private final TipoServizioService tipoServizioService;
    private final OrdineService ordineService;

    public OrdiniController(ClienteService clienteService, PetService petService,
                            TipoServizioService tipoServizioService, OrdineService ordineService) {
        this.clienteService = clienteService;
        this.petService = petService;
        this.tipoServizioService = tipoServizioService;
        this.ordineService = ordineService;
    }

    @GetMapping(PERCORSO)
    public String area(@SessionAttribute(name = DipendenteController.SESSIONE_DIPENDENTE, required = false)
                       Dipendente dipendente) {
        return mostraPagina(dipendente, "area-ordini");
    }

    @GetMapping(NUOVO)
    public String nuovo(@SessionAttribute(name = DipendenteController.SESSIONE_DIPENDENTE, required = false)
                        Dipendente dipendente,
                        @RequestParam(required = false) Long idCliente,
                        @RequestParam(required = false) Long idPet,
                        @RequestParam(required = false) String dataErogazione,
                        @RequestParam(required = false) String oraArrivo,
                        @RequestParam(required = false) Long idBozza,
                        @RequestParam(required = false) Long idFasciaProposta,
                        @RequestParam(required = false) Long idTipoProposto,
                        @RequestParam(defaultValue = "false") boolean ricomincia,
                        HttpServletRequest request, Model model) {
        String pagina = mostraPagina(dipendente, "nuovo-ordine");
        if (dipendente == null) {
            return pagina;
        }

        HttpSession sessione = request.getSession(false);
        synchronized (WebUtils.getSessionMutex(sessione)) {
            Scelte scelte = (Scelte) sessione.getAttribute(SCELTE_ORDINE);
            if (scelte == null || ricomincia) {
                scelte = new Scelte(null, null, null, null, null, null);
            }
            if (idBozza != null) {
                var bozza = ordineService.findById(idBozza);
                if (bozza.isPresent() && !OrdineService.haStato(bozza.get(), OrdineService.STATO_IN_PREPARAZIONE)) {
                    Ordine ordine = bozza.get();
                    model.addAttribute("ordineConsultato", ordine);
                    model.addAttribute("clienteScelto", ordine.getCliente());
                    model.addAttribute("animaleScelto", ordine.getPet());
                    model.addAttribute("operatoreScelto", ordineService.operatoreAssegnato(idBozza).orElse(null));
                    model.addAttribute("prenotazioni", ordineService.prenotazioni(idBozza));
                    return pagina;
                }
                if (bozza.isPresent() && bozza.get().getCliente() != null) {
                    Ordine ordine = bozza.get();
                    scelte = new Scelte(ordine.getCliente().getIdCliente(), ordine.getPet().getIdPet(),
                            ordine.getDataErogazioneServizi(), ordine.getOraInizio(), null, ordine.getIdOrdine());
                } else {
                    model.addAttribute("erroreOrdine", "L'ordine non è più in preparazione.");
                }
            }
            if (scelte.idOrdine() == null) {
                if (idCliente != null) {
                    scelte = new Scelte(idCliente, idPet, null, null, null, null);
                }
                if (dataErogazione != null && scelte.idPet() != null) {
                    try {
                        LocalDate data = LocalDate.parse(dataErogazione);
                        if (data.getYear() < 1000 || data.getYear() > 9999) {
                            throw new DateTimeParseException("Data fuori intervallo", dataErogazione, 0);
                        }
                        LocalTime arrivo = leggiArrivo(oraArrivo, model);
                        scelte = new Scelte(scelte.idCliente(), scelte.idPet(), data, arrivo, null, null);
                    } catch (DateTimeParseException errore) {
                        scelte = new Scelte(scelte.idCliente(), scelte.idPet(), null, null, null, null);
                        model.addAttribute("erroreOrdine", "Inserisci una data di erogazione valida.");
                    }
                }
            } else if (scelte.idOperatore() == null && oraArrivo != null) {
                scelte = new Scelte(scelte.idCliente(), scelte.idPet(), scelte.data(),
                        leggiArrivo(oraArrivo, model), null, scelte.idOrdine());
            }
            scelte = caricaPagina(scelte, model);
            if (idFasciaProposta != null && idTipoProposto != null
                    && model.asMap().get("fascePrenotabili") instanceof List<?> proposte) {
                mostraProposta(proposte, idFasciaProposta, idTipoProposto, model);
            }
            sessione.setAttribute(SCELTE_ORDINE, scelte);
            aggiungiToken(sessione, model);
        }
        return pagina;
    }

    private LocalTime leggiArrivo(String valore, Model model) {
        try {
            LocalTime arrivo = valore == null ? null : LocalTime.parse(valore);
            if (arrivo != null && ordineService.fasce().stream()
                    .anyMatch(fascia -> arrivo.equals(fascia.getOraInizio()))) {
                return arrivo;
            }
        } catch (DateTimeParseException errore) {
            // Il valore deve coincidere con l'inizio di una fascia di lavoro.
        }
        model.addAttribute("erroreOrdine", "Seleziona un orario di arrivo tra quelli disponibili.");
        return null;
    }

    private Scelte caricaPagina(Scelte scelte, Model model) {
        var cliente = scelte.idCliente() == null ? Optional.<Cliente>empty()
                : clienteService.findById(scelte.idCliente());
        if (cliente.isEmpty()) {
            model.addAttribute("clienti", clienteService.findAll());
            return new Scelte(null, null, null, null, null, null);
        }

        model.addAttribute("clienteScelto", cliente.get());
        if (scelte.idOrdine() != null) {
            var bozza = ordineService.findById(scelte.idOrdine())
                    .filter(ordine -> OrdineService.haStato(ordine, OrdineService.STATO_IN_PREPARAZIONE));
            if (bozza.isPresent()) {
                return mostraBozza(scelte, bozza.get(), model);
            }
            model.addAttribute("erroreOrdine", "L'ordine non è più in preparazione.");
            scelte = new Scelte(scelte.idCliente(), null, null, null, null, null);
        }

        var aperto = ordineService.ordineAperto(scelte.idCliente());
        if (aperto.isPresent()) {
            model.addAttribute("ordineAperto", aperto.get());
            return new Scelte(scelte.idCliente(), null, null, null, null, null);
        }
        List<Pet> animali = petService.findPossedutiDa(scelte.idCliente());
        Long idPet = scelte.idPet();
        var animale = animali.stream().filter(pet -> pet.getIdPet().equals(idPet)).findFirst();
        if (animale.isEmpty()) {
            model.addAttribute("animali", animali);
            return new Scelte(scelte.idCliente(), null, null, null, null, null);
        }
        model.addAttribute("animaleScelto", animale.get());
        model.addAttribute("orariArrivo", ordineService.fasce());
        model.addAttribute("dataErogazione", scelte.data());
        if (scelte.arrivo() != null) {
            mostraOperatori(ordineService.calendario(scelte.data()), scelte.arrivo(), model);
        }
        return scelte;
    }

    private Scelte mostraBozza(Scelte scelte, Ordine ordine, Model model) {
        LocalTime arrivo = ordine.getOraInizio() == null ? scelte.arrivo() : ordine.getOraInizio();
        var calendario = ordineService.calendario(scelte.data());
        var tipi = tipoServizioService.findNonInclusi(scelte.idOrdine());
        var operatore = ordineService.operatoreAssegnato(scelte.idOrdine()).orElseGet(() -> ordineService.operatori().stream()
                .filter(voce -> voce.getIdDipendente().equals(scelte.idOperatore()))
                .filter(voce -> arrivo != null && calendario.puoIniziare(voce, tipi, arrivo))
                .findFirst().orElse(null));
        model.addAttribute("animaleScelto", ordine.getPet());
        model.addAttribute("ordineInPreparazione", ordine);
        model.addAttribute("operatoreScelto", operatore);
        model.addAttribute("dataErogazione", scelte.data());
        if (operatore == null || arrivo == null) {
            operatore = null;
            model.addAttribute("operatoreScelto", null);
            if (ordine.getOraInizio() == null) {
                model.addAttribute("orariArrivo", calendario.fasce());
            }
            if (arrivo != null) {
                mostraOperatori(calendario, arrivo, model);
            }
        } else {
            LocalTime prossimoInizio = OrdineService.prossimoInizio(ordine);
            model.addAttribute("fascePrenotabili",
                    calendario.opzioniPerFascia(operatore, tipi, prossimoInizio).stream()
                            .filter(voce -> voce.fascia().getOraInizio().equals(prossimoInizio)).toList());
            model.addAttribute("prenotazioni", ordineService.prenotazioni(scelte.idOrdine()));
        }
        return new Scelte(scelte.idCliente(), scelte.idPet(), scelte.data(), arrivo,
                operatore == null ? null : operatore.getIdDipendente(), scelte.idOrdine());
    }

    private void mostraOperatori(OrdineService.Calendario calendario, LocalTime arrivo, Model model) {
        var tipi = tipoServizioService.findAll();
        model.addAttribute("oraArrivoScelta", arrivo);
        model.addAttribute("calendario", calendario);
        model.addAttribute("operatori", ordineService.operatori().stream()
                .filter(operatore -> calendario.puoIniziare(operatore, tipi, arrivo)).toList());
    }

    private void mostraProposta(List<?> proposte, Long idFascia, Long idTipo, Model model) {
        for (Object voce : proposte) {
            var fascia = (OrdineService.FasciaPrenotabile) voce;
            if (idFascia.equals(fascia.fascia().getIdFascia())) {
                var servizio = fascia.servizi().stream()
                        .filter(opzione -> idTipo.equals(opzione.tipo().getIdTipoServizio())).findFirst();
                if (servizio.isPresent()) {
                    model.addAttribute("fasciaProposta", fascia.fascia());
                    model.addAttribute("servizioProposto", servizio.get());
                    return;
                }
                break;
            }
        }
        model.addAttribute("fasciaOccupata", "Il servizio selezionato non è più prenotabile in questa fascia.");
    }

    @PostMapping(NUOVO)
    public String aggiorna(@SessionAttribute(name = DipendenteController.SESSIONE_DIPENDENTE, required = false)
                           Dipendente dipendente,
                           @RequestParam String azione,
                           @RequestParam(defaultValue = "") String tokenOrdine,
                           @RequestParam(required = false) Long idOperatore,
                           @RequestParam(required = false) Long idTipo,
                           @RequestParam(required = false) Long idFascia,
                           @RequestParam(required = false) Long idServizio,
                           @RequestParam(defaultValue = "") String prezzo,
                           HttpServletRequest request, RedirectAttributes redirect) {
        String pagina = mostraPagina(dipendente, "nuovo-ordine");
        if (dipendente == null) {
            return pagina;
        }

        HttpSession sessione = request.getSession(false);
        synchronized (WebUtils.getSessionMutex(sessione)) {
            verificaToken(sessione, tokenOrdine);
            Scelte scelte = (Scelte) sessione.getAttribute(SCELTE_ORDINE);
            if (scelte == null || scelte.data() == null) {
                return "redirect:" + NUOVO;
            }
            try {
                switch (azione) {
                    case "operatore" -> {
                        if (scelte.idOperatore() != null || idOperatore == null || scelte.arrivo() == null) {
                            throw new IllegalArgumentException("Seleziona un operatore.");
                        }
                        Long idOrdine = scelte.idOrdine();
                        if (idOrdine == null) {
                            idOrdine = ordineService.prepara(scelte.idCliente(), scelte.idPet(), scelte.data(),
                                    scelte.arrivo(), idOperatore);
                        } else {
                            ordineService.verificaArrivoBozza(idOrdine, idOperatore, scelte.arrivo());
                        }
                        sessione.setAttribute(SCELTE_ORDINE,
                                new Scelte(scelte.idCliente(), scelte.idPet(), scelte.data(), scelte.arrivo(), idOperatore, idOrdine));
                    }
                    case "aggiungi" -> {
                        if (scelte.idOrdine() == null || scelte.idOperatore() == null || idTipo == null || idFascia == null) {
                            throw new IllegalArgumentException("Seleziona un servizio e una fascia.");
                        }
                        String prezzoInserito = prezzo.strip();
                        if (!prezzoInserito.matches("[0-9]{1,10}([,.][0-9]{1,2})?")) {
                            throw new IllegalArgumentException("Inserisci un prezzo valido per il servizio.");
                        }
                        ordineService.aggiungiServizio(scelte.idOrdine(), scelte.idOperatore(), idTipo, idFascia,
                                new BigDecimal(prezzoInserito.replace(',', '.')).setScale(2));
                    }
                    case "rimuovi" -> {
                        if (scelte.idOrdine() == null || idServizio == null) {
                            throw new IllegalArgumentException("Nessun servizio selezionato.");
                        }
                        ordineService.rimuoviUltimoServizio(scelte.idOrdine(), idServizio);
                    }
                    case "completa" -> {
                        if (scelte.idOrdine() == null) {
                            throw new IllegalArgumentException("Prenota almeno un servizio per completare l'ordine.");
                        }
                        ordineService.invia(scelte.idOrdine());
                        redirect.addFlashAttribute("ordineCompletato", scelte.idOrdine());
                        sessione.removeAttribute(SCELTE_ORDINE);
                        sessione.removeAttribute(TOKEN_ORDINE);
                        return "redirect:" + PERCORSO;
                    }
                    default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
                }
                sessione.removeAttribute(TOKEN_ORDINE);
            } catch (OrdineService.FasciaOccupataException errore) {
                redirect.addFlashAttribute("fasciaOccupata", errore.getMessage());
            } catch (IllegalArgumentException errore) {
                redirect.addFlashAttribute("erroreOrdine", errore.getMessage());
            }
        }
        return "redirect:" + NUOVO;
    }

    private record Scelte(Long idCliente, Long idPet, LocalDate data, LocalTime arrivo, Long idOperatore, Long idOrdine) {
    }

    @GetMapping(MODIFICA)
    public String modifica(@SessionAttribute(name = DipendenteController.SESSIONE_DIPENDENTE, required = false)
                           Dipendente dipendente,
                           @RequestParam(defaultValue = "") String dataErogazione,
                           @RequestParam(defaultValue = "") String stato,
                           HttpServletRequest request, Model model) {
        String pagina = mostraPagina(dipendente, "modifica-ordine");
        if (dipendente == null) {
            return pagina;
        }
        aggiungiToken(request.getSession(false), model);
        model.addAttribute("statiOrdine", OrdineService.STATI);
        if (dataErogazione.isEmpty() && stato.isEmpty()) {
            return pagina;
        }
        if (!stato.isEmpty() && !OrdineService.STATI.contains(stato)) {
            model.addAttribute("erroreRicerca", "Seleziona uno stato valido.");
            return pagina;
        }

        try {
            LocalDate data = dataErogazione.isEmpty() ? null : LocalDate.parse(dataErogazione);
            if (data != null && (data.getYear() < 1000 || data.getYear() > 9999)) {
                throw new DateTimeParseException("Data fuori intervallo", dataErogazione, 0);
            }
            model.addAttribute("dataCercata", data);
            model.addAttribute("statoCercato", stato);
            model.addAttribute("ordini", stato.isEmpty()
                    ? ordineService.findPerDataErogazione(data) : ordineService.cercaPerStato(stato, data));
        } catch (DateTimeParseException errore) {
            model.addAttribute("erroreRicerca", "Inserisci una data di erogazione valida.");
        }
        return pagina;
    }

    @PostMapping(MODIFICA + "/elimina-bozza")
    public String eliminaBozza(@SessionAttribute(name = DipendenteController.SESSIONE_DIPENDENTE, required = false)
                              Dipendente dipendente, @RequestParam Long idOrdine,
                              @RequestParam String tokenOrdine, HttpServletRequest request, RedirectAttributes redirect) {
        String pagina = mostraPagina(dipendente, "modifica-ordine");
        if (dipendente == null) {
            return pagina;
        }
        HttpSession sessione = request.getSession(false);
        synchronized (WebUtils.getSessionMutex(sessione)) {
            verificaToken(sessione, tokenOrdine);
            try {
                ordineService.eliminaBozza(idOrdine);
                Scelte scelte = (Scelte) sessione.getAttribute(SCELTE_ORDINE);
                if (scelte != null && idOrdine.equals(scelte.idOrdine())) {
                    sessione.removeAttribute(SCELTE_ORDINE);
                }
                sessione.removeAttribute(TOKEN_ORDINE);
                redirect.addFlashAttribute("esitoRicerca", "Bozza eliminata.");
            } catch (IllegalArgumentException errore) {
                redirect.addFlashAttribute("erroreRicerca", errore.getMessage());
            }
        }
        redirect.addAttribute("stato", OrdineService.STATO_IN_PREPARAZIONE);
        return "redirect:" + MODIFICA;
    }

    @GetMapping(LABORATORIO)
    public String laboratorio(@SessionAttribute(name = DipendenteController.SESSIONE_DIPENDENTE, required = false)
                              Dipendente dipendente, HttpServletRequest request, Model model) {
        if (dipendente == null) {
            return "redirect:" + DipendenteController.LOGIN;
        }
        verificaOperatore(dipendente);
        aggiungiToken(request.getSession(false), model);
        model.addAttribute("ordiniLaboratorio", ordineService.ordiniOperatore(dipendente.getIdDipendente()));
        return "ordini-laboratorio";
    }

    @PostMapping(LABORATORIO)
    public String aggiornaLaboratorio(@SessionAttribute(name = DipendenteController.SESSIONE_DIPENDENTE, required = false)
                                      Dipendente dipendente, @RequestParam Long idOrdine,
                                      @RequestParam String destinazione, @RequestParam String tokenOrdine,
                                      HttpServletRequest request, RedirectAttributes redirect) {
        if (dipendente == null) {
            return "redirect:" + DipendenteController.LOGIN;
        }
        verificaOperatore(dipendente);
        HttpSession sessione = request.getSession(false);
        synchronized (WebUtils.getSessionMutex(sessione)) {
            verificaToken(sessione, tokenOrdine);
            try {
                ordineService.aggiornaInLaboratorio(idOrdine, dipendente.getIdDipendente(), destinazione);
                sessione.removeAttribute(TOKEN_ORDINE);
                redirect.addFlashAttribute("esitoLaboratorio", "Stato dell'ordine aggiornato.");
            } catch (IllegalArgumentException errore) {
                redirect.addFlashAttribute("erroreLaboratorio", errore.getMessage());
            }
        }
        return "redirect:" + LABORATORIO;
    }

    private void verificaOperatore(Dipendente dipendente) {
        if (!DipendenteController.OPERATORE.equals(DipendenteController.categoria(dipendente))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }

    private void aggiungiToken(HttpSession sessione, Model model) {
        synchronized (WebUtils.getSessionMutex(sessione)) {
            if (sessione.getAttribute(TOKEN_ORDINE) == null) {
                sessione.setAttribute(TOKEN_ORDINE, UUID.randomUUID().toString());
            }
            model.addAttribute("tokenOrdine", sessione.getAttribute(TOKEN_ORDINE));
        }
    }

    private void verificaToken(HttpSession sessione, String tokenOrdine) {
        if (!tokenOrdine.equals(sessione.getAttribute(TOKEN_ORDINE))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Modulo scaduto o già inviato.");
        }
    }

    private String mostraPagina(Dipendente dipendente, String pagina) {
        if (dipendente == null) {
            return "redirect:" + DipendenteController.LOGIN;
        }
        String categoria = DipendenteController.categoria(dipendente);
        if (!DipendenteController.SEGRETERIA.equals(categoria)
                && !DipendenteController.AMMINISTRATORE.equals(categoria)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return pagina;
    }
}
