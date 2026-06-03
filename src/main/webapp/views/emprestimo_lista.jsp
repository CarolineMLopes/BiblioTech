<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="pt-br">
<head>
    <meta charset="UTF-8">
    <title>Empréstimos - BiblioTech</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilo.css">
</head>
<body>
    <%@ include file="/views/_header.jspf" %>

    <div class="container">
        <div class="card">
            <h2>Empréstimos</h2>

            <c:if test="${param.msg == 'registrado'}"><div class="msg msg-ok">Empréstimo registrado!</div></c:if>
            <c:if test="${param.msg == 'devolvido'}"><div class="msg msg-ok">Devolução registrada!</div></c:if>
            <c:if test="${param.msg == 'renovado'}"><div class="msg msg-ok">Empréstimo renovado por +7 dias!</div></c:if>

            <div class="toolbar">
                <a class="btn ${filtro == 'ativos' ? '' : 'btn-sec'}" href="${pageContext.request.contextPath}/emprestimos?acao=ativos">Ativos</a>
                <a class="btn ${filtro == 'atrasados' ? 'btn-warn' : 'btn-sec'}" href="${pageContext.request.contextPath}/emprestimos?acao=atrasados">Atrasados</a>
                <a class="btn" href="${pageContext.request.contextPath}/emprestimos?acao=novo" style="margin-left:auto">+ Novo empréstimo</a>
            </div>

            <table>
                <thead>
                    <tr>
                        <th>ID</th><th>Usuário</th><th>Livro</th><th>Empréstimo</th>
                        <th>Devolução prevista</th><th>Status</th><th>Ações</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="e" items="${emprestimos}">
                        <tr>
                            <td>${e.id}</td>
                            <td>${e.nomeUsuario}</td>
                            <td>${e.tituloLivro}</td>
                            <td>${e.dataEmprestimo}</td>
                            <td>${e.dataDevolucaoPrevista}</td>
                            <td>
                                <span class="badge badge-${e.status == 'ATIVO' ? 'ativo' : (e.status == 'ATRASADO' ? 'atrasado' : 'devolvido')}">
                                    ${e.status}
                                </span>
                            </td>
                            <td>
                                <form action="${pageContext.request.contextPath}/emprestimos" method="post" style="display:inline">
                                    <input type="hidden" name="acao" value="devolver">
                                    <input type="hidden" name="id" value="${e.id}">
                                    <button type="submit" class="btn btn-sm btn-sec">Devolver</button>
                                </form>
                                <form action="${pageContext.request.contextPath}/emprestimos" method="post" style="display:inline">
                                    <input type="hidden" name="acao" value="renovar">
                                    <input type="hidden" name="id" value="${e.id}">
                                    <button type="submit" class="btn btn-sm btn-warn">Renovar</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty emprestimos}">
                        <tr><td colspan="7">Nenhum empréstimo nesta categoria.</td></tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>
</body>
</html>
