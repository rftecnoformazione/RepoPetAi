package it.rf.gestpet;

import it.rf.gestpet.controller.OrdiniController;
import it.rf.gestpet.model.CategoriaDipendente;
import it.rf.gestpet.model.Cliente;
import it.rf.gestpet.model.Dipendente;
import it.rf.gestpet.model.Fascia;
import it.rf.gestpet.model.Ordine;
import it.rf.gestpet.model.Pet;
import it.rf.gestpet.model.Possiede;
import it.rf.gestpet.model.StatoOrdine;
import it.rf.gestpet.model.TipoServizio;
import it.rf.gestpet.repository.OrdineRepository;
import it.rf.gestpet.repository.ErogaRepository;
import it.rf.gestpet.repository.StatoOrdineRepository;
import it.rf.gestpet.service.OrdineService;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Transactional
class CompletamentoOrdineTests {

    @Autowired
    private OrdiniController controller;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private OrdineRepository ordineRepository;

    @Autowired
    private StatoOrdineRepository statoOrdineRepository;

    @Autowired
    private ErogaRepository erogaRepository;

    @Test
    void prenotaFasceConsecutiveESegnalaUnTentativoSulleStesseFasce() throws Exception {
        for (String nomeStato : OrdineService.STATI) {
            if (statoOrdineRepository.findFirstByNomeStatoOrdineOrderByIdStatoOrdineAsc(nomeStato).isEmpty()) {
                StatoOrdine stato = new StatoOrdine();
                stato.setNomeStatoOrdine(nomeStato);
                entityManager.persist(stato);
            }
        }
        Cliente cliente = creaCliente();
        Pet animale = creaAnimale(cliente);
        Cliente altroCliente = creaCliente();
        Pet altroAnimale = creaAnimale(altroCliente);

        TipoServizio selezionato = creaTipo("Selezionato");
        selezionato.setDurataMinuti(60);
        TipoServizio breve = creaTipo("Breve");
        TipoServizio durataNonValida = creaTipo("Durata non valida");
        durataNonValida.setDurataMinuti(45);
        CategoriaDipendente categoriaOperatore = new CategoriaDipendente();
        categoriaOperatore.setNomeCategoria("operatore");
        entityManager.persist(categoriaOperatore);
        Dipendente operatore = new Dipendente();
        operatore.setCategoria(categoriaOperatore);
        operatore.setNomeDipendente("Operatore");
        operatore.setCognomeDipendente("Test");
        operatore.setDisponibilita(true);
        entityManager.persist(operatore);
        Dipendente assente = new Dipendente();
        assente.setCategoria(categoriaOperatore);
        assente.setNomeDipendente("Assente");
        assente.setCognomeDipendente("Test");
        entityManager.persist(assente);
        Fascia primaFascia = creaFascia(LocalTime.of(6, 0));
        creaFascia(LocalTime.of(6, 30));
        Fascia fasciaSuccessiva = creaFascia(LocalTime.of(7, 0));
        Fascia fasciaNonConsecutiva = creaFascia(LocalTime.of(7, 30));
        CategoriaDipendente categoria = new CategoriaDipendente();
        categoria.setNomeCategoria("segreteria");
        Dipendente dipendente = new Dipendente();
        dipendente.setCategoria(categoria);
        MockHttpSession sessione = new MockHttpSession();
        sessione.setAttribute("dipendente", dipendente);
        MockHttpSession secondaSessione = new MockHttpSession();
        secondaSessione.setAttribute("dipendente", dipendente);
        var mvc = MockMvcBuilders.standaloneSetup(controller)
                .setViewResolvers(new InternalResourceViewResolver("/WEB-INF/VIEW/", ".jsp"))
                .build();

        LocalDate data = LocalDate.now().plusDays(1);
        for (MockHttpSession sessioneTest : List.of(sessione, secondaSessione)) {
            String idCliente = (sessioneTest == sessione ? cliente : altroCliente).getIdCliente().toString();
            String idPet = (sessioneTest == sessione ? animale : altroAnimale).getIdPet().toString();
            var disponibilita = mvc.perform(get("/ordini/nuovo").session(sessioneTest)
                            .param("idCliente", idCliente).param("idPet", idPet)
                            .param("dataErogazione", data.toString()).param("oraArrivo", "06:00"))
                    .andExpect(model().attributeExists("operatori")).andReturn();
            assertThat((List<?>) disponibilita.getModelAndView().getModel().get("operatori"))
                    .allMatch(voce -> ((Dipendente) voce).isDisponibilita());
            mvc.perform(post("/ordini/nuovo").session(sessioneTest)
                            .param("azione", "operatore").param("tokenOrdine", token(sessioneTest))
                            .param("idOperatore", operatore.getIdDipendente().toString()))
                    .andExpect(redirectedUrl("/ordini/nuovo"));
            var paginaBozza = mvc.perform(get("/ordini/nuovo").session(sessioneTest))
                    .andExpect(model().attributeExists("ordineInPreparazione", "operatoreScelto")).andReturn();
            var opzioni = (List<?>) paginaBozza.getModelAndView().getModel().get("fascePrenotabili");
            assertThat(opzioni).hasSize(1);
            assertThat(opzioni.stream().map(OrdineService.FasciaPrenotabile.class::cast)
                    .flatMap(fascia -> fascia.servizi().stream()))
                    .allMatch(voce -> voce.tipo().getDurataMinuti() % 30 == 0);
            mvc.perform(get("/ordini/nuovo").session(sessioneTest)
                            .param("idFasciaProposta", primaFascia.getIdFascia().toString())
                            .param("idTipoProposto", selezionato.getIdTipoServizio().toString()))
                    .andExpect(model().attribute("servizioProposto",
                            new OrdineService.ServizioPrenotabile(selezionato, LocalTime.of(7, 0))));
        }
        for (MockHttpSession sessioneTest : List.of(sessione, secondaSessione)) {
            var rispostaServizio = mvc.perform(post("/ordini/nuovo").session(sessioneTest)
                            .param("azione", "aggiungi").param("tokenOrdine", token(sessioneTest))
                            .param("idTipo", selezionato.getIdTipoServizio().toString())
                            .param("idFascia", primaFascia.getIdFascia().toString()).param("prezzo", "30,50"))
                    .andExpect(redirectedUrl("/ordini/nuovo")).andReturn();
            assertThat(rispostaServizio.getFlashMap().containsKey("fasciaOccupata"))
                    .isEqualTo(sessioneTest == secondaSessione);
        }
        var paginaAggiornata = mvc.perform(get("/ordini/nuovo").session(secondaSessione)).andReturn();
        var operatoriAggiornati = (List<?>) paginaAggiornata.getModelAndView().getModel().get("operatori");
        assertThat(operatoriAggiornati)
                .noneMatch(voce -> operatore.getIdDipendente().equals(((Dipendente) voce).getIdDipendente()));
        var prosecuzione = mvc.perform(get("/ordini/nuovo").session(sessione))
                .andExpect(model().attributeExists("prenotazioni")).andReturn();
        var fasceProsecuzione = (List<?>) prosecuzione.getModelAndView().getModel().get("fascePrenotabili");
        assertThat(fasceProsecuzione).hasSize(1);
        assertThat(fasceProsecuzione.stream().map(OrdineService.FasciaPrenotabile.class::cast)
                .filter(voce -> !voce.servizi().isEmpty()).map(voce -> voce.fascia().getOraInizio()))
                .containsExactly(LocalTime.of(7, 0));
        assertThat(fasceProsecuzione.stream().map(OrdineService.FasciaPrenotabile.class::cast)
                .flatMap(voce -> voce.servizi().stream()).map(voce -> voce.tipo().getIdTipoServizio()))
                .contains(breve.getIdTipoServizio())
                .doesNotContain(selezionato.getIdTipoServizio());
        mvc.perform(post("/ordini/nuovo").session(sessione)
                        .param("azione", "aggiungi").param("tokenOrdine", token(sessione))
                        .param("idTipo", selezionato.getIdTipoServizio().toString())
                        .param("idFascia", fasciaSuccessiva.getIdFascia().toString()).param("prezzo", "25,00"))
                .andExpect(flash().attributeExists("erroreOrdine"));
        mvc.perform(post("/ordini/nuovo").session(sessione)
                        .param("azione", "aggiungi").param("tokenOrdine", token(sessione))
                        .param("idTipo", breve.getIdTipoServizio().toString())
                        .param("idFascia", fasciaNonConsecutiva.getIdFascia().toString()).param("prezzo", "25,00"))
                .andExpect(flash().attribute("erroreOrdine", "Il servizio deve iniziare alla fine del precedente."));
        mvc.perform(post("/ordini/nuovo").session(sessione)
                        .param("azione", "aggiungi").param("tokenOrdine", token(sessione))
                        .param("idTipo", breve.getIdTipoServizio().toString())
                        .param("idFascia", fasciaSuccessiva.getIdFascia().toString()).param("prezzo", "25,00"))
                .andExpect(flash().attributeCount(0));
        var dueServizi = mvc.perform(get("/ordini/nuovo").session(sessione)).andReturn();
        var prenotazioni = ((List<?>) dueServizi.getModelAndView().getModel().get("prenotazioni")).stream()
                .map(OrdineService.Prenotazione.class::cast).toList();
        assertThat(prenotazioni).hasSize(2);
        mvc.perform(post("/ordini/nuovo").session(sessione)
                        .param("azione", "rimuovi").param("tokenOrdine", token(sessione))
                        .param("idServizio", prenotazioni.getFirst().servizio().getIdServizio().toString()))
                .andExpect(flash().attribute("erroreOrdine", "Puoi rimuovere solo l'ultimo servizio dell'ordine."));
        mvc.perform(post("/ordini/nuovo").session(sessione)
                        .param("azione", "rimuovi").param("tokenOrdine", token(sessione))
                        .param("idServizio", prenotazioni.getLast().servizio().getIdServizio().toString()))
                .andExpect(flash().attributeCount(0));
        var dopoRimozione = mvc.perform(get("/ordini/nuovo").session(sessione)).andReturn();
        var fasciaLiberata = (List<?>) dopoRimozione.getModelAndView().getModel().get("fascePrenotabili");
        assertThat(fasciaLiberata.stream().map(OrdineService.FasciaPrenotabile.class::cast)
                .flatMap(voce -> voce.servizi().stream()).map(voce -> voce.tipo().getIdTipoServizio()))
                .contains(breve.getIdTipoServizio());
        MockHttpSession ripresa = new MockHttpSession();
        ripresa.setAttribute("dipendente", dipendente);
        mvc.perform(get("/ordini/nuovo").session(ripresa).param("idCliente", cliente.getIdCliente().toString()))
                .andExpect(model().attributeExists("ordineAperto"));
        var ricercaBozze = mvc.perform(get("/ordini/modifica").session(ripresa)
                        .param("stato", OrdineService.STATO_IN_PREPARAZIONE))
                .andExpect(model().attributeExists("ordini")).andReturn();
        var bozze = (List<?>) ricercaBozze.getModelAndView().getModel().get("ordini");
        Ordine bozza = (Ordine) bozze.stream()
                .filter(voce -> cliente.getIdCliente().equals(((Ordine) voce).getCliente().getIdCliente()))
                .findFirst().orElseThrow();
        mvc.perform(get("/ordini/nuovo").session(ripresa).param("idBozza", bozza.getIdOrdine().toString()))
                .andExpect(model().attribute("operatoreScelto", operatore));
        var invio = post("/ordini/nuovo").session(sessione)
                .param("azione", "completa").param("tokenOrdine", token(sessione));
        var risposta = mvc.perform(invio)
                .andExpect(redirectedUrl("/ordini"))
                .andExpect(flash().attributeExists("ordineCompletato"))
                .andReturn();
        mvc.perform(invio).andExpect(status().isForbidden());

        Long idOrdine = (Long) risposta.getFlashMap().get("ordineCompletato");
        mvc.perform(get("/ordini").session(sessione).flashAttrs(risposta.getFlashMap()))
                .andExpect(model().attribute("ordineCompletato", idOrdine));
        entityManager.flush();
        entityManager.clear();
        var ricerca = mvc.perform(get("/ordini/modifica").session(sessione)
                        .param("dataErogazione", data.toString()))
                .andExpect(status().isOk())
                .andExpect(model().attribute("dataCercata", data))
                .andReturn();
        var risultati = (List<?>) ricerca.getModelAndView().getModel().get("ordini");
        assertThat(risultati).anyMatch(voce -> idOrdine.equals(((Ordine) voce).getIdOrdine()));
        assertThat(risultati).allMatch(voce -> data.equals(((Ordine) voce).getDataErogazioneServizi()));
        var ordine = ordineRepository.findById(idOrdine).orElseThrow();
        assertThat(ordine.getCliente().getIdCliente()).isEqualTo(cliente.getIdCliente());
        assertThat(ordine.getPet().getIdPet()).isEqualTo(animale.getIdPet());
        assertThat(ordine.getDataErogazioneServizi()).isEqualTo(data);
        assertThat(ordine.getOraInizio()).isEqualTo(LocalTime.of(6, 0));
        assertThat(ordine.getOraFine()).isEqualTo(LocalTime.of(7, 0));
        assertThat(ordine.getStatoOrdine().getNomeStatoOrdine()).isEqualTo(OrdineService.STATO_INVIATO);
        assertThat(ordine.getTotaleOrdine()).isEqualByComparingTo("30.50");
        assertThat(ordine.getServizi()).singleElement().satisfies(servizio -> {
            assertThat(servizio.getTipoServizio().getIdTipoServizio()).isEqualTo(selezionato.getIdTipoServizio());
            assertThat(servizio.getPrezzoServizio()).isEqualByComparingTo("30.50");
            assertThat(servizio.getTipoServizio().getPrezzoServizio()).isEqualByComparingTo("25.00");
        });
        assertThat(erogaRepository.findByServizio_Ordine_IdOrdineOrderByFascia_OraInizioAsc(idOrdine))
                .hasSize(2).allMatch(erogazione ->
                        erogazione.getDipendente().getIdDipendente().equals(operatore.getIdDipendente()));

        MockHttpSession laboratorio = new MockHttpSession();
        laboratorio.setAttribute("dipendente", operatore);
        for (String stato : List.of(OrdineService.STATO_IN_CORSO, OrdineService.STATO_CONCLUSO)) {
            mvc.perform(get("/ordini/nuovo").session(ripresa)
                            .param("idCliente", cliente.getIdCliente().toString()).param("ricomincia", "true"))
                    .andExpect(model().attributeExists("ordineAperto"));
            mvc.perform(get("/ordini/laboratorio").session(laboratorio))
                    .andExpect(model().attributeExists("ordiniLaboratorio"));
            mvc.perform(post("/ordini/laboratorio").session(laboratorio)
                            .param("idOrdine", idOrdine.toString()).param("destinazione", stato)
                            .param("tokenOrdine", token(laboratorio)))
                    .andExpect(flash().attributeExists("esitoLaboratorio"));
        }
        mvc.perform(get("/ordini/nuovo").session(ripresa).param("idCliente", cliente.getIdCliente().toString()))
                .andExpect(model().attributeExists("animali"))
                .andExpect(model().attributeDoesNotExist("ordineAperto"));
        var orarioOccupato = mvc.perform(get("/ordini/nuovo").session(ripresa)
                        .param("idCliente", cliente.getIdCliente().toString())
                        .param("idPet", animale.getIdPet().toString())
                        .param("dataErogazione", data.toString()).param("oraArrivo", "06:00"))
                .andExpect(model().attributeExists("operatori")).andReturn();
        assertThat((List<?>) orarioOccupato.getModelAndView().getModel().get("operatori"))
                .noneMatch(voce -> operatore.getIdDipendente().equals(((Dipendente) voce).getIdDipendente()));

        Long bozzaDaEliminare = ordineRepository.trovaAperti(altroCliente.getIdCliente(), OrdineService.STATO_CONCLUSO)
                .getFirst().getIdOrdine();
        mvc.perform(get("/ordini/modifica").session(ripresa)).andExpect(status().isOk());
        mvc.perform(post("/ordini/modifica/elimina-bozza").session(ripresa)
                        .param("idOrdine", bozzaDaEliminare.toString()).param("tokenOrdine", token(ripresa)))
                .andExpect(flash().attributeExists("esitoRicerca"));
        assertThat(ordineRepository.findById(bozzaDaEliminare)).isEmpty();
        assertThat(erogaRepository.findByServizio_Ordine_IdOrdineOrderByFascia_OraInizioAsc(bozzaDaEliminare)).isEmpty();
    }

    private Cliente creaCliente() {
        Cliente cliente = new Cliente();
        String riferimento = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        cliente.setNomeCliente("Cliente");
        cliente.setCognomeCliente("Test");
        cliente.setCodiceFiscaleCliente(riferimento);
        cliente.setEmailCliente(riferimento + "@example.test");
        cliente.setPasswordCliente("test");
        entityManager.persist(cliente);
        return cliente;
    }

    private Pet creaAnimale(Cliente cliente) {
        Pet animale = new Pet();
        animale.setNomePet("Animale test");
        entityManager.persist(animale);
        Possiede assegnazione = new Possiede();
        assegnazione.setCliente(cliente);
        assegnazione.setPet(animale);
        assegnazione.setProprietario(true);
        entityManager.persist(assegnazione);
        return animale;
    }

    private String token(MockHttpSession sessione) {
        return (String) sessione.getAttribute("tokenOrdine");
    }

    private Fascia creaFascia(LocalTime inizio) {
        Fascia fascia = new Fascia();
        fascia.setOraInizio(inizio);
        fascia.setOraFine(inizio.plusMinutes(30));
        fascia.setDurataFasciaMin(30);
        entityManager.persist(fascia);
        return fascia;
    }

    private TipoServizio creaTipo(String nome) {
        TipoServizio tipo = new TipoServizio();
        tipo.setNomeServizio(nome);
        tipo.setDurataMinuti(30);
        tipo.setPrezzoServizio(new BigDecimal("25.00"));
        entityManager.persist(tipo);
        return tipo;
    }
}
