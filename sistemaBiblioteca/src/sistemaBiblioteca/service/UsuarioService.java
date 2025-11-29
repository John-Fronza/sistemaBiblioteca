package sistemaBiblioteca.service;

import sistemaBiblioteca.dao.UsuarioDAO;
import sistemaBiblioteca.model.Usuario;
import java.util.List;
import java.util.Optional;

public class UsuarioService {
	private final UsuarioDAO dao = new UsuarioDAO();
	
	public Usuario buscarUsuarioPorId(int id) {
		Optional<Usuario> opt = dao.buscarPorId(id);
		
		if (opt.isPresent()) {
			return opt.get();
		} else {
			return null;
		}
	}
	
	public void cadastrarUsuario(Usuario usuario) {
		dao.inserir(usuario);
	}
	
	public List<Usuario> listarUsuarios() {
		return dao.listarTodos();
	}
	
	public void atualizarUsuario(Usuario usuario) {
		dao.atualizar(usuario);
	}
	
	public void deletarUsuario(int id) {
		dao.deletar(id);
	}
}
