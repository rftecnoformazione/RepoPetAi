<%@ page contentType="text/html;charset=UTF-8" session="false" %>
<%@ page import="java.text.NumberFormat,java.util.List,java.util.Locale,java.util.Objects,it.rf.gestpet.model.Ordine,it.rf.gestpet.service.OrdineService" %>
<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <title>Modifica ordine</title>
    <style>
        .elenco-ordini { overflow-x: auto; }
        .elenco-ordini table { width: 100%; border-collapse: collapse; }
        .elenco-ordini th, .elenco-ordini td { padding: 0.5rem; border-bottom: 1px solid #ccc; text-align: left; }
        .elenco-ordini thead th { background: #f3f3f3; }
    </style>
</head>
<body>
    <header style="display:flex; align-items:flex-start; gap:1rem">
        <a href="${pageContext.request.contextPath}/ordini">Area ordini</a>
        <%@ include file="riquadro-utente.jspf" %>
    </header>
    <h1>Modifica ordine</h1>
    <form method="get" action="${pageContext.request.contextPath}/ordini/modifica">
        <label for="dataErogazione">Data di erogazione</label>
        <input type="date" id="dataErogazione" name="dataErogazione" value="${dataCercata}">
        <label for="stato">Stato</label>
        <select id="stato" name="stato">
            <option value="">Tutti gli stati</option>
            <% for (Object voce : (List<?>) request.getAttribute("statiOrdine")) {
                String stato = (String) voce;
            %>
                <option value="<%= HtmlUtils.htmlEscape(stato) %>"
                        <%= stato.equals(request.getAttribute("statoCercato")) ? "selected" : "" %>><%= HtmlUtils.htmlEscape(stato) %></option>
            <% } %>
        </select>
        <button type="submit">Cerca</button>
    </form>
    <% if (request.getAttribute("erroreRicerca") != null) { %>
        <p role="alert"><%= HtmlUtils.htmlEscape(request.getAttribute("erroreRicerca").toString()) %></p>
    <% } %>
    <% if (request.getAttribute("esitoRicerca") != null) { %>
        <p role="status"><%= HtmlUtils.htmlEscape(request.getAttribute("esitoRicerca").toString()) %></p>
    <% } %>
    <% List<?> ordini = (List<?>) request.getAttribute("ordini"); %>
    <% if (ordini != null && ordini.isEmpty()) { %>
        <p role="status">Nessun ordine corrisponde alla ricerca.</p>
    <% } else if (ordini != null) {
        NumberFormat formatoPrezzo = NumberFormat.getCurrencyInstance(Locale.ITALY);
    %>
        <div class="elenco-ordini">
            <table>
                <thead>
                    <tr>
                        <th scope="col">Ordine</th>
                        <th scope="col">Cliente</th>
                        <th scope="col">Animale</th>
                        <th scope="col">Data di erogazione</th>
                        <th scope="col">Totale</th>
                        <th scope="col">Stato</th>
                        <th scope="col">Azioni</th>
                    </tr>
                </thead>
                <tbody>
                    <% for (Object voce : ordini) {
                        Ordine ordine = (Ordine) voce;
                        Cliente clienteOrdine = ordine.getCliente();
                        String nomeCliente = clienteOrdine == null ? "Non registrato"
                                : clienteOrdine.getNomeCliente() + " " + clienteOrdine.getCognomeCliente();
                        String nomeAnimale = Objects.toString(ordine.getPet().getNomePet(), "Animale senza nome");
                        String totale = ordine.getTotaleOrdine() == null ? "Non registrato"
                                : formatoPrezzo.format(ordine.getTotaleOrdine());
                    %>
                        <tr>
                            <th scope="row"><%= ordine.getIdOrdine() %></th>
                            <td><%= HtmlUtils.htmlEscape(nomeCliente) %></td>
                            <td><%= HtmlUtils.htmlEscape(nomeAnimale) %></td>
                            <td><%= Objects.toString(ordine.getDataErogazioneServizi(), "Non registrata") %></td>
                            <td><%= HtmlUtils.htmlEscape(totale) %></td>
                            <td><%= ordine.getStatoOrdine() == null ? "Non assegnato"
                                    : HtmlUtils.htmlEscape(Objects.toString(ordine.getStatoOrdine().getNomeStatoOrdine(), "Non assegnato")) %></td>
                            <td>
                                <%
                                    boolean modificabile = OrdineService.haStato(ordine, OrdineService.STATO_IN_PREPARAZIONE);
                                %>
                                <form method="get" action="${pageContext.request.contextPath}/ordini/nuovo">
                                    <input type="hidden" name="idBozza" value="<%= ordine.getIdOrdine() %>">
                                    <button type="submit"><%= modificabile ? "Modifica ordine" : "Apri ordine" %></button>
                                </form>
                                <% if (modificabile) { %>
                                    <details>
                                        <summary>Elimina bozza</summary>
                                        <form method="post" action="${pageContext.request.contextPath}/ordini/modifica/elimina-bozza">
                                            <input type="hidden" name="idOrdine" value="<%= ordine.getIdOrdine() %>">
                                            <input type="hidden" name="tokenOrdine" value="${tokenOrdine}">
                                            <button type="submit">Conferma eliminazione</button>
                                        </form>
                                    </details>
                                <% } %>
                            </td>
                        </tr>
                    <% } %>
                </tbody>
            </table>
        </div>
    <% } %>
</body>
</html>
