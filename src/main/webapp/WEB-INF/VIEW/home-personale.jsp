<%@ page contentType="text/html;charset=UTF-8" session="false" %>
<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <title>Home personale</title>
</head>
<body>
    <%@ include file="riquadro-utente.jspf" %>
    <h1>Home personale</h1>
    <nav aria-label="Aree del personale">
        <a href="${pageContext.request.contextPath}/ordini">Ordini</a>
        <a href="${pageContext.request.contextPath}/dipendente/cambio-proprietario">Cambio proprietario</a>
    </nav>
</body>
</html>
