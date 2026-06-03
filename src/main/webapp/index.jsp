<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="pt-br">
<head>
    <meta charset="UTF-8">
    <title>BiblioTech - Início</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilo.css">
</head>
<body>
    <%@ include file="/views/_header.jspf" %>

    <div class="container">
        <div class="card">
            <h2>Bem-vindo ao Sistema de Gerenciamento de Biblioteca</h2>
            <p>Escolha um módulo para começar:</p>
        </div>

        <div class="cards-home">
            <a href="${pageContext.request.contextPath}/usuarios">
                <h3>👤 Usuários</h3>
                <p>Cadastrar, buscar e editar leitores</p>
            </a>
            <a href="${pageContext.request.contextPath}/livros">
                <h3>📖 Livros</h3>
                <p>Acervo, disponibilidade e busca</p>
            </a>
            <a href="${pageContext.request.contextPath}/emprestimos">
                <h3>🔄 Empréstimos</h3>
                <p>Registrar, devolver e renovar</p>
            </a>
            <a href="${pageContext.request.contextPath}/emprestimos?acao=relatorio">
                <h3>📊 Relatórios</h3>
                <p>Empréstimos por período</p>
            </a>
        </div>
    </div>
</body>
</html>
