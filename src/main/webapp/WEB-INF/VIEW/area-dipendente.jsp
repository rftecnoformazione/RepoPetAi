<%@ page contentType="text/html;charset=UTF-8" session="false" %>
<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <title>${titolo}</title>
</head>
<body>
    <%@ include file="riquadro-utente.jspf" %>
    <h1>${titolo}</h1>
    <a href="${pageContext.request.contextPath}/dipendente/home">Home personale</a>
</body>
</html>
