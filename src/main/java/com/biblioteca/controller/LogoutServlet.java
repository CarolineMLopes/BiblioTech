package com.biblioteca.controller;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Encerra a sessao do operador (logout) e volta para a tela de login.
 */
@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        HttpSession sessao = request.getSession(false); // nao cria nova se nao existir
        if (sessao != null) {
            sessao.invalidate(); // descarta todos os atributos da sessao
        }
        response.sendRedirect(request.getContextPath() + "/login?msg=saiu");
    }
}
