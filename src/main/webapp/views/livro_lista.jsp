<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="pt-br">
<head>
    <meta charset="UTF-8">
    <title>Livros - BiblioTech</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilo.css">
</head>
<body>
    <%@ include file="/views/_header.jspf" %>

    <div class="container">
        <div class="card">
            <h2>Acervo de Livros</h2>

            <c:if test="${param.ok == '1'}">
                <div class="msg msg-ok">Livro salvo com sucesso!</div>
            </c:if>
            <c:if test="${somenteDisponiveis}">
                <div class="msg msg-ok">Mostrando apenas livros com exemplares disponíveis.</div>
            </c:if>

            <div class="toolbar">
                <form action="${pageContext.request.contextPath}/livros" method="get">
                    <input type="hidden" name="acao" value="buscar">
                    <div style="flex:1">
                        <label>Buscar por título, autor ou categoria</label>
                        <input type="text" name="termo" value="${termo}" placeholder="Ex.: Machado, Romance...">
                    </div>
                    <button type="submit">Buscar</button>
                </form>
                <a class="btn btn-sec" href="${pageContext.request.contextPath}/livros?acao=disponiveis">Só disponíveis</a>
                <a class="btn" href="${pageContext.request.contextPath}/livros?acao=novo">+ Novo livro</a>
            </div>

            <table>
                <thead>
                    <tr>
                        <th>ID</th><th>Título</th><th>Autor</th><th>Categoria</th>
                        <th>Ano</th><th>Disp.</th><th>Ações</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="l" items="${livros}">
                        <tr>
                            <td>${l.id}</td>
                            <td>${l.titulo}</td>
                            <td>${l.autor}</td>
                            <td>${l.categoria}</td>
                            <td>${l.anoPublicacao}</td>
                            <td>
                                <c:choose>
                                    <c:when test="${l.quantidadeDisponivel > 0}">
                                        <span class="badge badge-devolvido">${l.quantidadeDisponivel}</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge badge-atrasado">0</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td>
                                <a class="btn btn-sm" href="${pageContext.request.contextPath}/livros?acao=editar&id=${l.id}">Editar</a>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty livros}">
                        <tr><td colspan="7">Nenhum livro encontrado.</td></tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>
</body>
</html>
