package com.biblioteca.controller;

import com.biblioteca.dao.EmprestimoDAO;
import com.biblioteca.dao.UsuarioDAO;
import com.biblioteca.model.Usuario;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/**
 * Controller (Servlet) do modulo de Usuarios.
 *
 * Usa um unico Servlet com o parametro 'acao' decidindo a operacao
 * (padrao Front Controller simplificado). As telas (JSP) ficam em /views.
 */
@WebServlet("/usuarios")
public class UsuarioServlet extends HttpServlet {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final EmprestimoDAO emprestimoDAO = new EmprestimoDAO();

    /**
     * GET trata as acoes de leitura/navegacao:
     * listar (padrao), novo, editar, buscar, emprestimos.
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String acao = request.getParameter("acao");
        if (acao == null) acao = "listar";

        switch (acao) {
            case "novo":
                // Abre o formulario em branco
                request.getRequestDispatcher("/views/usuario_form.jsp").forward(request, response);
                break;

            case "editar":
                int id = Integer.parseInt(request.getParameter("id"));
                request.setAttribute("usuario", usuarioDAO.buscarPorId(id));
                request.getRequestDispatcher("/views/usuario_form.jsp").forward(request, response);
                break;

            case "buscar":
                String nome = request.getParameter("nome");
                List<Usuario> encontrados = (nome == null || nome.isBlank())
                        ? usuarioDAO.listarTodos()
                        : usuarioDAO.buscarPorNome(nome);
                request.setAttribute("usuarios", encontrados);
                request.setAttribute("termo", nome);
                request.getRequestDispatcher("/views/usuario_lista.jsp").forward(request, response);
                break;

            case "emprestimos":
                int idUsuario = Integer.parseInt(request.getParameter("id"));
                request.setAttribute("usuario", usuarioDAO.buscarPorId(idUsuario));
                request.setAttribute("emprestimos", emprestimoDAO.listarPorUsuario(idUsuario));
                request.getRequestDispatcher("/views/usuario_emprestimos.jsp").forward(request, response);
                break;

            case "listar":
            default:
                request.setAttribute("usuarios", usuarioDAO.listarTodos());
                request.getRequestDispatcher("/views/usuario_lista.jsp").forward(request, response);
        }
    }

    /**
     * POST trata gravacao: salvar (insere ou atualiza, conforme houver id).
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String idStr = request.getParameter("id");
        String nome = request.getParameter("nome");
        String email = request.getParameter("email");
        String telefone = request.getParameter("telefone");
        String endereco = request.getParameter("endereco");
        String tipo = request.getParameter("tipoUsuario");

        // Validacao no servidor (nunca confiar so no HTML)
        if (nome == null || nome.isBlank() || email == null || email.isBlank() || tipo == null) {
            request.setAttribute("erro", "Nome, e-mail e tipo de usuario sao obrigatorios.");
            request.getRequestDispatcher("/views/usuario_form.jsp").forward(request, response);
            return;
        }

        Usuario usuario = new Usuario();
        usuario.setNome(nome.trim());
        usuario.setEmail(email.trim());
        usuario.setTelefone(telefone);
        usuario.setEndereco(endereco);
        usuario.setTipoUsuario(tipo);

        try {
            if (idStr == null || idStr.isBlank()) {
                // Novo cadastro
                usuario.setDataCadastro(LocalDate.now());
                usuarioDAO.inserir(usuario);
            } else {
                // Atualizacao
                usuario.setId(Integer.parseInt(idStr));
                usuarioDAO.atualizar(usuario);
            }
        } catch (RuntimeException e) {
            // Ex.: e-mail duplicado (UNIQUE) cai aqui
            request.setAttribute("erro", "Nao foi possivel salvar: e-mail ja cadastrado ou dado invalido.");
            request.setAttribute("usuario", usuario);
            request.getRequestDispatcher("/views/usuario_form.jsp").forward(request, response);
            return;
        }

        // Padrao Post-Redirect-Get: evita reenvio do formulario ao atualizar a pagina
        response.sendRedirect(request.getContextPath() + "/usuarios?acao=listar&ok=1");
    }
}
