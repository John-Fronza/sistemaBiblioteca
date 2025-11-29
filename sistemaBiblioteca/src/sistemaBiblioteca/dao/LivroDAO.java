package sistemaBiblioteca.dao;

import sistemaBiblioteca.model.Livro;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LivroDAO {

    // ======================
    // Mapear ResultSet → Livro
    // ======================
    private Livro mapResultSetToLivro(ResultSet rs) throws SQLException {
        Livro l = new Livro();
        l.setId(rs.getInt("id"));
        l.setTitulo(rs.getString("titulo"));
        l.setAutor(rs.getString("autor"));
        l.setCategoria(rs.getString("categoria"));
        l.setExemplaresTotais(rs.getInt("exemplares_totais"));
        l.setExemplaresDisponiveis(rs.getInt("exemplares_disponiveis"));
        l.setTotalEmprestimos(rs.getInt("total_emprestimos"));
        l.setAtivo(rs.getBoolean("ativo"));
        return l;
    }

    // ======================
    // Inserir novo livro
    // ======================
    public boolean inserir(Livro livro) {
        String sql = """
                INSERT INTO livro 
                (titulo, autor, categoria, exemplares_totais, exemplares_disponiveis, total_emprestimos, ativo)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, livro.getTitulo());
            stmt.setString(2, livro.getAutor());
            stmt.setString(3, livro.getCategoria());
            stmt.setInt(4, livro.getExemplaresTotais());
            stmt.setInt(5, livro.getExemplaresDisponiveis());
            stmt.setInt(6, livro.getTotalEmprestimos());
            stmt.setBoolean(7, livro.isAtivo());

            int rows = stmt.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir livro", e);
        }
    }

    // ======================
    // Buscar por ID (Optional)
    // ======================
    public Optional<Livro> buscarPorId(int id) {
        String sql = "SELECT * FROM livro WHERE id = ?";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Livro l = mapResultSetToLivro(rs);
                return Optional.of(l);
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar livro por ID", e);
        }
    }

    // ======================
    // Listar todos
    // ======================
    public List<Livro> listarTodos() {
        List<Livro> lista = new ArrayList<>();
        String sql = "SELECT * FROM livro";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Livro l = mapResultSetToLivro(rs);
                lista.add(l);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar livros", e);
        }

        return lista;
    }

    // ======================
    // Atualizar livro
    // ======================
    public boolean atualizar(Livro livro) {
        String sql = """
                UPDATE livro SET 
                    titulo=?, autor=?, categoria=?, 
                    exemplares_totais=?, exemplares_disponiveis=?, 
                    total_emprestimos=?, ativo=?
                WHERE id=?
                """;

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, livro.getTitulo());
            stmt.setString(2, livro.getAutor());
            stmt.setString(3, livro.getCategoria());
            stmt.setInt(4, livro.getExemplaresTotais());
            stmt.setInt(5, livro.getExemplaresDisponiveis());
            stmt.setInt(6, livro.getTotalEmprestimos());
            stmt.setBoolean(7, livro.isAtivo());
            stmt.setInt(8, livro.getId());

            int rows = stmt.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar livro", e);
        }
    }

	 // ======================
	 // DELETAR LIVRO (FÍSICO)
	 // ======================
	 public boolean deletar(int id) {
	     String sql = "DELETE FROM livro WHERE id = ?";
	
	     try (Connection conn = Conexao.getConnection();
	          PreparedStatement stmt = conn.prepareStatement(sql)) {
	
	         stmt.setInt(1, id);
	         int linhas = stmt.executeUpdate();
	
	         return linhas > 0;
	
	     } catch (SQLException e) {
	         throw new RuntimeException("Erro ao deletar livro", e);
	     }
	 }

}
