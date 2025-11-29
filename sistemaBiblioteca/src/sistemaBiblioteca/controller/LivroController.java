package sistemaBiblioteca.controller;

import sistemaBiblioteca.model.Livro;
import sistemaBiblioteca.service.LivroService;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class LivroController {

    private final LivroService service = new LivroService();
    private final Scanner scanner = new Scanner(System.in);

    public void menuLivros(Scanner sc) {

        while (true) {
            System.out.println("\n=== MENU LIVROS ===");
            System.out.println("1 - Cadastrar");
            System.out.println("2 - Listar");
            System.out.println("3 - Editar");
            System.out.println("4 - Deletar");
            System.out.println("0 - Voltar");

            System.out.print("Opção: ");
            String opcao = scanner.nextLine();

            switch (opcao) {
                case "1" -> cadastrar();
                case "2" -> listar();
                case "3" -> editar();
                case "4" -> deletar();
                case "0" -> { return; }
                default -> System.out.println("Opção inválida.");
            }
        }
    }

    // ============================================
    // CADASTRAR
    // ============================================
    private void cadastrar() {
        Livro livro = new Livro();

        System.out.print("Título: ");
        livro.setTitulo(scanner.nextLine());

        System.out.print("Autor: ");
        livro.setAutor(scanner.nextLine());

        System.out.print("Categoria: ");
        livro.setCategoria(scanner.nextLine());

        System.out.print("Exemplares totais: ");
        int total = Integer.parseInt(scanner.nextLine());
        livro.setExemplaresTotais(total);
        livro.setExemplaresDisponiveis(total);  // Disponíveis começa igual ao total

        livro.setTotalEmprestimos(0);
        livro.setAtivo(true);

        boolean sucesso = service.cadastrarLivro(livro); // <--- nome correto

        if (sucesso)
            System.out.println("Livro cadastrado com sucesso!");
        else
            System.out.println("Erro ao cadastrar livro.");
    }

    // ============================================
    // LISTAR
    // ============================================
    private void listar() {
        List<Livro> lista = service.listarTodos();

        System.out.println("\n=== LISTA DE LIVROS ===");
        if (lista.isEmpty()) {
            System.out.println("Nenhum livro encontrado.");
            return;
        }

        for (Livro l : lista) {
            System.out.println(l);
        }
    }

    // ============================================
    // EDITAR
    // ============================================
    private void editar() {
        System.out.print("Informe o ID do livro a editar: ");

        int id = Integer.parseInt(scanner.nextLine());

        Optional<Livro> optLivro = service.buscarPorId(id);
        if (optLivro.isEmpty()) {
            System.out.println("Livro não encontrado!");
            return;
        }

        Livro livro = optLivro.get();

        System.out.println("Editando livro: " + livro.getTitulo());

        System.out.print("Novo título (" + livro.getTitulo() + "): ");
        String titulo = scanner.nextLine();
        if (!titulo.isBlank()) {
            livro.setTitulo(titulo);
        }

        System.out.print("Novo autor (" + livro.getAutor() + "): ");
        String autor = scanner.nextLine();
        if (!autor.isBlank()) {
            livro.setAutor(autor);
        }

        System.out.print("Nova categoria (" + livro.getCategoria() + "): ");
        String categoria = scanner.nextLine();
        if (!categoria.isBlank()) {
            livro.setCategoria(categoria);
        }

        System.out.print("Exemplares totais (" + livro.getExemplaresTotais() + "): ");
        String tot = scanner.nextLine();
        if (!tot.isBlank()) {
            int novosTotais = Integer.parseInt(tot);
            livro.setExemplaresTotais(novosTotais);

            if (livro.getExemplaresDisponiveis() > novosTotais) {
                livro.setExemplaresDisponiveis(novosTotais);
            }
        }

        boolean atualizado = service.atualizarLivro(livro); // <--- nome correto

        if (atualizado)
            System.out.println("Livro atualizado!");
        else
            System.out.println("Erro ao atualizar livro.");
    }

    // ============================================
    // DELETAR 
    // ============================================
    private void deletar() {
        System.out.print("Informe o ID do livro a deletar: ");
        int id = Integer.parseInt(scanner.nextLine());

        Optional<Livro> opt = service.buscarPorId(id);
        if (opt.isEmpty()) {
            System.out.println("Livro não encontrado!");
            return;
        }

        boolean removido = service.deletarLivro(id);

        if (removido)
            System.out.println("Livro deletado com sucesso!");
        else
            System.out.println("Erro ao deletar livro.");
    }

}
