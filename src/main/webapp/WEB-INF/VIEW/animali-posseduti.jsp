<%@ page contentType="text/html;charset=UTF-8" session="false" %>
<%@ page import="java.util.List,it.rf.gestpet.model.Pet,org.springframework.web.util.HtmlUtils" %>
<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <title>Animali posseduti</title>
</head>
<body>
    <%@ include file="riquadro-utente.jspf" %>
    <h1>Animali posseduti</h1>
    <% List<?> animali = (List<?>) request.getAttribute("animali"); %>
    <% if (animali.isEmpty()) { %>
        <p>Non hai ancora animali associati al tuo account.</p>
    <% } else { %>
        <ul>
            <% for (Object animale : animali) {
                Pet pet = (Pet) animale;
                String nome = pet.getNomePet();
            %>
                <li><%= nome == null ? "Animale senza nome" : HtmlUtils.htmlEscape(nome) %></li>
            <% } %>
        </ul>
    <% } %>
    <a href="${pageContext.request.contextPath}/cliente/home">Area personale cliente</a>
</body>
</html>
