package com.biblioteca.model;

import java.time.LocalDate;

/**
 * Entidade que representa um registro da tabela 'usuarios'.
 * Cada atributo corresponde a uma coluna do banco.
 */
public class Usuario {

    private int id;
    private String nome;
    private String email;
    private String telefone;
    private String endereco;
    private String tipoUsuario;      // ESTUDANTE, PROFESSOR ou FUNCIONARIO
    private LocalDate dataCadastro;

    // Construtor vazio: usado ao montar o objeto campo a campo (ex.: vindo de formulario).
    public Usuario() {
    }

    // Construtor completo: util ao ler uma linha do banco no DAO.
    public Usuario(int id, String nome, String email, String telefone,
                   String endereco, String tipoUsuario, LocalDate dataCadastro) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.telefone = telefone;
        this.endereco = endereco;
        this.tipoUsuario = tipoUsuario;
        this.dataCadastro = dataCadastro;
    }

    // Getters e Setters ----------------------------------------------------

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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public String getTipoUsuario() {
        return tipoUsuario;
    }

    public void setTipoUsuario(String tipoUsuario) {
        this.tipoUsuario = tipoUsuario;
    }

    public LocalDate getDataCadastro() {
        return dataCadastro;
    }

    public void setDataCadastro(LocalDate dataCadastro) {
        this.dataCadastro = dataCadastro;
    }
}
