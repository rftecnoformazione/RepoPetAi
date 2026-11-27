<%@ page contentType="text/html;charset=UTF-8" session="false" %>
<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <title>Login dipendente</title>
</head>
<body>
    <h1>Login dipendente</h1>
    <p role="alert" ${empty errore ? 'hidden' : ''}>${errore}</p>
    <form method="post" action="${pageContext.request.contextPath}/dipendente/login">
        <div>
            <label for="email">Email</label>
            <input id="email" name="email" type="email" autocomplete="username" required>
        </div>
        <div>
            <label for="password">Password</label>
            <input id="password" name="password" type="password" autocomplete="current-password" required>
        </div>
        <button type="submit">Accedi</button>
    </form>
</body>
</html>
