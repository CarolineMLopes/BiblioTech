<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="pt-br">
<head>
    <meta charset="UTF-8">
    <title>Relatório de Empréstimos - BiblioTech</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilo.css">
</head>
<body>
    <%@ include file="/views/_header.jspf" %>

    <div class="container">
        <div class="card">
            <h2>Relatório de Empréstimos por Período</h2>

            <c:if test="${erro != null}">
                <div class="msg msg-erro">${erro}</div>
            </c:if>

            <form action="${pageContext.request.contextPath}/emprestimos" method="post">
                <input type="hidden" name="acao" value="relatorio">
                <div class="toolbar">
                    <div>
                        <label>Data inicial</label>
                        <input type="date" name="inicio" value="${inicio}" required>
                    </div>
                    <div>
                        <label>Data final</label>
                        <input type="date" name="fim" value="${fim}" required>
                    </div>
                    <button type="submit">Gerar relatório</button>
                </div>
            </form>
        </div>

        <c:if test="${emprestimos != null}">
            <div class="card">
                <h2>Resultado: ${inicio} a ${fim}</h2>
                <p><strong>Total de empréstimos no período:</strong> ${emprestimos.size()}</p>

                <table>
                    <thead>
                        <tr>
                            <th>ID</th><th>Usuário</th><th>Livro</th>
                            <th>Empréstimo</th><th>Devolução prevista</th>
                            <th>Devolução real</th><th>Status</th>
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
                                <td><c:out value="${e.dataDevolucaoReal}" default="—"/></td>
                                <td>
                                    <span class="badge badge-${e.status == 'ATIVO' ? 'ativo' : (e.status == 'ATRASADO' ? 'atrasado' : 'devolvido')}">
                                        ${e.status}
                                    </span>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty emprestimos}">
                            <tr><td colspan="7">Nenhum empréstimo neste período.</td></tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </c:if>
    </div>
</body>
</html>
