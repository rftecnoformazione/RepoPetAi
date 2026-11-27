<%@ page contentType="text/html;charset=UTF-8" session="false" %>
<%@ page import="java.util.List,java.util.Objects,it.rf.gestpet.model.Ordine,it.rf.gestpet.service.OrdineService" %>
<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <title>Ordini di laboratorio</title>
    <style>
        table { width: 100%; border-collapse: collapse; }
        th, td { padding: 0.5rem; border-bottom: 1px solid #ccc; text-align: left; }
        thead th { background: #f3f3f3; }
    </style>
</head>
<body>
    <%@ include file="riquadro-utente.jspf" %>
    <h1>Ordini di laboratorio</h1>
    <% if (request.getAttribute("erroreLaboratorio") != null) { %>
        <p role="alert"><%= HtmlUtils.htmlEscape(request.getAttribute("erroreLaboratorio").toString()) %></p>
    <% } %>
    <% if (request.getAttribute("esitoLaboratorio") != null) { %>
        <p role="status"><%= HtmlUtils.htmlEscape(request.getAttribute("esitoLaboratorio").toString()) %></p>
    <% } %>
    <% List<?> ordini = (List<?>) request.getAttribute("ordiniLaboratorio"); %>
    <% if (ordini.isEmpty()) { %>
        <p>Nessun ordine inviato o in corso assegnato.</p>
    <% } else { %>
        <table>
            <thead><tr>
                <th scope="col">Ordine</th><th scope="col">Cliente</th><th scope="col">Animale</th>
                <th scope="col">Data</th><th scope="col">Ora di arrivo</th><th scope="col">Stato</th><th scope="col">Azione</th>
            </tr></thead>
            <tbody>
            <% for (Object voce : ordini) {
                Ordine ordine = (Ordine) voce;
                boolean inviato = OrdineService.haStato(ordine, OrdineService.STATO_INVIATO);
                String destinazione = inviato ? OrdineService.STATO_IN_CORSO : OrdineService.STATO_CONCLUSO;
                Cliente clienteOrdine = ordine.getCliente();
                String nomeCliente = clienteOrdine == null ? "Non registrato"
                        : clienteOrdine.getNomeCliente() + " " + clienteOrdine.getCognomeCliente();
            %>
                <tr>
                    <th scope="row"><%= ordine.getIdOrdine() %></th>
                    <td><%= HtmlUtils.htmlEscape(nomeCliente) %></td>
                    <td><%= HtmlUtils.htmlEscape(Objects.toString(ordine.getPet().getNomePet(), "Animale senza nome")) %></td>
                    <td><%= Objects.toString(ordine.getDataErogazioneServizi(), "") %></td>
                    <td><%= Objects.toString(ordine.getOraInizio(), "") %></td>
                    <td><%= HtmlUtils.htmlEscape(ordine.getStatoOrdine().getNomeStatoOrdine()) %></td>
                    <td>
                        <form method="post" action="${pageContext.request.contextPath}/ordini/laboratorio">
                            <input type="hidden" name="tokenOrdine" value="${tokenOrdine}">
                            <input type="hidden" name="idOrdine" value="<%= ordine.getIdOrdine() %>">
                            <input type="hidden" name="destinazione" value="<%= destinazione %>">
                            <button type="submit"><%= inviato ? "Prendi in carico" : "Concludi ordine" %></button>
                        </form>
                    </td>
                </tr>
            <% } %>
            </tbody>
        </table>
    <% } %>
</body>
</html>
