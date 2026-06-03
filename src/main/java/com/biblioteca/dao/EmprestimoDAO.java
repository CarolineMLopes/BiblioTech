package com.biblioteca.dao;

import com.biblioteca.model.Emprestimo;
import com.biblioteca.util.ConnectionFactory;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO da entidade Emprestimo. Acesso a tabela 'emprestimos'.
 *
 * Algumas operacoes (registrar/devolver) envolvem DUAS tabelas: alem de
 * gravar o emprestimo, ajustam a quantidade disponivel do livro. Por isso
 * usamos TRANSACAO (commit/rollback) para manter o banco consistente.
 */
public class EmprestimoDAO {

    // SELECT base com JOIN para trazer nome do usuario e titulo do livro.
    private static final String SELECT_BASE =
            "SELECT e.*, u.nome AS nome_usuario, l.titulo AS titulo_livro "
          + "FROM emprestimos e "
          + "JOIN usuarios u ON e.id_usuario = u.id "
          + "JOIN livros l ON e.id_livro = l.id ";

    /**
     * Registra um emprestimo e decrementa a quantidade disponivel do livro,
     * tudo dentro de uma transacao. Retorna o id do emprestimo gerado.
     */
    public int registrar(Emprestimo emp) {
        String sqlEmprestimo = "INSERT INTO emprestimos "
                + "(id_usuario, id_livro, data_emprestimo, data_devolucao_prevista, status) "
                + "VALUES (?, ?, ?, ?, 'ATIVO')";
        String sqlBaixaLivro = "UPDATE livros SET quantidade_disponivel = quantidade_disponivel - 1 "
                + "WHERE id = ? AND quantidade_disponivel > 0";

        Connection conn = null;
        try {
            conn = ConnectionFactory.getConnection();
            conn.setAutoCommit(false); // inicia a transacao

            // 1) tenta dar baixa no estoque do livro
            try (PreparedStatement stmtLivro = conn.prepareStatement(sqlBaixaLivro)) {
                stmtLivro.setInt(1, emp.getIdLivro());
                int linhas = stmtLivro.executeUpdate();
                if (linhas == 0) {
                    // nenhum exemplar disponivel -> aborta
                    conn.rollback();
                    throw new RuntimeException("Livro sem exemplares disponiveis.");
                }
            }

            // 2) insere o emprestimo
            int idGerado;
            try (PreparedStatement stmtEmp =
                         conn.prepareStatement(sqlEmprestimo, Statement.RETURN_GENERATED_KEYS)) {
                stmtEmp.setInt(1, emp.getIdUsuario());
                stmtEmp.setInt(2, emp.getIdLivro());
                stmtEmp.setDate(3, Date.valueOf(emp.getDataEmprestimo()));
                stmtEmp.setDate(4, Date.valueOf(emp.getDataDevolucaoPrevista()));
                stmtEmp.executeUpdate();

                try (ResultSet rs = stmtEmp.getGeneratedKeys()) {
                    idGerado = rs.next() ? rs.getInt(1) : 0;
                }
            }

            conn.commit(); // confirma as duas operacoes juntas
            emp.setId(idGerado);
            return idGerado;

        } catch (SQLException e) {
            rollbackSilencioso(conn);
            throw new RuntimeException("Erro ao registrar emprestimo: " + e.getMessage(), e);
        } finally {
            fecharSilencioso(conn);
        }
    }

    /**
     * Registra a devolucao: marca data_devolucao_real, status = DEVOLVIDO
     * e devolve 1 exemplar ao estoque do livro. Tambem em transacao.
     */
    public boolean devolver(int idEmprestimo) {
        String sqlBuscaLivro = "SELECT id_livro FROM emprestimos WHERE id = ? AND status <> 'DEVOLVIDO'";
        String sqlDevolucao = "UPDATE emprestimos SET data_devolucao_real = ?, status = 'DEVOLVIDO' "
                + "WHERE id = ?";
        String sqlRepoeLivro = "UPDATE livros SET quantidade_disponivel = quantidade_disponivel + 1 "
                + "WHERE id = ?";

        Connection conn = null;
        try {
            conn = ConnectionFactory.getConnection();
            conn.setAutoCommit(false);

            // 1) descobre qual livro repor (e garante que ainda nao foi devolvido)
            int idLivro;
            try (PreparedStatement stmt = conn.prepareStatement(sqlBuscaLivro)) {
                stmt.setInt(1, idEmprestimo);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return false; // emprestimo inexistente ou ja devolvido
                    }
                    idLivro = rs.getInt("id_livro");
                }
            }

            // 2) atualiza o emprestimo
            try (PreparedStatement stmt = conn.prepareStatement(sqlDevolucao)) {
                stmt.setDate(1, Date.valueOf(LocalDate.now()));
                stmt.setInt(2, idEmprestimo);
                stmt.executeUpdate();
            }

            // 3) repoe o exemplar
            try (PreparedStatement stmt = conn.prepareStatement(sqlRepoeLivro)) {
                stmt.setInt(1, idLivro);
                stmt.executeUpdate();
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            rollbackSilencioso(conn);
            throw new RuntimeException("Erro ao devolver emprestimo: " + e.getMessage(), e);
        } finally {
            fecharSilencioso(conn);
        }
    }

    /**
     * Renova um emprestimo ativo: estende a data prevista de devolucao
     * em 'dias' a partir da data prevista atual.
     */
    public boolean renovar(int idEmprestimo, int dias) {
        String sql = "UPDATE emprestimos "
                   + "SET data_devolucao_prevista = DATE_ADD(data_devolucao_prevista, INTERVAL ? DAY) "
                   + "WHERE id = ? AND status = 'ATIVO'";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, dias);
            stmt.setInt(2, idEmprestimo);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao renovar emprestimo: " + e.getMessage(), e);
        }
    }

    /**
     * Lista emprestimos ativos. Antes, atualiza para ATRASADO os que
     * passaram da data prevista (mantem o status coerente).
     */
    public List<Emprestimo> listarAtivos() {
        atualizarAtrasados();
        String sql = SELECT_BASE + "WHERE e.status = 'ATIVO' ORDER BY e.data_devolucao_prevista";
        return executarLista(sql);
    }

    /**
     * Lista emprestimos atrasados (apos atualizar o status dos vencidos).
     */
    public List<Emprestimo> listarAtrasados() {
        atualizarAtrasados();
        String sql = SELECT_BASE + "WHERE e.status = 'ATRASADO' ORDER BY e.data_devolucao_prevista";
        return executarLista(sql);
    }

    /**
     * Lista todos os emprestimos de um usuario especifico.
     * Atende o requisito "listagem de empréstimos por usuário".
     */
    public List<Emprestimo> listarPorUsuario(int idUsuario) {
        atualizarAtrasados();
        String sql = SELECT_BASE + "WHERE e.id_usuario = ? ORDER BY e.data_emprestimo DESC";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idUsuario);
            try (ResultSet rs = stmt.executeQuery()) {
                List<Emprestimo> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(montarEmprestimo(rs));
                }
                return lista;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar emprestimos do usuario: " + e.getMessage(), e);
        }
    }

    /**
     * Relatorio: emprestimos cuja data_emprestimo esta entre inicio e fim (inclusive).
     */
    public List<Emprestimo> relatorioPorPeriodo(LocalDate inicio, LocalDate fim) {
        atualizarAtrasados();
        String sql = SELECT_BASE
                   + "WHERE e.data_emprestimo BETWEEN ? AND ? "
                   + "ORDER BY e.data_emprestimo";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, Date.valueOf(inicio));
            stmt.setDate(2, Date.valueOf(fim));
            try (ResultSet rs = stmt.executeQuery()) {
                List<Emprestimo> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(montarEmprestimo(rs));
                }
                return lista;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao gerar relatorio por periodo: " + e.getMessage(), e);
        }
    }

    /**
     * Marca como ATRASADO todo emprestimo ATIVO cuja data prevista ja passou.
     * Chamado internamente antes das listagens.
     */
    public void atualizarAtrasados() {
        String sql = "UPDATE emprestimos SET status = 'ATRASADO' "
                   + "WHERE status = 'ATIVO' AND data_devolucao_prevista < CURDATE()";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar atrasados: " + e.getMessage(), e);
        }
    }

    // ---------------------------------------------------------------------
    // Auxiliares
    // ---------------------------------------------------------------------

    private List<Emprestimo> executarLista(String sql) {
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            List<Emprestimo> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(montarEmprestimo(rs));
            }
            return lista;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar emprestimos: " + e.getMessage(), e);
        }
    }

    private Emprestimo montarEmprestimo(ResultSet rs) throws SQLException {
        Emprestimo e = new Emprestimo();
        e.setId(rs.getInt("id"));
        e.setIdUsuario(rs.getInt("id_usuario"));
        e.setIdLivro(rs.getInt("id_livro"));
        e.setDataEmprestimo(rs.getDate("data_emprestimo").toLocalDate());
        e.setDataDevolucaoPrevista(rs.getDate("data_devolucao_prevista").toLocalDate());

        Date devReal = rs.getDate("data_devolucao_real");
        e.setDataDevolucaoReal(devReal != null ? devReal.toLocalDate() : null);

        e.setStatus(rs.getString("status"));
        // campos vindos do JOIN
        e.setNomeUsuario(rs.getString("nome_usuario"));
        e.setTituloLivro(rs.getString("titulo_livro"));
        return e;
    }

    private void rollbackSilencioso(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
        }
    }

    private void fecharSilencioso(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException ignored) {
            }
        }
    }
}
