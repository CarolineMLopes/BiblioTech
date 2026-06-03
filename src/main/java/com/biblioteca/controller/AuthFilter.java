package com.biblioteca.controller;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Filtro de autenticacao: intercepta TODAS as requisicoes e exige sessao
 * ativa (atributo 'operador'). Sem login, redireciona para a tela de login.
 *
 * Recursos publicos (login, logout, CSS) sao liberados.
 */
@WebFilter("/*")
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String contexto = request.getContextPath();
        String caminho = request.getRequestURI().substring(contexto.length());

        // Recursos liberados sem login
        boolean publico = caminho.equals("/login")
                || caminho.equals("/logout")
                || caminho.equals("/login.jsp")
                || caminho.startsWith("/css/");

        HttpSession sessao = request.getSession(false);
        boolean logado = (sessao != null && sessao.getAttribute("operador") != null);

        if (publico || logado) {
            chain.doFilter(req, res); // segue o fluxo normal
        } else {
            response.sendRedirect(contexto + "/login");
        }
    }
}
