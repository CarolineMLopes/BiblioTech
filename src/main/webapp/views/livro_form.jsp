<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="pt-br">
<head>
    <meta charset="UTF-8">
    <title>Cadastro de Livro - BiblioTech</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilo.css">
</head>
<body>
    <%@ include file="/views/_header.jspf" %>

    <div class="container">
        <div class="card">
            <h2><c:choose><c:when test="${livro != null && livro.id > 0}">Editar livro</c:when><c:otherwise>Novo livro</c:otherwise></c:choose></h2>

            <c:if test="${erro != null}">
                <div class="msg msg-erro">${erro}</div>
            </c:if>

            <form action="${pageContext.request.contextPath}/livros" method="post">
                <c:if test="${livro != null && livro.id > 0}">
                    <input type="hidden" name="id" value="${livro.id}">
                </c:if>

                <label>Título *</label>
                <input type="text" name="titulo" value="${livro.titulo}" required>

                <label>Autor *</label>
                <input type="text" name="autor" value="${livro.autor}" required>

                <label>Editora</label>
                <input type="text" name="editora" value="${livro.editora}">

                <label>Ano de publicação</label>
                <input type="number" name="anoPublicacao" value="${livro.anoPublicacao > 0 ? livro.anoPublicacao : ''}">

                <label>ISBN</label>
                <input type="text" name="isbn" value="${livro.isbn}">

                <label>Quantidade disponível</label>
                <input type="number" name="quantidadeDisponivel" min="0" value="${livro.quantidadeDisponivel}">

                <label>Categoria</label>
                <input type="text" name="categoria" value="${livro.categoria}">

                <label>Descrição</label>
                <textarea name="descricao" rows="3">${livro.descricao}</textarea>

                <br>
                <button type="submit">Salvar</button>
                <a class="btn btn-sec" href="${pageContext.request.contextPath}/livros">Cancelar</a>
            </form>
        </div>
    </div>
</body>
</html>
