<%@ page contentType="text/html;charset=UTF-8" session="false" %>
<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <title>Area personale cliente</title>
</head>
<body>
    <%@ include file="riquadro-utente.jspf" %>
    <h1>Area personale cliente</h1>
    <nav aria-label="Area cliente">
        <a href="${pageContext.request.contextPath}/cliente/animali">Animali posseduti</a>
    </nav>
</body>
</html>
