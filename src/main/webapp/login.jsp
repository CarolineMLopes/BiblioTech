<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="pt-br">
<head>
    <meta charset="UTF-8">
    <title>Login - BiblioTech</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilo.css">
    <style>
        .login-box { max-width: 360px; margin: 80px auto; }
        .login-box h1 { text-align: center; color: #2c3e50; margin-bottom: 6px; }
        .login-box p.sub { text-align: center; color: #7f8c8d; margin-bottom: 18px; font-size: 14px; }
    </style>
</head>
<body>
    <div class="login-box">
        <h1>📚 BiblioTech</h1>
        <p class="sub">Sistema de Gerenciamento de Biblioteca</p>

        <div class="card">
            <c:if test="${erro != null}"><div class="msg msg-erro">${erro}</div></c:if>
            <c:if test="${param.msg == 'saiu'}"><div class="msg msg-ok">Sessão encerrada.</div></c:if>

            <form action="${pageContext.request.contextPath}/login" method="post">
                <label>Login</label>
                <input type="text" name="login" required autofocus>

                <label>Senha</label>
                <input type="password" name="senha" required>

                <br>
                <button type="submit" style="width:100%">Entrar</button>
            </form>
        </div>
    </div>
</body>
</html>
