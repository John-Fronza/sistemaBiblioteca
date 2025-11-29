package sistemaBiblioteca.dao;

import sistemaBiblioteca.model.Usuario;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UsuarioDAO {
	//======================
	//Método de auxilio para adquirir informações do usuario
	//======================
	
	private Usuario mapResultSetToUsuario(ResultSet rs) throws SQLException {
		Usuario u = new Usuario();
		u.setId(rs.getInt("id"));
		u.setNome(rs.getString("nome"));
		u.setEmail(rs.getString("email"));
		u.setTelefone(rs.getString("telefone"));
		u.setAtivo(rs.getBoolean("ativo"));
		return u;
	}
	
	
	//======================
	//Busca usuários por id
	//======================
	public Optional<Usuario> buscarPorId(int id){
		String sql = "SELECT * FROM usuario WHERE id = ?";
		
		try (Connection conn = Conexao.getConnection();
			PreparedStatement stmt = conn.prepareStatement(sql)) {
			
			stmt.setInt(1, id);
			ResultSet rs = stmt.executeQuery();
			
			if (rs.next()) {
				return Optional.of(mapResultSetToUsuario(rs));
			}
			return Optional.empty();
			
		} catch (Exception e) {
			throw new RuntimeException ("Erro ao buscar usuário por ID", e);
		}
	}
	
	//======================
	//Inserir novo usuário
	//======================
	public void inserir(Usuario usuario) {
		String sql = "INSERT INTO usuario (nome, email, telefone, ativo) VALUES (?, ?, ?, ?)";
		
		try (Connection conn = Conexao.getConnection();
			PreparedStatement stmt = conn.prepareStatement(sql)){
			
			stmt.setString(1, usuario.getNome());
			stmt.setString(2, usuario.getEmail());
			stmt.setString(3, usuario.getTelefone());
			stmt.setBoolean(4, usuario.isAtivo());
			
			stmt.executeUpdate();
			
		} catch (SQLException e) {
			e.printStackTrace();
			throw new RuntimeException("Erro ao inserir usuario", e);
		}
		
				
	}
	
	//======================
	//Listar usuários
	//======================
	public List<Usuario> listarTodos(){
		System.out.println("DEBUG: iniciando consulta no banco");
		List<Usuario> lista = new ArrayList<>();
		String sql = "SELECT * FROM usuario";
		
		try(Connection conn = Conexao.getConnection();
			PreparedStatement stmt = conn.prepareStatement(sql);
			ResultSet rs = stmt.executeQuery()){
			
			System.out.println("Executando consulta de usuários...");
			
			while (rs.next()) {
				System.out.println("Lendo usuário ID = " + rs.getInt("id"));
				lista.add(mapResultSetToUsuario(rs));
			}
			
		} catch (SQLException e) {
			System.out.println("ERRO SQL: " + e.getMessage());
			e.printStackTrace();
		}
		
		return lista;
	}
	
	//======================
	//Atualizar usuário
	//======================
	public void atualizar(Usuario usuario) {
		String sql = "UPDATE usuario SET nome=?, email=?, telefone=?, ativo=? WHERE id=?";
		
		try (Connection conn = Conexao.getConnection();
			PreparedStatement stmt = conn.prepareStatement(sql)){
			
			stmt.setString(1, usuario.getNome());
			stmt.setString(2, usuario.getEmail());
			stmt.setString(3, usuario.getTelefone());
			stmt.setBoolean(4, usuario.isAtivo());
			stmt.setInt(5, usuario.getId());
			
			stmt.executeUpdate();
		} catch (Exception e) {
			throw new RuntimeException("Erro ao atualizar usuário", e);
		}
	}
	
	//======================
	//Deletar usuário
	//======================
	public void deletar(int id) {
		String sql = "DELETE FROM usuario WHERE id=?";
		
		try (Connection conn = Conexao.getConnection();
			PreparedStatement stmt = conn.prepareStatement(sql)){
			
			stmt.setInt(1, id);
			stmt.executeUpdate();
		} catch (Exception e) {
			throw new RuntimeException("Erro ao deletar usuário", e);
		}
	}
}
