package sistemaBiblioteca.dao;

import sistemaBiblioteca.model.Emprestimo;
import sistemaBiblioteca.dao.Conexao; // Conexao já existe no seu projeto

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EmprestimoDAO {

    // ======================================
    // MAPEAR RESULTSET → OBJETO
    // ======================================
    private Emprestimo mapResultSetToEmprestimo(ResultSet rs) throws SQLException {
        Emprestimo e = new Emprestimo();
        e.setId(rs.getInt("id"));
        e.setUsuarioId(rs.getInt("usuario_id"));
        e.setLivroId(rs.getInt("livro_id"));

        Date dEmp = rs.getDate("data_emprestimo");
        if (dEmp != null) e.setDataEmprestimo(dEmp.toLocalDate());

        Date dPrev = rs.getDate("data_devolucao_prevista");
        if (dPrev != null) e.setDataDevolucaoPrevista(dPrev.toLocalDate());

        Date dReal = rs.getDate("data_devolucao_real");
        e.setDataDevolucaoReal(dReal != null ? dReal.toLocalDate() : null);

        e.setDevolvido(rs.getBoolean("devolvido"));
        e.setRenovado(rs.getBoolean("renovado"));

        return e;
    }

    // ======================================
    // INSERIR NOVO EMPRÉSTIMO (retorna id gerado ou -1)
    // ======================================
    public int inserir(Emprestimo e) {
        String sql = """
            INSERT INTO emprestimo (
                usuario_id, livro_id,
                data_emprestimo, data_devolucao_prevista,
                data_devolucao_real,
                devolvido, renovado
            ) VALUES (?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, e.getUsuarioId());
            stmt.setInt(2, e.getLivroId());
            stmt.setDate(3, Date.valueOf(e.getDataEmprestimo()));
            stmt.setDate(4, Date.valueOf(e.getDataDevolucaoPrevista()));

            if (e.getDataDevolucaoReal() != null)
                stmt.setDate(5, Date.valueOf(e.getDataDevolucaoReal()));
            else
                stmt.setNull(5, Types.DATE);

            stmt.setBoolean(6, e.isDevolvido());
            stmt.setBoolean(7, e.isRenovado());

            int affected = stmt.executeUpdate();
            if (affected == 0) return -1;

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
            return -1;

        } catch (SQLException ex) {
            throw new RuntimeException("Erro ao inserir empréstimo", ex);
        }
    }

    // ======================================
    // BUSCAR POR ID (Optional)
    // ======================================
    public Optional<Emprestimo> buscarPorId(int id) {
        String sql = "SELECT * FROM emprestimo WHERE id = ?";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return Optional.of(mapResultSetToEmprestimo(rs));
            }
            return Optional.empty();

        } catch (SQLException ex) {
            throw new RuntimeException("Erro ao buscar empréstimo por ID", ex);
        }
    }

    // ======================================
    // LISTAR TODOS
    // ======================================
    public List<Emprestimo> listarTodos() {
        List<Emprestimo> lista = new ArrayList<>();
        String sql = "SELECT * FROM emprestimo";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(mapResultSetToEmprestimo(rs));
            }

        } catch (SQLException ex) {
            throw new RuntimeException("Erro ao listar empréstimos", ex);
        }

        return lista;
    }

    // ======================================
    // ATUALIZAR (renovar / devolver)
    // ======================================
    public boolean atualizar(Emprestimo e) {
        String sql = """
            UPDATE emprestimo
            SET usuario_id=?, livro_id=?, data_emprestimo=?, 
                data_devolucao_prevista=?, data_devolucao_real=?, 
                devolvido=?, renovado=?
            WHERE id=?
        """;

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, e.getUsuarioId());
            stmt.setInt(2, e.getLivroId());
            stmt.setDate(3, Date.valueOf(e.getDataEmprestimo()));
            stmt.setDate(4, Date.valueOf(e.getDataDevolucaoPrevista()));

            if (e.getDataDevolucaoReal() != null)
                stmt.setDate(5, Date.valueOf(e.getDataDevolucaoReal()));
            else
                stmt.setNull(5, Types.DATE);

            stmt.setBoolean(6, e.isDevolvido());
            stmt.setBoolean(7, e.isRenovado());
            stmt.setInt(8, e.getId());

            return stmt.executeUpdate() > 0;

        } catch (SQLException ex) {
            throw new RuntimeException("Erro ao atualizar empréstimo", ex);
        }
    }

    // ======================================
    // DELETAR EMPRÉSTIMO
    // ======================================
    public boolean deletar(int id) {
        String sql = "DELETE FROM emprestimo WHERE id = ?";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;

        } catch (SQLException ex) {
            throw new RuntimeException("Erro ao deletar empréstimo", ex);
        }
    }

    // ======================================
    // MÉTODOS ÚTEIS PARA REGRAS DE NEGÓCIO
    // ======================================

    // conta empréstimos não devolvidos do usuário
    public int contarEmprestimosAtivos(int usuarioId) {
        String sql = "SELECT COUNT(*) FROM emprestimo WHERE usuario_id = ? AND devolvido = 0";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, usuarioId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }

        } catch (SQLException ex) {
            throw new RuntimeException("Erro ao contar empréstimos ativos", ex);
        }
        return 0;
    }

    // verifica se o usuário tem algum empréstimo atrasado
    public boolean usuarioTemAtraso(int usuarioId) {
        String sql = """
            SELECT COUNT(*) 
            FROM emprestimo
            WHERE usuario_id = ?
              AND devolvido = 0
              AND data_devolucao_prevista < CURDATE()
        """;

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, usuarioId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }

        } catch (SQLException ex) {
            throw new RuntimeException("Erro ao verificar atraso do usuário", ex);
        }
        return false;
    }

    // verifica se um empréstimo já foi renovado
    public boolean jaRenovou(int emprestimoId) {
        String sql = "SELECT renovado FROM emprestimo WHERE id = ?";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, emprestimoId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getBoolean("renovado");
            }

        } catch (SQLException ex) {
            throw new RuntimeException("Erro ao verificar renovação", ex);
        }
        return false;
    }
}
