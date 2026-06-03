package com.biblioteca.dao;

import com.biblioteca.model.Bibliotecario;
import com.biblioteca.util.ConnectionFactory;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * DAO de autenticacao dos operadores (tabela 'bibliotecarios').
 */
public class BibliotecarioDAO {

    /**
     * Autentica por login + senha. Retorna o Bibliotecario se as credenciais
     * baterem (comparando o hash SHA-256 da senha), ou null caso contrario.
     */
    public Bibliotecario autenticar(String login, String senha) {
        String sql = "SELECT id, nome, login FROM bibliotecarios WHERE login = ? AND senha_hash = ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, login);
            stmt.setString(2, gerarHash(senha));

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Bibliotecario(
                            rs.getInt("id"),
                            rs.getString("nome"),
                            rs.getString("login"));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao autenticar: " + e.getMessage(), e);
        }
        return null;
    }

    /**
     * Gera o hash SHA-256 de uma senha, em hexadecimal minusculo (64 chars).
     * O mesmo algoritmo usado para gravar a senha no banco.
     */
    public static String gerarHash(String senha) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(senha.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Algoritmo SHA-256 indisponivel.", e);
        }
    }
}
