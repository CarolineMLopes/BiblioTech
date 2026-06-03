package com.biblioteca.controller;

import com.biblioteca.dao.BibliotecarioDAO;
import com.biblioteca.model.Bibliotecario;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Trata o login do operador. GET mostra o formulario; POST valida as credenciais.
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final BibliotecarioDAO dao = new BibliotecarioDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        String login = request.getParameter("login");
        String senha = request.getParameter("senha");

        Bibliotecario operador = dao.autenticar(login, senha);

        if (operador != null) {
            // Credenciais corretas: cria a sessao e guarda o operador logado
            HttpSession sessao = request.getSession();
            sessao.setAttribute("operador", operador);
            response.sendRedirect(request.getContextPath() + "/index.jsp");
        } else {
            request.setAttribute("erro", "Login ou senha inválidos.");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
        }
    }
}
