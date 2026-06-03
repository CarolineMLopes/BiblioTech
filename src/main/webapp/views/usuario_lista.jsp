<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="pt-br">
<head>
    <meta charset="UTF-8">
    <title>Usuários - BiblioTech</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilo.css">
</head>
<body>
    <%@ include file="/views/_header.jspf" %>

    <div class="container">
        <div class="card">
            <h2>Usuários</h2>

            <c:if test="${param.ok == '1'}">
                <div class="msg msg-ok">Usuário salvo com sucesso!</div>
            </c:if>

            <div class="toolbar">
                <form action="${pageContext.request.contextPath}/usuarios" method="get">
                    <input type="hidden" name="acao" value="buscar">
                    <div style="flex:1">
                        <label>Buscar por nome</label>
                        <input type="text" name="nome" value="${termo}" placeholder="Digite parte do nome">
                    </div>
                    <button type="submit">Buscar</button>
                </form>
                <a class="btn" href="${pageContext.request.contextPath}/usuarios?acao=novo">+ Novo usuário</a>
            </div>

            <table>
                <thead>
                    <tr>
                        <th>ID</th><th>Nome</th><th>E-mail</th><th>Telefone</th>
                        <th>Tipo</th><th>Cadastro</th><th>Ações</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="u" items="${usuarios}">
                        <tr>
                            <td>${u.id}</td>
                            <td>${u.nome}</td>
                            <td>${u.email}</td>
                            <td>${u.telefone}</td>
                            <td>${u.tipoUsuario}</td>
                            <td>${u.dataCadastro}</td>
                            <td>
                                <a class="btn btn-sm" href="${pageContext.request.contextPath}/usuarios?acao=editar&id=${u.id}">Editar</a>
                                <a class="btn btn-sm btn-sec" href="${pageContext.request.contextPath}/usuarios?acao=emprestimos&id=${u.id}">Empréstimos</a>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty usuarios}">
                        <tr><td colspan="7">Nenhum usuário encontrado.</td></tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>
</body>
</html>
