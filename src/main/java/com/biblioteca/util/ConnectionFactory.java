package com.biblioteca.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Fabrica de conexoes com o banco de dados MySQL.
 *
 * Centraliza os dados de conexao em um unico lugar. Todas as classes DAO
 * vao chamar ConnectionFactory.getConnection() para obter uma conexao.
 */
public class ConnectionFactory {

    // Dados de conexao -----------------------------------------------------
    // useSSL=false e allowPublicKeyRetrieval=true evitam erros comuns no MySQL 8.
    // serverTimezone evita warning de fuso horario.
    private static final String URL =
            "jdbc:mysql://localhost:3306/biblioteca"
          + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Sao_Paulo";
    private static final String USUARIO = "root";
    private static final String SENHA   = "caroline";

    // Bloco estatico: carrega o driver UMA vez quando a classe e usada.
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(
                "Driver do MySQL nao encontrado no classpath. "
              + "Verifique a dependencia mysql-connector-j no pom.xml.", e);
        }
    }

    /**
     * Abre e retorna uma nova conexao com o banco.
     * Quem chamar deve fechar a conexao (de preferencia com try-with-resources).
     *
     * @return uma Connection ativa
     * @throws SQLException se nao conseguir conectar
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }

    // Construtor privado: ninguem deve instanciar esta classe utilitaria.
    private ConnectionFactory() {
    }
}
