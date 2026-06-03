package com.biblioteca.controller;

import com.biblioteca.dao.EmprestimoDAO;
import com.biblioteca.dao.LivroDAO;
import com.biblioteca.dao.UsuarioDAO;
import com.biblioteca.model.Emprestimo;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;

/**
 * Controller (Servlet) do modulo de Emprestimos.
 *
 * Concentra: registrar, devolver, renovar, listar (ativos/atrasados/todos)
 * e a tela de relatorio por periodo.
 */
@WebServlet("/emprestimos")
public class EmprestimoServlet extends HttpServlet {

    private final EmprestimoDAO emprestimoDAO = new EmprestimoDAO();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final LivroDAO livroDAO = new LivroDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String acao = request.getParameter("acao");
        if (acao == null) acao = "ativos";

        switch (acao) {
            case "novo":
                // Carrega usuarios e livros disponiveis para os selects do formulario
                request.setAttribute("usuarios", usuarioDAO.listarTodos());
                request.setAttribute("livros", livroDAO.listarDisponiveis());
                request.getRequestDispatcher("/views/emprestimo_form.jsp").forward(request, response);
                break;

            case "atrasados":
                request.setAttribute("emprestimos", emprestimoDAO.listarAtrasados());
                request.setAttribute("filtro", "atrasados");
                request.getRequestDispatcher("/views/emprestimo_lista.jsp").forward(request, response);
                break;

            case "relatorio":
                // Apenas abre a tela; o resultado vem no POST
                request.getRequestDispatcher("/views/relatorio.jsp").forward(request, response);
                break;

            case "ativos":
            default:
                request.setAttribute("emprestimos", emprestimoDAO.listarAtivos());
                request.setAttribute("filtro", "ativos");
                request.getRequestDispatcher("/views/emprestimo_lista.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        String acao = request.getParameter("acao");
        if (acao == null) acao = "";

        switch (acao) {
            case "registrar":
                registrar(request, response);
                break;
            case "devolver":
                emprestimoDAO.devolver(Integer.parseInt(request.getParameter("id")));
                response.sendRedirect(request.getContextPath() + "/emprestimos?acao=ativos&msg=devolvido");
                break;
            case "renovar":
                emprestimoDAO.renovar(Integer.parseInt(request.getParameter("id")), 7);
                response.sendRedirect(request.getContextPath() + "/emprestimos?acao=ativos&msg=renovado");
                break;
            case "relatorio":
                gerarRelatorio(request, response);
                break;
            default:
                response.sendRedirect(request.getContextPath() + "/emprestimos");
        }
    }

    private void registrar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            int idUsuario = Integer.parseInt(request.getParameter("idUsuario"));
            int idLivro = Integer.parseInt(request.getParameter("idLivro"));
            int dias = Integer.parseInt(request.getParameter("dias"));

            Emprestimo emp = new Emprestimo();
            emp.setIdUsuario(idUsuario);
            emp.setIdLivro(idLivro);
            emp.setDataEmprestimo(LocalDate.now());
            emp.setDataDevolucaoPrevista(LocalDate.now().plusDays(dias));

            emprestimoDAO.registrar(emp);
            response.sendRedirect(request.getContextPath() + "/emprestimos?acao=ativos&msg=registrado");

        } catch (RuntimeException e) {
            // Ex.: livro sem exemplares disponiveis
            request.setAttribute("erro", e.getMessage());
            request.setAttribute("usuarios", usuarioDAO.listarTodos());
            request.setAttribute("livros", livroDAO.listarDisponiveis());
            request.getRequestDispatcher("/views/emprestimo_form.jsp").forward(request, response);
        }
    }

    private void gerarRelatorio(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String inicioStr = request.getParameter("inicio");
        String fimStr = request.getParameter("fim");

        if (inicioStr == null || inicioStr.isBlank() || fimStr == null || fimStr.isBlank()) {
            request.setAttribute("erro", "Informe as duas datas do período.");
            request.getRequestDispatcher("/views/relatorio.jsp").forward(request, response);
            return;
        }

        LocalDate inicio = LocalDate.parse(inicioStr);
        LocalDate fim = LocalDate.parse(fimStr);

        request.setAttribute("emprestimos", emprestimoDAO.relatorioPorPeriodo(inicio, fim));
        request.setAttribute("inicio", inicioStr);
        request.setAttribute("fim", fimStr);
        request.getRequestDispatcher("/views/relatorio.jsp").forward(request, response);
    }
}
