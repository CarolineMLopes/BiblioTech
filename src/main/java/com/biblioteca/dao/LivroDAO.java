package com.biblioteca.dao;

import com.biblioteca.model.Livro;
import com.biblioteca.util.ConnectionFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO da entidade Livro. Acesso a tabela 'livros'.
 */
public class LivroDAO {

    /**
     * Insere um novo livro e devolve o id gerado.
     */
    public int inserir(Livro livro) {
        String sql = "INSERT INTO livros "
                   + "(titulo, autor, editora, ano_publicacao, isbn, "
                   + "quantidade_disponivel, categoria, descricao) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, livro.getTitulo());
            stmt.setString(2, livro.getAutor());
            stmt.setString(3, livro.getEditora());
            stmt.setInt(4, livro.getAnoPublicacao());
            stmt.setString(5, livro.getIsbn());
            stmt.setInt(6, livro.getQuantidadeDisponivel());
            stmt.setString(7, livro.getCategoria());
            stmt.setString(8, livro.getDescricao());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    int idGerado = rs.getInt(1);
                    livro.setId(idGerado);
                    return idGerado;
                }
            }
            return 0;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir livro: " + e.getMessage(), e);
        }
    }

    /**
     * Lista todos os livros, ordenados por titulo.
     */
    public List<Livro> listarTodos() {
        String sql = "SELECT * FROM livros ORDER BY titulo";
        List<Livro> livros = new ArrayList<>();

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                livros.add(montarLivro(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar livros: " + e.getMessage(), e);
        }
        return livros;
    }

    /**
     * Lista apenas os livros com pelo menos 1 exemplar disponivel.
     */
    public List<Livro> listarDisponiveis() {
        String sql = "SELECT * FROM livros WHERE quantidade_disponivel > 0 ORDER BY titulo";
        List<Livro> livros = new ArrayList<>();

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                livros.add(montarLivro(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar livros disponiveis: " + e.getMessage(), e);
        }
        return livros;
    }

    /**
     * Busca um livro pelo id. Retorna null se nao encontrar.
     */
    public Livro buscarPorId(int id) {
        String sql = "SELECT * FROM livros WHERE id = ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return montarLivro(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar livro por id: " + e.getMessage(), e);
        }
        return null;
    }

    /**
     * Busca livros por titulo, autor OU categoria (busca parcial e flexivel).
     * O mesmo termo e testado nos tres campos.
     */
    public List<Livro> buscar(String termo) {
        String sql = "SELECT * FROM livros "
                   + "WHERE titulo LIKE ? OR autor LIKE ? OR categoria LIKE ? "
                   + "ORDER BY titulo";
        List<Livro> livros = new ArrayList<>();

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            String like = "%" + termo + "%";
            stmt.setString(1, like);
            stmt.setString(2, like);
            stmt.setString(3, like);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    livros.add(montarLivro(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar livros: " + e.getMessage(), e);
        }
        return livros;
    }

    /**
     * Atualiza os dados de um livro existente.
     */
    public boolean atualizar(Livro livro) {
        String sql = "UPDATE livros SET "
                   + "titulo = ?, autor = ?, editora = ?, ano_publicacao = ?, "
                   + "isbn = ?, quantidade_disponivel = ?, categoria = ?, descricao = ? "
                   + "WHERE id = ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, livro.getTitulo());
            stmt.setString(2, livro.getAutor());
            stmt.setString(3, livro.getEditora());
            stmt.setInt(4, livro.getAnoPublicacao());
            stmt.setString(5, livro.getIsbn());
            stmt.setInt(6, livro.getQuantidadeDisponivel());
            stmt.setString(7, livro.getCategoria());
            stmt.setString(8, livro.getDescricao());
            stmt.setInt(9, livro.getId());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar livro: " + e.getMessage(), e);
        }
    }

    /**
     * Ajusta a quantidade disponivel somando 'delta' (use -1 ao emprestar, +1 ao devolver).
     * Util para ser chamado pelo fluxo de emprestimo.
     */
    public boolean ajustarQuantidade(int idLivro, int delta) {
        String sql = "UPDATE livros SET quantidade_disponivel = quantidade_disponivel + ? "
                   + "WHERE id = ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, delta);
            stmt.setInt(2, idLivro);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao ajustar quantidade do livro: " + e.getMessage(), e);
        }
    }

    // ---------------------------------------------------------------------
    private Livro montarLivro(ResultSet rs) throws SQLException {
        Livro l = new Livro();
        l.setId(rs.getInt("id"));
        l.setTitulo(rs.getString("titulo"));
        l.setAutor(rs.getString("autor"));
        l.setEditora(rs.getString("editora"));
        l.setAnoPublicacao(rs.getInt("ano_publicacao"));
        l.setIsbn(rs.getString("isbn"));
        l.setQuantidadeDisponivel(rs.getInt("quantidade_disponivel"));
        l.setCategoria(rs.getString("categoria"));
        l.setDescricao(rs.getString("descricao"));
        return l;
    }
}
