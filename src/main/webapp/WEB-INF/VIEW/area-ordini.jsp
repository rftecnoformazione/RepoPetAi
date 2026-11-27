<%@ page contentType="text/html;charset=UTF-8" session="false" %>
<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <title>Area ordini</title>
</head>
<body>
    <%@ include file="riquadro-utente.jspf" %>
    <h1>Area ordini</h1>
    <% if (request.getAttribute("ordineCompletato") != null) { %>
        <section role="status" style="padding:1rem; border:1px solid #287043; background:#eaf6ee; color:#173d25">
            <strong>Ordine inviato</strong>
            <p>L’ordine n. ${ordineCompletato} è pronto per essere elaborato.</p>
        </section>
    <% } %>
    <ul>
        <li><a href="${pageContext.request.contextPath}/ordini/nuovo?ricomincia=true">Nuovo ordine</a></li>
        <li><a href="${pageContext.request.contextPath}/ordini/modifica">Modifica ordine</a></li>
    </ul>
    <a href="${pageContext.request.contextPath}/dipendente/home">Home personale</a>
</body>
</html>
