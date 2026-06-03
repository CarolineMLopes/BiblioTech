package com.biblioteca.controller;

import com.biblioteca.dao.LivroDAO;
import com.biblioteca.model.Livro;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Controller (Servlet) do modulo de Livros.
 * Mesmo padrao do UsuarioServlet: parametro 'acao' decide a operacao.
 */
@WebServlet("/livros")
public class LivroServlet extends HttpServlet {

    private final LivroDAO livroDAO = new LivroDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String acao = request.getParameter("acao");
        if (acao == null) acao = "listar";

        switch (acao) {
            case "novo":
                request.getRequestDispatcher("/views/livro_form.jsp").forward(request, response);
                break;

            case "editar":
                int id = Integer.parseInt(request.getParameter("id"));
                request.setAttribute("livro", livroDAO.buscarPorId(id));
                request.getRequestDispatcher("/views/livro_form.jsp").forward(request, response);
                break;

            case "buscar":
                String termo = request.getParameter("termo");
                List<Livro> encontrados = (termo == null || termo.isBlank())
                        ? livroDAO.listarTodos()
                        : livroDAO.buscar(termo);
                request.setAttribute("livros", encontrados);
                request.setAttribute("termo", termo);
                request.getRequestDispatcher("/views/livro_lista.jsp").forward(request, response);
                break;

            case "disponiveis":
                request.setAttribute("livros", livroDAO.listarDisponiveis());
                request.setAttribute("somenteDisponiveis", true);
                request.getRequestDispatcher("/views/livro_lista.jsp").forward(request, response);
                break;

            case "listar":
            default:
                request.setAttribute("livros", livroDAO.listarTodos());
                request.getRequestDispatcher("/views/livro_lista.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String idStr = request.getParameter("id");
        String titulo = request.getParameter("titulo");
        String autor = request.getParameter("autor");

        // Validacao no servidor
        if (titulo == null || titulo.isBlank() || autor == null || autor.isBlank()) {
            request.setAttribute("erro", "Título e autor são obrigatórios.");
            request.getRequestDispatcher("/views/livro_form.jsp").forward(request, response);
            return;
        }

        Livro livro = new Livro();
        livro.setTitulo(titulo.trim());
        livro.setAutor(autor.trim());
        livro.setEditora(request.getParameter("editora"));
        livro.setAnoPublicacao(parseIntSeguro(request.getParameter("anoPublicacao")));
        livro.setIsbn(request.getParameter("isbn"));
        livro.setQuantidadeDisponivel(parseIntSeguro(request.getParameter("quantidadeDisponivel")));
        livro.setCategoria(request.getParameter("categoria"));
        livro.setDescricao(request.getParameter("descricao"));

        try {
            if (idStr == null || idStr.isBlank()) {
                livroDAO.inserir(livro);
            } else {
                livro.setId(Integer.parseInt(idStr));
                livroDAO.atualizar(livro);
            }
        } catch (RuntimeException e) {
            request.setAttribute("erro", "Não foi possível salvar: ISBN já cadastrado ou dado inválido.");
            request.setAttribute("livro", livro);
            request.getRequestDispatcher("/views/livro_form.jsp").forward(request, response);
            return;
        }

        response.sendRedirect(request.getContextPath() + "/livros?acao=listar&ok=1");
    }

    /** Converte String para int, devolvendo 0 se vazio/invalido. */
    private int parseIntSeguro(String valor) {
        if (valor == null || valor.isBlank()) return 0;
        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
