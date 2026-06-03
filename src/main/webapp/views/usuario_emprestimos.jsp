<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="pt-br">
<head>
    <meta charset="UTF-8">
    <title>Empréstimos do Usuário - BiblioTech</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilo.css">
</head>
<body>
    <%@ include file="/views/_header.jspf" %>

    <div class="container">
        <div class="card">
            <h2>Empréstimos de ${usuario.nome}</h2>
            <p><strong>E-mail:</strong> ${usuario.email} &nbsp;|&nbsp; <strong>Tipo:</strong> ${usuario.tipoUsuario}</p>

            <table>
                <thead>
                    <tr>
                        <th>ID</th><th>Livro</th><th>Empréstimo</th>
                        <th>Devolução prevista</th><th>Devolução real</th><th>Status</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="e" items="${emprestimos}">
                        <tr>
                            <td>${e.id}</td>
                            <td>${e.tituloLivro}</td>
                            <td>${e.dataEmprestimo}</td>
                            <td>${e.dataDevolucaoPrevista}</td>
                            <td><c:out value="${e.dataDevolucaoReal}" default="—"/></td>
                            <td>
                                <span class="badge badge-${e.status == 'ATIVO' ? 'ativo' : (e.status == 'ATRASADO' ? 'atrasado' : 'devolvido')}">
                                    ${e.status}
                                </span>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty emprestimos}">
                        <tr><td colspan="6">Este usuário não possui empréstimos.</td></tr>
                    </c:if>
                </tbody>
            </table>

            <a class="btn btn-sec" href="${pageContext.request.contextPath}/usuarios">Voltar</a>
        </div>
    </div>
</body>
</html>
