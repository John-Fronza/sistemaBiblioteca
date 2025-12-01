package sistemaBiblioteca.controller;

import sistemaBiblioteca.model.Livro;
import sistemaBiblioteca.service.LivroService;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class LivroController {

    private final LivroService service = new LivroService();

    public void menuLivros(Scanner sc) {
        int opcao;

        do {
            System.out.println("\n=== MENU LIVROS ===");
            System.out.println("1 - Cadastrar");
            System.out.println("2 - Listar");
            System.out.println("3 - Editar");
            System.out.println("4 - Deletar");
            System.out.println("0 - Voltar");
            System.out.print("Opção: ");

            opcao = lerInt(sc);
            sc.nextLine();

            switch (opcao) {
                case 1 -> cadastrar(sc);
                case 2 -> listar();
                case 3 -> editar(sc);
                case 4 -> deletar(sc);
                case 0 -> {}
                default -> System.out.println("Opção inválida.");
            }

        } while (opcao != 0);
    }

    // ============================================
    // CADASTRAR
    // ============================================
    private void cadastrar(Scanner sc) {
        Livro livro = new Livro();

        System.out.print("Título: ");
        livro.setTitulo(sc.nextLine());

        System.out.print("Autor: ");
        livro.setAutor(sc.nextLine());

        System.out.print("Categoria: ");
        livro.setCategoria(sc.nextLine());

        int total;
        do {
            System.out.print("Exemplares totais: ");
            total = lerInt(sc);

            if (total <= 0) {
                System.out.println("Valor inválido.");
            }
        } while (total <= 0);

        livro.setExemplaresTotais(total);
        livro.setExemplaresDisponiveis(total);
        livro.setTotalEmprestimos(0);
        livro.setAtivo(true);

        boolean sucesso = service.cadastrarLivro(livro);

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

        lista.forEach(System.out::println);
    }

    // ============================================
    // EDITAR
    // ============================================
    private void editar(Scanner sc) {

        System.out.print("Informe o ID do livro a editar: ");
        int id = lerInt(sc);
        sc.nextLine();

        Optional<Livro> optLivro = service.buscarPorId(id);

        if (optLivro.isEmpty()) {
            System.out.println("Livro não encontrado!");
            return;
        }

        Livro livro = optLivro.get();

        System.out.println("Editando livro: " + livro.getTitulo());

        System.out.print("Novo título (" + livro.getTitulo() + "): ");
        String titulo = sc.nextLine();
        if (!titulo.isBlank())
            livro.setTitulo(titulo);

        System.out.print("Novo autor (" + livro.getAutor() + "): ");
        String autor = sc.nextLine();
        if (!autor.isBlank())
            livro.setAutor(autor);

        System.out.print("Nova categoria (" + livro.getCategoria() + "): ");
        String categoria = sc.nextLine();
        if (!categoria.isBlank())
            livro.setCategoria(categoria);

        System.out.print("Exemplares totais (" + livro.getExemplaresTotais() + "): ");
        String totalStr = sc.nextLine();

        if (!totalStr.isBlank()) {
            try {
                int novosTotais = Integer.parseInt(totalStr);

                if (novosTotais <= 0) {
                    System.out.println("Quantidade inválida.");
                    return;
                }

                if (livro.getExemplaresDisponiveis() > novosTotais) {
                    livro.setExemplaresDisponiveis(novosTotais);
                }

                livro.setExemplaresTotais(novosTotais);

            } catch (NumberFormatException e) {
                System.out.println("Valor inválido.");
                return;
            }
        }

        boolean atualizado = service.atualizarLivro(livro);

        if (atualizado)
            System.out.println("Livro atualizado com sucesso!");
        else
            System.out.println("Erro ao atualizar livro.");
    }

    // ============================================
    // DELETAR
    // ============================================
    private void deletar(Scanner sc) {

        System.out.print("Informe o ID do livro a deletar: ");
        int id = lerInt(sc);
        sc.nextLine();

        Optional<Livro> optLivro = service.buscarPorId(id);

        if (optLivro.isEmpty()) {
            System.out.println("Livro não encontrado!");
            return;
        }

        boolean removido = service.deletarLivro(id);

        if (removido)
            System.out.println("Livro deletado com sucesso!");
        else
            System.out.println("Erro ao deletar livro.");
    }

    // ============================================
    // VALIDACAO DE INTEIROS
    // ============================================
    private int lerInt(Scanner sc) {
        while (!sc.hasNextInt()) {
            System.out.println("Opção inválida");
            sc.next();
        }
        return sc.nextInt();
    }
}
