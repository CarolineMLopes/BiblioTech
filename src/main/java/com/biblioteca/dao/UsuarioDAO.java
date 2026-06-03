package com.biblioteca.dao;

import com.biblioteca.model.Usuario;
import com.biblioteca.util.ConnectionFactory;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) da entidade Usuario.
 *
 * Concentra todo o acesso ao banco referente a tabela 'usuarios'.
 * Boas praticas aplicadas:
 *   - PreparedStatement (evita SQL Injection)
 *   - try-with-resources (fecha Connection/Statement/ResultSet automaticamente)
 *   - tratamento de excecao envolvendo SQLException em RuntimeException
 */
public class UsuarioDAO {

    /**
     * Insere um novo usuario e devolve o id gerado pelo banco.
     */
    public int inserir(Usuario usuario) {
        String sql = "INSERT INTO usuarios "
                   + "(nome, email, telefone, endereco, tipo_usuario, data_cadastro) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, usuario.getNome());
            stmt.setString(2, usuario.getEmail());
            stmt.setString(3, usuario.getTelefone());
            stmt.setString(4, usuario.getEndereco());
            stmt.setString(5, usuario.getTipoUsuario());
            stmt.setDate(6, Date.valueOf(usuario.getDataCadastro()));

            stmt.executeUpdate();

            // Recupera o id auto-incremento gerado
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    int idGerado = rs.getInt(1);
                    usuario.setId(idGerado);
                    return idGerado;
                }
            }
            return 0;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir usuario: " + e.getMessage(), e);
        }
    }

    /**
     * Lista todos os usuarios cadastrados, ordenados por nome.
     */
    public List<Usuario> listarTodos() {
        String sql = "SELECT * FROM usuarios ORDER BY nome";
        List<Usuario> usuarios = new ArrayList<>();

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                usuarios.add(montarUsuario(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar usuarios: " + e.getMessage(), e);
        }
        return usuarios;
    }

    /**
     * Busca um usuario pelo id. Retorna null se nao encontrar.
     */
    public Usuario buscarPorId(int id) {
        String sql = "SELECT * FROM usuarios WHERE id = ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return montarUsuario(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar usuario por id: " + e.getMessage(), e);
        }
        return null;
    }

    /**
     * Busca usuarios cujo nome contenha o texto informado (busca parcial).
     */
    public List<Usuario> buscarPorNome(String nome) {
        String sql = "SELECT * FROM usuarios WHERE nome LIKE ? ORDER BY nome";
        List<Usuario> usuarios = new ArrayList<>();

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + nome + "%");

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    usuarios.add(montarUsuario(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar usuario por nome: " + e.getMessage(), e);
        }
        return usuarios;
    }

    /**
     * Atualiza os dados de um usuario existente (identificado pelo id).
     * Retorna true se alguma linha foi alterada.
     */
    public boolean atualizar(Usuario usuario) {
        String sql = "UPDATE usuarios SET "
                   + "nome = ?, email = ?, telefone = ?, endereco = ?, tipo_usuario = ? "
                   + "WHERE id = ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, usuario.getNome());
            stmt.setString(2, usuario.getEmail());
            stmt.setString(3, usuario.getTelefone());
            stmt.setString(4, usuario.getEndereco());
            stmt.setString(5, usuario.getTipoUsuario());
            stmt.setInt(6, usuario.getId());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar usuario: " + e.getMessage(), e);
        }
    }

    // ---------------------------------------------------------------------
    // Metodo auxiliar: converte a linha atual do ResultSet em um Usuario.
    // Evita repetir o mesmo codigo de leitura em varios metodos.
    // ---------------------------------------------------------------------
    private Usuario montarUsuario(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getInt("id"));
        u.setNome(rs.getString("nome"));
        u.setEmail(rs.getString("email"));
        u.setTelefone(rs.getString("telefone"));
        u.setEndereco(rs.getString("endereco"));
        u.setTipoUsuario(rs.getString("tipo_usuario"));
        u.setDataCadastro(rs.getDate("data_cadastro").toLocalDate());
        return u;
    }
}
