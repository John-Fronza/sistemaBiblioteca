package sistemaBiblioteca.model;

public class Livro {
	private int id;
	private String titulo;
	private String autor;
	private String categoria;
	private int exemplaresTotais = 1;
	private int exemplaresDisponiveis = 1;
	private int totalEmprestimos = 0;
	private boolean ativo = true;
	
	public Livro() {}
	
	public Livro(String titulo, String autor, String categoria, int exemplaresTotais) {
		this.titulo = titulo;
		this.autor = autor;
		this.categoria = categoria;
		setExemplaresTotais(exemplaresTotais);
	}

	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}

	public String getTitulo() {
		return titulo;
	}
	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public String getAutor() {
		return autor;
	}
	public void setAutor(String autor) {
		this.autor = autor;
	}

	public String getCategoria() {
		return categoria;
	}
	public void setCategoria(String categoria) {
		this.categoria = categoria;
	}

	public int getExemplaresTotais() {
		return exemplaresTotais;
	}
	public void setExemplaresTotais(int exemplaresTotais) {
		if (exemplaresTotais < 0)
			exemplaresTotais = 0;
		int delta = exemplaresTotais - this.exemplaresTotais;
		this.exemplaresTotais = exemplaresTotais;
		this.exemplaresTotais = Math.max(0, this.exemplaresDisponiveis + delta);
	}

	public int getExemplaresDisponiveis() {
		return exemplaresDisponiveis;
	}
	public void setExemplaresDisponiveis(int exemplaresDisponiveis) {
		if (exemplaresDisponiveis < 0)
			exemplaresDisponiveis = 0;
		this.exemplaresDisponiveis = Math.min(exemplaresDisponiveis, this.exemplaresTotais);
	}

	public int getTotalEmprestimos() {
		return totalEmprestimos;
	}
	public void setTotalEmprestimos(int totalEmprestimos) {
		this.totalEmprestimos = totalEmprestimos;
	}

	public boolean isAtivo() {
		return ativo;
	}
	public void setAtivo(boolean ativo) {
		this.ativo = ativo;
	}
	
	public boolean disponivelParaEmprestimo() {
		return ativo && exemplaresDisponiveis > 0;
	}
	
	public boolean registrarEmprestimo() {
		if (!disponivelParaEmprestimo())
			return false;
		exemplaresDisponiveis--;
		totalEmprestimos++;
		return true;
	}
	
	public void registrarDevolucao() {
		if (exemplaresDisponiveis <exemplaresTotais) {
			exemplaresDisponiveis++;
		}
	}
	
	@Override
	public String toString() {
		return String.format(
			"ID:%d | Título:%s | Autor:%s | Cat:%s | Disponíveis:%d/%d | Emprestimos:%d | Ativo:%s",
			id, titulo, autor, categoria, exemplaresDisponiveis, exemplaresTotais, totalEmprestimos,
			ativo ? "Sim" : "Não"
		);
	}
	
	

}
