<%@ page contentType="text/html;charset=UTF-8" session="false" %>
<%@ page import="java.util.List,java.util.Objects,it.rf.gestpet.model.Cliente,it.rf.gestpet.model.Pet,org.springframework.web.util.HtmlUtils" %>
<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <title>Cambio proprietario</title>
</head>
<body>
    <%@ include file="riquadro-utente.jspf" %>
    <h1>Cambio proprietario</h1>
    <% if (request.getAttribute("messaggio") != null) { %>
        <p role="status"><%= HtmlUtils.htmlEscape(request.getAttribute("messaggio").toString()) %></p>
    <% } %>
    <%
        List<?> animali = (List<?>) request.getAttribute("animali");
        List<?> clienti = (List<?>) request.getAttribute("clienti");
    %>
    <% if (animali.isEmpty() || clienti.isEmpty()) { %>
        <p>Per registrare un cambio servono almeno un animale e un cliente.</p>
    <% } else { %>
        <form method="post" action="${pageContext.request.contextPath}/dipendente/cambio-proprietario">
            <input type="hidden" name="tokenCambio" value="${tokenCambio}">
            <p>
                <label for="idPet">Animale</label>
                <select id="idPet" name="idPet" required>
                    <option value="">Seleziona un animale</option>
                    <% for (Object voce : animali) {
                        Pet pet = (Pet) voce;
                        String nome = Objects.toString(pet.getNomePet(), "Animale senza nome");
                    %>
                        <option value="<%= pet.getIdPet() %>"><%= HtmlUtils.htmlEscape(nome) %> (#<%= pet.getIdPet() %>)</option>
                    <% } %>
                </select>
            </p>
            <p>
                <label for="idCliente">Nuovo proprietario</label>
                <select id="idCliente" name="idCliente" required>
                    <option value="">Seleziona un cliente</option>
                    <% for (Object voce : clienti) {
                        Cliente cliente = (Cliente) voce;
                        String nome = cliente.getNomeCliente() + " " + cliente.getCognomeCliente();
                    %>
                        <option value="<%= cliente.getIdCliente() %>"><%= HtmlUtils.htmlEscape(nome) %> (#<%= cliente.getIdCliente() %>)</option>
                    <% } %>
                </select>
            </p>
            <button type="submit">Conferma cambio</button>
        </form>
    <% } %>
    <p><a href="${pageContext.request.contextPath}/dipendente/home">Home personale</a></p>
</body>
</html>
