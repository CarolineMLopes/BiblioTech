package com.biblioteca.model;

/**
 * Operador do sistema (quem faz login). Espelha a tabela 'bibliotecarios'.
 * A senha nunca e guardada em texto puro - apenas o hash.
 */
public class Bibliotecario {

    private int id;
    private String nome;
    private String login;

    public Bibliotecario() {
    }

    public Bibliotecario(int id, String nome, String login) {
        this.id = id;
        this.nome = nome;
        this.login = login;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }
}
