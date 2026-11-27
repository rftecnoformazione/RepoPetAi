package it.rf.gestpet.service;

import it.rf.gestpet.model.Dipendente;
import it.rf.gestpet.model.Eroga;
import it.rf.gestpet.model.Fascia;
import it.rf.gestpet.model.Ordine;
import it.rf.gestpet.model.Servizio;
import it.rf.gestpet.model.StatoOrdine;
import it.rf.gestpet.model.TipoServizio;
import it.rf.gestpet.repository.ClienteRepository;
import it.rf.gestpet.repository.DipendenteRepository;
import it.rf.gestpet.repository.ErogaRepository;
import it.rf.gestpet.repository.FasciaRepository;
import it.rf.gestpet.repository.OrdineRepository;
import it.rf.gestpet.repository.PetRepository;
import it.rf.gestpet.repository.ServizioRepository;
import it.rf.gestpet.repository.StatoOrdineRepository;
import it.rf.gestpet.repository.TipoServizioRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrdineService {

    public static final String STATO_IN_PREPARAZIONE = "Ordine in preparazione";
    public static final String STATO_INVIATO = "Ordine inviato";
    public static final String STATO_IN_CORSO = "In corso";
    public static final String STATO_CONCLUSO = "Concluso";
    public static final List<String> STATI = List.of(STATO_IN_PREPARAZIONE, STATO_INVIATO, STATO_IN_CORSO, STATO_CONCLUSO);
    private static final String OPERATORE = "operatore";
    private static final BigDecimal TOTALE_MASSIMO = new BigDecimal("9999999999.99");

    private final OrdineRepository ordineRepository;
    private final ClienteRepository clienteRepository;
    private final PetRepository petRepository;
    private final TipoServizioRepository tipoServizioRepository;
    private final ServizioRepository servizioRepository;
    private final StatoOrdineRepository statoOrdineRepository;
    private final DipendenteRepository dipendenteRepository;
    private final FasciaRepository fasciaRepository;
    private final ErogaRepository erogaRepository;

    public OrdineService(OrdineRepository ordineRepository, ClienteRepository clienteRepository,
                         PetRepository petRepository, TipoServizioRepository tipoServizioRepository,
                         ServizioRepository servizioRepository, StatoOrdineRepository statoOrdineRepository,
                         DipendenteRepository dipendenteRepository, FasciaRepository fasciaRepository,
                         ErogaRepository erogaRepository) {
        this.ordineRepository = ordineRepository;
        this.clienteRepository = clienteRepository;
        this.petRepository = petRepository;
        this.tipoServizioRepository = tipoServizioRepository;
        this.servizioRepository = servizioRepository;
        this.statoOrdineRepository = statoOrdineRepository;
        this.dipendenteRepository = dipendenteRepository;
        this.fasciaRepository = fasciaRepository;
        this.erogaRepository = erogaRepository;
    }

    @Transactional
    public Long prepara(Long idCliente, Long idPet, LocalDate dataErogazione, LocalTime oraArrivo, Long idOperatore) {
        var cliente = clienteRepository.trovaConBlocco(idCliente)
                .orElseThrow(() -> new IllegalArgumentException("Cliente non disponibile."));
        // Il cambio proprietario usa lo stesso blocco, quindi il controllo resta valido fino al salvataggio.
        var pet = petRepository.findByIdPerCambioProprietario(idPet);
        verificaOperatorePerArrivo(operatoreConBlocco(idOperatore), dataErogazione, oraArrivo);
        if (pet.isEmpty() || petRepository.findPossedutiDa(idCliente).stream()
                .noneMatch(animale -> animale.getIdPet().equals(idPet))) {
            throw new IllegalArgumentException("Seleziona un animale attualmente associato al cliente.");
        }
        if (ordineAperto(idCliente).isPresent()) {
            throw new IllegalArgumentException("Il cliente ha già un ordine aperto.");
        }
        Ordine ordine = new Ordine();
        ordine.setCliente(cliente);
        ordine.setPet(pet.get());
        ordine.setDataOrdine(LocalDate.now());
        ordine.setDataErogazioneServizi(dataErogazione);
        ordine.setOraInizio(oraArrivo);
        ordine.setTotaleOrdine(BigDecimal.ZERO);
        ordine.setSaldato(false);
        ordine.setStatoOrdine(stato(STATO_IN_PREPARAZIONE));
        return ordineRepository.save(ordine).getIdOrdine();
    }

    @Transactional
    public void verificaArrivoBozza(Long idOrdine, Long idOperatore, LocalTime oraArrivo) {
        Dipendente operatore = operatoreConBlocco(idOperatore);
        Ordine ordine = ordineInPreparazioneConBlocco(idOrdine);
        LocalTime arrivo = ordine.getOraInizio() == null ? oraArrivo : ordine.getOraInizio();
        verificaOperatorePerArrivo(operatore, ordine.getDataErogazioneServizi(), arrivo);
        ordine.setOraInizio(arrivo);
    }

    private Dipendente operatoreConBlocco(Long idOperatore) {
        return dipendenteRepository.trovaConBlocco(idOperatore).filter(OrdineService::operatoreDisponibile)
                .orElseThrow(() -> new IllegalArgumentException("L'operatore selezionato non è disponibile."));
    }

    private void verificaOperatorePerArrivo(Dipendente operatore, LocalDate data, LocalTime oraArrivo) {
        if (oraArrivo == null || !calendario(data).puoIniziare(operatore, tipoServizioRepository.findAll(), oraArrivo)) {
            throw new IllegalArgumentException("L'operatore non è disponibile per l'orario di arrivo scelto.");
        }
    }

    @Transactional
    public void aggiungiServizio(Long idOrdine, Long idOperatore, Long idTipo, Long idFascia, BigDecimal prezzo) {
        // Le prenotazioni dello stesso operatore si serializzano prima di leggere le fasce occupate.
        Dipendente dipendente = operatoreConBlocco(idOperatore);
        Ordine ordine = ordineInPreparazioneConBlocco(idOrdine);
        if (erogaRepository.trovaPerOrdineConBlocco(idOrdine).stream()
                .anyMatch(erogazione -> !assegnataA(erogazione, idOperatore))) {
            throw new IllegalArgumentException("Riprendi l'ordine con l'operatore dei servizi già prenotati.");
        }
        var tipo = tipoServizioRepository.findNonInclusi(idOrdine).stream()
                .filter(voce -> idTipo.equals(voce.getIdTipoServizio())).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Il servizio è già incluso nell'ordine oppure non è disponibile."));
        LocalDate data = ordine.getDataErogazioneServizi();
        Calendario calendario = calendario(data);
        List<Fascia> fasce = intervallo(calendario.fasce(), idFascia, tipo.getDurataMinuti());
        if (fasce.isEmpty()) {
            throw new IllegalArgumentException("Il servizio richiede fasce consecutive sufficienti.");
        }
        LocalTime inizio = fasce.getFirst().getOraInizio();
        LocalTime prossimoInizio = prossimoInizio(ordine);
        if (prossimoInizio != null && !prossimoInizio.equals(inizio)) {
            throw new IllegalArgumentException(ordine.getOraFine() == null
                    ? "Il primo servizio deve iniziare all'ora di arrivo."
                    : "Il servizio deve iniziare alla fine del precedente.");
        }
        Set<Long> occupate = calendario.occupateDa(idOperatore);
        if (fasce.stream().anyMatch(fascia -> occupate.contains(fascia.getIdFascia()))) {
            throw new FasciaOccupataException(tipo.getNomeServizio());
        }
        BigDecimal totale = ordine.getTotaleOrdine().add(prezzo);
        if (totale.compareTo(TOTALE_MASSIMO) > 0) {
            throw new IllegalArgumentException("Il totale supera l'importo massimo consentito.");
        }

        Servizio servizio = new Servizio();
        servizio.setOrdine(ordine);
        servizio.setTipoServizio(tipo);
        servizio.setPrezzoServizio(prezzo);
        servizioRepository.save(servizio);
        for (Fascia fascia : fasce) {
            Eroga erogazione = new Eroga();
            erogazione.setServizio(servizio);
            erogazione.setDipendente(dipendente);
            erogazione.setFascia(fascia);
            erogazione.setDataErogazione(data);
            erogaRepository.save(erogazione);
        }
        LocalTime fine = fasce.getLast().getOraFine();
        if (ordine.getOraInizio() == null) {
            ordine.setOraInizio(inizio);
        }
        ordine.setOraFine(fine);
        ordine.setTotaleOrdine(totale);
    }

    public List<Dipendente> operatori() {
        return dipendenteRepository
                .findByCategoria_NomeCategoriaIgnoreCaseAndDisponibilitaTrueOrderByCognomeDipendenteAscNomeDipendenteAsc(OPERATORE);
    }

    @Transactional
    public void rimuoviUltimoServizio(Long idOrdine, Long idServizio) {
        Ordine ordine = ordineInPreparazioneConBlocco(idOrdine);
        List<Eroga> erogazioni = erogaRepository.trovaPerOrdineConBlocco(idOrdine);
        Servizio ultimo = erogazioni.stream()
                .max(Comparator.comparing(erogazione -> erogazione.getFascia().getOraFine()))
                .map(Eroga::getServizio)
                .filter(servizio -> servizio.getIdServizio().equals(idServizio))
                .orElseThrow(() -> new IllegalArgumentException("Puoi rimuovere solo l'ultimo servizio dell'ordine."));

        var daRimuovere = erogazioni.stream()
                .filter(erogazione -> idServizio.equals(erogazione.getServizio().getIdServizio())).toList();
        LocalTime fineRimanente = erogazioni.stream()
                .filter(erogazione -> !idServizio.equals(erogazione.getServizio().getIdServizio()))
                .map(erogazione -> erogazione.getFascia().getOraFine())
                .max(Comparator.naturalOrder()).orElse(null);

        erogaRepository.deleteAll(daRimuovere);
        servizioRepository.delete(ultimo);
        ordine.setOraFine(fineRimanente);
        ordine.setTotaleOrdine(ordine.getTotaleOrdine().subtract(ultimo.getPrezzoServizio()));
    }

    public static LocalTime prossimoInizio(Ordine ordine) {
        return ordine.getOraFine() == null ? ordine.getOraInizio() : ordine.getOraFine();
    }

    public Optional<Ordine> ordineAperto(Long idCliente) {
        return ordineRepository.trovaAperti(idCliente, STATO_CONCLUSO).stream().findFirst();
    }

    public Optional<Dipendente> operatoreAssegnato(Long idOrdine) {
        return erogaRepository.findByServizio_Ordine_IdOrdineOrderByFascia_OraInizioAsc(idOrdine).stream()
                .map(Eroga::getDipendente).filter(java.util.Objects::nonNull).findFirst();
    }

    @Transactional
    public void invia(Long idOrdine) {
        Ordine ordine = ordineInPreparazioneConBlocco(idOrdine);
        if (erogaRepository.trovaPerOrdineConBlocco(idOrdine).isEmpty()) {
            throw new IllegalArgumentException("Prenota almeno un servizio per completare l'ordine.");
        }
        ordine.setStatoOrdine(stato(STATO_INVIATO));
    }

    @Transactional
    public void eliminaBozza(Long idOrdine) {
        Ordine ordine = ordineInPreparazioneConBlocco(idOrdine);
        erogaRepository.deleteAll(erogaRepository.trovaPerOrdineConBlocco(idOrdine));
        servizioRepository.deleteAll(ordine.getServizi());
        ordineRepository.delete(ordine);
    }

    public List<Ordine> ordiniOperatore(Long idOperatore) {
        return ordineRepository.trovaAssegnati(idOperatore, List.of(STATO_INVIATO, STATO_IN_CORSO));
    }

    @Transactional
    public void aggiornaInLaboratorio(Long idOrdine, Long idOperatore, String destinazione) {
        String origine = switch (destinazione) {
            case STATO_IN_CORSO -> STATO_INVIATO;
            case STATO_CONCLUSO -> STATO_IN_CORSO;
            default -> throw new IllegalArgumentException("Stato di destinazione non valido.");
        };
        Ordine ordine = ordineRepository.trovaConBlocco(idOrdine)
                .orElseThrow(() -> new IllegalArgumentException("Ordine non disponibile."));
        var erogazioni = erogaRepository.trovaPerOrdineConBlocco(idOrdine);
        if (erogazioni.isEmpty() || erogazioni.stream().anyMatch(erogazione -> !assegnataA(erogazione, idOperatore))) {
            throw new IllegalArgumentException("L'ordine non è assegnato a questo operatore.");
        }
        if (!haStato(ordine, origine)) {
            throw new IllegalArgumentException("L'ordine non è nello stato richiesto.");
        }
        ordine.setStatoOrdine(stato(destinazione));
    }

    private Ordine ordineInPreparazioneConBlocco(Long idOrdine) {
        return ordineRepository.trovaConBlocco(idOrdine)
                .filter(ordine -> haStato(ordine, STATO_IN_PREPARAZIONE))
                .orElseThrow(() -> new IllegalArgumentException("L'ordine non è più in preparazione."));
    }

    public static boolean haStato(Ordine ordine, String nome) {
        return ordine.getStatoOrdine() != null && nome.equals(ordine.getStatoOrdine().getNomeStatoOrdine());
    }

    private StatoOrdine stato(String nome) {
        return statoOrdineRepository.findFirstByNomeStatoOrdineOrderByIdStatoOrdineAsc(nome)
                .orElseThrow(() -> new IllegalStateException("Stato ordine assente dal catalogo: " + nome));
    }

    private static boolean assegnataA(Eroga erogazione, Long idOperatore) {
        return erogazione.getDipendente() != null && idOperatore.equals(erogazione.getDipendente().getIdDipendente());
    }

    public Calendario calendario(LocalDate data) {
        return new Calendario(fasce(), erogaRepository.findByDataErogazione(data));
    }

    public List<Fascia> fasce() {
        return fasciaRepository.findAllByOrderByOraInizioAsc();
    }

    public List<Prenotazione> prenotazioni(Long idOrdine) {
        return erogaRepository.findByServizio_Ordine_IdOrdineOrderByFascia_OraInizioAsc(idOrdine).stream()
                .collect(Collectors.groupingBy(erogazione -> erogazione.getServizio().getIdServizio()))
                .values().stream()
                .map(fasce -> new Prenotazione(fasce.getFirst().getServizio(),
                        fasce.getFirst().getFascia().getOraInizio(), fasce.getLast().getFascia().getOraFine()))
                .sorted(Comparator.comparing(Prenotazione::inizio))
                .toList();
    }

    private static boolean operatoreDisponibile(Dipendente dipendente) {
        return dipendente.isDisponibilita() && dipendente.getCategoria() != null
                && OPERATORE.equalsIgnoreCase(dipendente.getCategoria().getNomeCategoria());
    }

    private static List<Fascia> intervallo(List<Fascia> fasce, Long idFascia, int minuti) {
        if (minuti <= 0 || minuti % 30 != 0) {
            return List.of();
        }
        List<Fascia> intervallo = new ArrayList<>();
        for (Fascia fascia : fasce) {
            if (intervallo.isEmpty()) {
                if (!fascia.getIdFascia().equals(idFascia)) {
                    continue;
                }
            } else if (!intervallo.getLast().getOraFine().equals(fascia.getOraInizio())) {
                break;
            }
            intervallo.add(fascia);
            minuti -= fascia.getDurataFasciaMin();
            if (minuti == 0) {
                return intervallo;
            }
            if (minuti < 0) {
                break;
            }
        }
        return List.of();
    }

    public record Calendario(List<Fascia> fasce, List<Eroga> erogazioni) {
        public boolean puoIniziare(Dipendente operatore, List<TipoServizio> tipi, LocalTime oraArrivo) {
            return opzioniPerFascia(operatore, tipi, oraArrivo).stream().anyMatch(fascia -> !fascia.servizi().isEmpty());
        }

        public Set<Long> occupateDa(Long idOperatore) {
            Set<Long> occupate = new HashSet<>();
            for (Eroga erogazione : erogazioni) {
                if (erogazione.getDipendente() != null && erogazione.getFascia() != null
                        && idOperatore.equals(erogazione.getDipendente().getIdDipendente())) {
                    occupate.add(erogazione.getFascia().getIdFascia());
                }
            }
            return occupate;
        }

        public List<FasciaPrenotabile> opzioniPerFascia(Dipendente operatore, List<TipoServizio> tipi,
                                                       LocalTime prossimoInizio) {
            Set<Long> occupate = occupateDa(operatore.getIdDipendente());
            return fasce.stream().map(fascia -> {
                boolean occupata = occupate.contains(fascia.getIdFascia());
                List<ServizioPrenotabile> servizi = new ArrayList<>();
                if (operatore.isDisponibilita() && !occupata
                        && (prossimoInizio == null || prossimoInizio.equals(fascia.getOraInizio()))) {
                    for (TipoServizio tipo : tipi) {
                        List<Fascia> necessarie = intervallo(fasce, fascia.getIdFascia(), tipo.getDurataMinuti());
                        if (!necessarie.isEmpty() && necessarie.stream()
                                .noneMatch(slot -> occupate.contains(slot.getIdFascia()))) {
                            servizi.add(new ServizioPrenotabile(tipo, necessarie.getLast().getOraFine()));
                        }
                    }
                }
                return new FasciaPrenotabile(fascia, occupata, servizi);
            }).toList();
        }
    }

    public record FasciaPrenotabile(Fascia fascia, boolean occupata, List<ServizioPrenotabile> servizi) {
    }

    public record ServizioPrenotabile(TipoServizio tipo, LocalTime fine) {
    }

    public record Prenotazione(Servizio servizio, LocalTime inizio, LocalTime fine) {
    }

    public static class FasciaOccupataException extends RuntimeException {
        public FasciaOccupataException(String nomeServizio) {
            super("Una fascia richiesta è già occupata. Il servizio «" + nomeServizio
                    + "» è stato escluso dalla selezione.");
        }
    }

    public List<Ordine> findAll() {
        return ordineRepository.findAll();
    }

    public List<Ordine> findPerDataErogazione(LocalDate dataErogazione) {
        return ordineRepository.findByDataErogazioneServiziOrderByIdOrdineAsc(dataErogazione);
    }

    public List<Ordine> cercaPerStato(String stato, LocalDate data) {
        return ordineRepository.cercaPerStato(stato, data);
    }

    public Optional<Ordine> findById(Long idOrdine) {
        return ordineRepository.findById(idOrdine);
    }
}
