package sistemaBiblioteca.service;

import sistemaBiblioteca.dao.LivroDAO;
import sistemaBiblioteca.model.Livro;

import java.util.List;
import java.util.Optional;

public class LivroService {

    private LivroDAO livroDAO;

    public LivroService() {
        this.livroDAO = new LivroDAO();
    }

    // --------------------------------------------------------------
    // Cadastrar Livro
    // --------------------------------------------------------------
    public boolean cadastrarLivro(Livro livro) {

        if (livro.getTitulo() == null || livro.getTitulo().isBlank()) {
            System.out.println("Título não pode ser vazio.");
            return false;
        }

        if (livro.getAutor() == null || livro.getAutor().isBlank()) {
            System.out.println("Autor não pode ser vazio.");
            return false;
        }

        if (livro.getCategoria() == null || livro.getCategoria().isBlank()) {
            System.out.println("Categoria não pode ser vazia.");
            return false;
        }

        // Exemplares não podem ser zero ou negativos
        if (livro.getExemplaresTotais() <= 0) {
            System.out.println("O número total de exemplares deve ser maior que zero.");
            return false;
        }

        // Disponíveis deve começar igual ao total se não setado manualmente
        if (livro.getExemplaresDisponiveis() < 0 || livro.getExemplaresDisponiveis() > livro.getExemplaresTotais()) {
            System.out.println("Quantidade de exemplares disponíveis inválida.");
            return false;
        }

        return livroDAO.inserir(livro);
    }

    // --------------------------------------------------------------
    // Buscar por ID
    // --------------------------------------------------------------
    public Optional<Livro> buscarPorId(int id) {
        return livroDAO.buscarPorId(id);
    }

    // --------------------------------------------------------------
    // Listar todos
    // --------------------------------------------------------------
    public List<Livro> listarTodos() {
        return livroDAO.listarTodos();
    }

    // --------------------------------------------------------------
    // Atualizar livro
    // --------------------------------------------------------------
    public boolean atualizarLivro(Livro livro) {

        if (livro.getId() <= 0) {
            System.out.println("ID inválido para atualização.");
            return false;
        }

        Optional<Livro> existente = livroDAO.buscarPorId(livro.getId());
        if (existente.isEmpty()) {
            System.out.println("Livro não encontrado.");
            return false;
        }

        // Algumas regras simples
        if (livro.getTitulo() == null || livro.getTitulo().isBlank()) {
            System.out.println("Título não pode ser vazio.");
            return false;
        }

        if (livro.getExemplaresTotais() < livro.getTotalEmprestimos()) {
            System.out.println("O total de exemplares não pode ser menor que o total de empréstimos já realizados.");
            return false;
        }

        // Ajustar exemplares disponíveis se necessário
        if (livro.getExemplaresDisponiveis() > livro.getExemplaresTotais()) {
            livro.setExemplaresDisponiveis(livro.getExemplaresTotais());
        }

        return livroDAO.atualizar(livro);
    }

    // ================================
    // DELETAR (físico)
    // ================================
    public boolean deletarLivro(int id) {
        return livroDAO.deletar(id);
    }
}
