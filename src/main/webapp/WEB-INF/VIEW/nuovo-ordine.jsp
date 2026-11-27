<%@ page contentType="text/html;charset=UTF-8" session="false" %>
<%@ page import="java.text.NumberFormat,java.util.List,java.util.Locale,java.util.Objects,java.util.Set,it.rf.gestpet.model.Cliente,it.rf.gestpet.model.Fascia,it.rf.gestpet.model.Ordine,it.rf.gestpet.model.Pet,it.rf.gestpet.model.TipoServizio,it.rf.gestpet.service.OrdineService,org.springframework.web.util.HtmlUtils" %>
<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <title>Nuovo ordine</title>
    <style>
        .selezione-ordine { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 1rem; }
        .selezione-ordine fieldset { min-width: 0; }
        .elenco-servizi { overflow-x: auto; }
        .elenco-servizi table { width: 100%; border-collapse: collapse; }
        .elenco-servizi th, .elenco-servizi td { padding: 0.5rem; border-bottom: 1px solid #ccc; text-align: left; }
        .elenco-servizi thead th { background: #f3f3f3; }
        .prezzo-prenotazione { display: inline-flex; align-items: center; gap: 0.35rem; }
        .submit-quadrato { width: 1.75rem; height: 1.75rem; padding: 0; font-size: 1rem; }
        @media (max-width: 40rem) { .selezione-ordine { grid-template-columns: 1fr; } }
    </style>
</head>
<body>
    <header style="display:flex; align-items:flex-start; gap:1rem">
        <a href="${pageContext.request.contextPath}/ordini">Area ordini</a>
        <%@ include file="riquadro-utente.jspf" %>
    </header>
    <% Ordine ordineConsultato = (Ordine) request.getAttribute("ordineConsultato"); %>
    <h1><%= ordineConsultato == null ? "Nuovo ordine" : "Dettaglio ordine" %></h1>
    <% if (request.getAttribute("erroreOrdine") != null) { %>
        <p role="alert"><%= HtmlUtils.htmlEscape(request.getAttribute("erroreOrdine").toString()) %></p>
    <% } %>
    <%
        List<?> clienti = (List<?>) request.getAttribute("clienti");
        List<?> animali = (List<?>) request.getAttribute("animali");
        Cliente clienteScelto = (Cliente) request.getAttribute("clienteScelto");
        Pet animaleScelto = (Pet) request.getAttribute("animaleScelto");
        Ordine ordineAperto = (Ordine) request.getAttribute("ordineAperto");
    %>
    <div class="selezione-ordine">
        <% if (clienteScelto == null && ordineConsultato == null) { %>
        <form method="get" action="${pageContext.request.contextPath}/ordini/nuovo">
            <fieldset>
                <legend>Clienti</legend>
                <% if (clienti.isEmpty()) { %>
                    <p>Nessun cliente disponibile.</p>
                <% } else { %>
                    <% for (Object voce : clienti) {
                        Cliente cliente = (Cliente) voce;
                        Long id = cliente.getIdCliente();
                        String nome = cliente.getNomeCliente() + " " + cliente.getCognomeCliente();
                    %>
                        <div><label>
                            <input type="radio" name="idCliente" value="<%= id %>" required>
                            <%= HtmlUtils.htmlEscape(nome) %>
                        </label></div>
                    <% } %>
                    <p><button type="submit">Seleziona</button></p>
                <% } %>
            </fieldset>
        </form>
        <% } else { %>
            <fieldset>
                <legend>Cliente selezionato</legend>
                <p><%= clienteScelto == null ? "Non registrato"
                        : HtmlUtils.htmlEscape(clienteScelto.getNomeCliente() + " " + clienteScelto.getCognomeCliente()) %></p>
            </fieldset>
        <% } %>
        <% if (animaleScelto != null) { %>
            <fieldset>
                <legend>Animale selezionato</legend>
                <p><%= HtmlUtils.htmlEscape(Objects.toString(animaleScelto.getNomePet(), "Animale senza nome")) %></p>
                <dl>
                    <dt>Peso</dt>
                    <dd><%= animaleScelto.getPesoPet() == null ? "Non registrato"
                            : NumberFormat.getNumberInstance(Locale.ITALY).format(animaleScelto.getPesoPet()) + " kg" %></dd>
                    <dt>Numero microchip</dt>
                    <dd><%= HtmlUtils.htmlEscape(Objects.toString(animaleScelto.getNumeroChip(), "Non registrato")) %></dd>
                </dl>
            </fieldset>
        <% } else if (clienteScelto != null && ordineAperto == null) { %>
        <form method="get" action="${pageContext.request.contextPath}/ordini/nuovo">
            <fieldset>
                <legend>Animali</legend>
                <% if (animali.isEmpty()) { %>
                    <p>Il cliente selezionato non ha animali associati.</p>
                <% } else { %>
                    <input type="hidden" name="idCliente" value="<%= clienteScelto.getIdCliente() %>">
                    <% for (Object voce : animali) {
                        Pet pet = (Pet) voce;
                        Long id = pet.getIdPet();
                    %>
                        <div><label>
                            <input type="radio" name="idPet" value="<%= id %>" required>
                            <%= HtmlUtils.htmlEscape(Objects.toString(pet.getNomePet(), "Animale senza nome")) %>
                        </label></div>
                    <% } %>
                    <p><button type="submit">Seleziona animale</button></p>
                <% } %>
            </fieldset>
        </form>
        <% } %>
    </div>
    <%
        Ordine ordine = ordineConsultato == null
                ? (Ordine) request.getAttribute("ordineInPreparazione") : ordineConsultato;
        Dipendente operatoreScelto = (Dipendente) request.getAttribute("operatoreScelto");
        OrdineService.Calendario calendario = (OrdineService.Calendario) request.getAttribute("calendario");
        NumberFormat valuta = NumberFormat.getCurrencyInstance(Locale.ITALY);
        NumberFormat numero = NumberFormat.getNumberInstance(Locale.ITALY);
        numero.setGroupingUsed(false);
        numero.setMinimumFractionDigits(2);
        numero.setMaximumFractionDigits(2);
    %>
    <% if (request.getAttribute("fasciaOccupata") != null) { %>
        <dialog open aria-labelledby="titolo-conflitto">
            <h2 id="titolo-conflitto">Fascia già occupata</h2>
            <p role="alert"><%= HtmlUtils.htmlEscape(request.getAttribute("fasciaOccupata").toString()) %></p>
            <a href="${pageContext.request.contextPath}/ordini/nuovo">Chiudi</a>
        </dialog>
    <% } %>

    <% if (ordineAperto != null) { %>
        <p role="status">Il cliente ha già l’ordine n. <%= ordineAperto.getIdOrdine() %>
            (<%= ordineAperto.getStatoOrdine() == null ? "Stato non assegnato"
                    : HtmlUtils.htmlEscape(Objects.toString(ordineAperto.getStatoOrdine().getNomeStatoOrdine(), "Stato non assegnato")) %>).</p>
        <% if (OrdineService.haStato(ordineAperto, OrdineService.STATO_IN_PREPARAZIONE)) { %>
            <p><a href="${pageContext.request.contextPath}/ordini/nuovo?idBozza=<%= ordineAperto.getIdOrdine() %>">Riprendi ordine</a></p>
        <% } %>
        <p><a href="${pageContext.request.contextPath}/ordini/nuovo?ricomincia=true">Indietro</a></p>
    <% } else if (animaleScelto != null && operatoreScelto == null && ordineConsultato == null) { %>
        <% if (ordine != null) { %>
            <p><strong>Ordine n. <%= ordine.getIdOrdine() %> in preparazione</strong></p>
            <p>Data di erogazione: <%= ordine.getDataErogazioneServizi() %></p>
        <% } %>
        <% if (request.getAttribute("orariArrivo") != null) { %>
        <form method="get" action="${pageContext.request.contextPath}/ordini/nuovo">
            <p>
                <% if (ordine == null) { %>
                <label for="dataErogazione">Data di erogazione</label>
                <input type="date" id="dataErogazione" name="dataErogazione" value="${dataErogazione}" required>
                <% } %>
                <label for="oraArrivo">Ora di arrivo</label>
                <select id="oraArrivo" name="oraArrivo" required>
                    <option value="">Seleziona</option>
                    <% for (Object voce : (List<?>) request.getAttribute("orariArrivo")) {
                        Fascia fascia = (Fascia) voce;
                    %>
                        <option value="<%= fascia.getOraInizio() %>"
                                <%= fascia.getOraInizio().equals(request.getAttribute("oraArrivoScelta")) ? "selected" : "" %>><%= fascia.getOraInizio() %></option>
                    <% } %>
                </select>
                <button type="submit">Elabora</button>
            </p>
        </form>
        <% } else if (ordine != null && ordine.getOraInizio() != null) { %>
            <p>Ora di arrivo: <%= ordine.getOraInizio() %></p>
        <% } %>
        <% if (calendario != null) {
            List<?> operatori = (List<?>) request.getAttribute("operatori");
        %>
            <h2>Disponibilità degli operatori</h2>
            <% if (operatori.isEmpty()) { %>
                <p role="alert">Nessun operatore disponibile per la data e l’ora di arrivo selezionate.</p>
            <% } else { %>
                <form method="post" action="${pageContext.request.contextPath}/ordini/nuovo">
                    <input type="hidden" name="azione" value="operatore">
                    <input type="hidden" name="tokenOrdine" value="${tokenOrdine}">
                    <div class="selezione-ordine">
                    <% for (Object voce : operatori) {
                        Dipendente operatore = (Dipendente) voce;
                        String nome = HtmlUtils.htmlEscape(operatore.getNomeDipendente() + " " + operatore.getCognomeDipendente());
                        Set<Long> occupate = calendario.occupateDa(operatore.getIdDipendente());
                    %>
                        <fieldset class="elenco-servizi">
                            <legend><%= nome %></legend>
                            <label>
                                <input type="radio" name="idOperatore" value="<%= operatore.getIdDipendente() %>" required>
                                Seleziona <%= nome %>
                            </label>
                            <table>
                                <thead><tr><th scope="col">Fascia</th><th scope="col">Disponibilità</th></tr></thead>
                                <tbody>
                                <% for (Fascia fascia : calendario.fasce()) { %>
                                    <tr>
                                        <td><%= fascia.getOraInizio() %>–<%= fascia.getOraFine() %></td>
                                        <td><%= occupate.contains(fascia.getIdFascia()) ? "Occupata" : "Libera" %></td>
                                    </tr>
                                <% } %>
                                </tbody>
                            </table>
                        </fieldset>
                    <% } %>
                    </div>
                    <p><button type="submit">Seleziona operatore</button></p>
                </form>
            <% } %>
        <% } %>
        <% if (ordine == null) { %>
            <p><a href="${pageContext.request.contextPath}/ordini/nuovo?idCliente=<%= clienteScelto.getIdCliente() %>">Indietro</a></p>
        <% } %>
    <% } else if (ordine != null) {
        List<?> prenotazioni = (List<?>) request.getAttribute("prenotazioni");
    %>
        <p><strong>Ordine n. <%= ordine.getIdOrdine() %></strong></p>
        <p>Stato: <%= ordine.getStatoOrdine() == null ? "Non assegnato"
                : HtmlUtils.htmlEscape(Objects.toString(ordine.getStatoOrdine().getNomeStatoOrdine(), "Non assegnato")) %></p>
        <% if (operatoreScelto != null) { %>
            <p>Operatore: <%= HtmlUtils.htmlEscape(operatoreScelto.getNomeDipendente() + " " + operatoreScelto.getCognomeDipendente()) %></p>
        <% } %>
        <p>Data di erogazione: <%= ordine.getDataErogazioneServizi() %></p>
        <% if (ordine.getOraInizio() != null) { %>
            <p>Ora di arrivo: <%= ordine.getOraInizio() %></p>
        <% } %>
        <% if (ordineConsultato == null && ordine.getOraFine() != null) { %>
            <p>Il prossimo servizio deve iniziare alle <strong><%= ordine.getOraFine() %></strong>.</p>
        <% } %>

        <% if (ordineConsultato == null) { %>
        <h2>Fasce e servizi</h2>
        <% if (!operatoreScelto.isDisponibilita()) { %>
            <p>L’operatore assegnato non è disponibile per nuove prenotazioni.</p>
        <% } else {
            List<?> fascePrenotabili = (List<?>) request.getAttribute("fascePrenotabili");
            Fascia fasciaProposta = (Fascia) request.getAttribute("fasciaProposta");
            OrdineService.ServizioPrenotabile servizioProposto =
                    (OrdineService.ServizioPrenotabile) request.getAttribute("servizioProposto");
        %>
            <% if (fascePrenotabili.isEmpty()) { %>
                <p>Nessuna fascia di lavoro consecutiva disponibile.</p>
            <% } else { %>
            <div class="elenco-servizi">
                <table>
                    <thead><tr>
                        <th scope="col">Fascia</th>
                        <th scope="col">Servizio</th>
                        <th scope="col">Fine prevista</th>
                        <th scope="col">Prezzo servizio erogato (€)</th>
                    </tr></thead>
                    <tbody>
                <% for (Object voce : fascePrenotabili) {
                    OrdineService.FasciaPrenotabile opzioni = (OrdineService.FasciaPrenotabile) voce;
                    Fascia fascia = opzioni.fascia();
                    boolean propostaQui = fasciaProposta != null && fascia.getIdFascia().equals(fasciaProposta.getIdFascia());
                %>
                    <tr>
                        <th scope="row"><%= fascia.getOraInizio() %>–<%= fascia.getOraFine() %></th>
                        <td>
                        <% if (opzioni.occupata()) { %>
                            Occupata
                        <% } else if (opzioni.servizi().isEmpty()) { %>
                            Nessun servizio prenotabile
                        <% } else if (propostaQui) { %>
                            <strong><%= HtmlUtils.htmlEscape(Objects.toString(servizioProposto.tipo().getNomeServizio(), "Servizio")) %></strong>
                            <a href="${pageContext.request.contextPath}/ordini/nuovo">Cambia servizio</a>
                        <% } else { %>
                            <form method="get" action="${pageContext.request.contextPath}/ordini/nuovo">
                                <input type="hidden" name="idFasciaProposta" value="<%= fascia.getIdFascia() %>">
                                <label for="servizio-<%= fascia.getIdFascia() %>">Servizio</label>
                                <select id="servizio-<%= fascia.getIdFascia() %>" name="idTipoProposto" required>
                                    <option value="">Seleziona</option>
                                    <% for (OrdineService.ServizioPrenotabile opzione : opzioni.servizi()) {
                                        TipoServizio tipo = opzione.tipo();
                                    %>
                                        <option value="<%= tipo.getIdTipoServizio() %>">
                                            <%= HtmlUtils.htmlEscape(Objects.toString(tipo.getNomeServizio(), "Servizio")) %>
                                            · fine <%= opzione.fine() %>
                                        </option>
                                    <% } %>
                                </select>
                                <button type="submit">Seleziona servizio</button>
                            </form>
                        <% } %>
                        </td>
                        <td><%= propostaQui ? servizioProposto.fine() : "" %></td>
                        <td>
                        <% if (propostaQui) {
                            TipoServizio tipo = servizioProposto.tipo();
                            String prezzo = tipo.getPrezzoServizio() == null ? "" : numero.format(tipo.getPrezzoServizio());
                        %>
                                <form method="post" action="${pageContext.request.contextPath}/ordini/nuovo">
                                    <input type="hidden" name="azione" value="aggiungi">
                                    <input type="hidden" name="tokenOrdine" value="${tokenOrdine}">
                                    <input type="hidden" name="idFascia" value="<%= fascia.getIdFascia() %>">
                                    <input type="hidden" name="idTipo" value="<%= tipo.getIdTipoServizio() %>">
                                    <div class="prezzo-prenotazione">
                                        <input type="text" inputmode="decimal" name="prezzo" autofocus
                                               aria-label="Prezzo servizio erogato in euro"
                                               value="<%= HtmlUtils.htmlEscape(prezzo) %>" size="8" required>
                                        <button class="submit-quadrato" type="submit" aria-label="Aggiungi servizio"
                                                title="Aggiungi servizio">+</button>
                                    </div>
                                    <small>Premi + per aggiungere il servizio.</small>
                                </form>
                        <% } %>
                        </td>
                    </tr>
                <% } %>
                    </tbody>
                </table>
            </div>
            <% } %>
        <% } %>

        <% } %>
        <h2>Servizi aggiunti</h2>
        <% if (prenotazioni.isEmpty()) { %>
            <p>Nessun servizio aggiunto.</p>
        <% } else { %>
            <div class="elenco-servizi">
            <table>
                <thead><tr>
                    <th scope="col">Servizio</th>
                    <th scope="col">Inizio</th>
                    <th scope="col">Fine</th>
                    <th scope="col">Prezzo</th>
                    <% if (ordineConsultato == null) { %><th scope="col">Azione</th><% } %>
                </tr></thead>
                <tbody>
                <% for (Object voce : prenotazioni) {
                    OrdineService.Prenotazione prenotazione = (OrdineService.Prenotazione) voce;
                %>
                    <tr>
                        <th scope="row"><%= HtmlUtils.htmlEscape(Objects.toString(prenotazione.servizio().getTipoServizio().getNomeServizio(), "Servizio")) %></th>
                        <td><%= prenotazione.inizio() %></td>
                        <td><%= prenotazione.fine() %></td>
                        <td><%= HtmlUtils.htmlEscape(valuta.format(prenotazione.servizio().getPrezzoServizio())) %></td>
                        <% if (ordineConsultato == null) { %>
                        <td>
                            <% if (prenotazione.fine().equals(ordine.getOraFine())) { %>
                                <form method="post" action="${pageContext.request.contextPath}/ordini/nuovo">
                                    <input type="hidden" name="azione" value="rimuovi">
                                    <input type="hidden" name="tokenOrdine" value="${tokenOrdine}">
                                    <input type="hidden" name="idServizio" value="<%= prenotazione.servizio().getIdServizio() %>">
                                    <button type="submit">Rimuovi</button>
                                </form>
                            <% } %>
                        </td>
                        <% } %>
                    </tr>
                <% } %>
                </tbody>
            </table>
            </div>
            <p>Totale: <%= HtmlUtils.htmlEscape(valuta.format(ordine.getTotaleOrdine())) %></p>
        <% } %>
        <% if (ordineConsultato == null) { %>
        <form method="post" action="${pageContext.request.contextPath}/ordini/nuovo">
            <input type="hidden" name="azione" value="completa">
            <input type="hidden" name="tokenOrdine" value="${tokenOrdine}">
            <button type="submit" <%= prenotazioni.isEmpty() ? "disabled" : "" %>>Completa ordine</button>
        </form>
        <% } else { %>
            <p><a href="${pageContext.request.contextPath}/ordini/modifica">Torna alla ricerca ordini</a></p>
        <% } %>
    <% } else if (clienteScelto != null) { %>
        <p><a href="${pageContext.request.contextPath}/ordini/nuovo?ricomincia=true">Indietro</a></p>
    <% } %>

</body>
</html>
