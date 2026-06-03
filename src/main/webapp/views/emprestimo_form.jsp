<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="pt-br">
<head>
    <meta charset="UTF-8">
    <title>Novo Empréstimo - BiblioTech</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilo.css">
</head>
<body>
    <%@ include file="/views/_header.jspf" %>

    <div class="container">
        <div class="card">
            <h2>Registrar Empréstimo</h2>

            <c:if test="${erro != null}">
                <div class="msg msg-erro">${erro}</div>
            </c:if>

            <c:choose>
                <c:when test="${empty livros}">
                    <div class="msg msg-erro">Não há livros disponíveis para empréstimo no momento.</div>
                    <a class="btn btn-sec" href="${pageContext.request.contextPath}/livros">Ver acervo</a>
                </c:when>
                <c:otherwise>
                    <form action="${pageContext.request.contextPath}/emprestimos" method="post">
                        <input type="hidden" name="acao" value="registrar">

                        <label>Usuário *</label>
                        <select name="idUsuario" required>
                            <option value="">Selecione...</option>
                            <c:forEach var="u" items="${usuarios}">
                                <option value="${u.id}">${u.nome} (${u.tipoUsuario})</option>
                            </c:forEach>
                        </select>

                        <label>Livro disponível *</label>
                        <select name="idLivro" required>
                            <option value="">Selecione...</option>
                            <c:forEach var="l" items="${livros}">
                                <option value="${l.id}">${l.titulo} — ${l.autor} (${l.quantidadeDisponivel} disp.)</option>
                            </c:forEach>
                        </select>

                        <label>Prazo de devolução (dias) *</label>
                        <select name="dias" required>
                            <option value="7">7 dias</option>
                            <option value="14" selected>14 dias</option>
                            <option value="21">21 dias</option>
                            <option value="30">30 dias</option>
                        </select>

                        <br>
                        <button type="submit">Registrar empréstimo</button>
                        <a class="btn btn-sec" href="${pageContext.request.contextPath}/emprestimos">Cancelar</a>
                    </form>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</body>
</html>
