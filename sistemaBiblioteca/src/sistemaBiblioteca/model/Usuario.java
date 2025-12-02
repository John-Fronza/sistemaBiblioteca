package sistemaBiblioteca.model;

public class Usuario {
	private int id;
	private String nome;
	private String email;
	private String telefone;
	boolean ativo;
	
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
	
	public boolean isAtivo() {
		return ativo;
	}
	public void setAtivo(boolean ativo) {
		this.ativo = ativo;
	}
	
	public boolean podeEmprestar() {
		return true;
	}
	
	public void desativar() {
		ativo = false;
	}

	@Override
	public String toString() {
	    return String.format(
	        "ID:%d | Nome:%s | Email:%s | Telefone:%s | Ativo:%s",
	        id, nome, email, telefone,
	        ativo ? "Sim" : "Não"
	    );
	}

	
	
}
