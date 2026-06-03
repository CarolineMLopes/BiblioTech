<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="pt-br">
<head>
    <meta charset="UTF-8">
    <title>Cadastro de Usuário - BiblioTech</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilo.css">
</head>
<body>
    <%@ include file="/views/_header.jspf" %>

    <div class="container">
        <div class="card">
            <h2><c:choose><c:when test="${usuario != null && usuario.id > 0}">Editar usuário</c:when><c:otherwise>Novo usuário</c:otherwise></c:choose></h2>

            <c:if test="${erro != null}">
                <div class="msg msg-erro">${erro}</div>
            </c:if>

            <form action="${pageContext.request.contextPath}/usuarios" method="post">
                <%-- Campo oculto: presente apenas na edicao --%>
                <c:if test="${usuario != null && usuario.id > 0}">
                    <input type="hidden" name="id" value="${usuario.id}">
                </c:if>

                <label>Nome *</label>
                <input type="text" name="nome" value="${usuario.nome}" required>

                <label>E-mail *</label>
                <input type="email" name="email" value="${usuario.email}" required>

                <label>Telefone</label>
                <input type="text" name="telefone" value="${usuario.telefone}">

                <label>Endereço</label>
                <input type="text" name="endereco" value="${usuario.endereco}">

                <label>Tipo de usuário *</label>
                <select name="tipoUsuario" required>
                    <option value="ESTUDANTE"   ${usuario.tipoUsuario == 'ESTUDANTE'   ? 'selected' : ''}>Estudante</option>
                    <option value="PROFESSOR"   ${usuario.tipoUsuario == 'PROFESSOR'   ? 'selected' : ''}>Professor</option>
                    <option value="FUNCIONARIO" ${usuario.tipoUsuario == 'FUNCIONARIO' ? 'selected' : ''}>Funcionário</option>
                </select>

                <br>
                <button type="submit">Salvar</button>
                <a class="btn btn-sec" href="${pageContext.request.contextPath}/usuarios">Cancelar</a>
            </form>
        </div>
    </div>
</body>
</html>
