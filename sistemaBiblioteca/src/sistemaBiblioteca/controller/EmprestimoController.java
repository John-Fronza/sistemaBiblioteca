package sistemaBiblioteca.controller;

import sistemaBiblioteca.model.Emprestimo;
import sistemaBiblioteca.service.EmprestimoService;

import java.util.List;
import java.util.Scanner;

public class EmprestimoController {

    private final EmprestimoService service = new EmprestimoService();

    public void menuEmprestimos(Scanner sc) {

        int opcao;

        do {
            System.out.println("\n===== MENU DE EMPRÉSTIMOS =====");
            System.out.println("1 - Registrar Empréstimo");
            System.out.println("2 - Registrar Devolução");
            System.out.println("3 - Renovar Empréstimo");
            System.out.println("4 - Listar Empréstimos Ativos");
            System.out.println("5 - Listar Empréstimos Atrasados");
            System.out.println("0 - Voltar");

            System.out.print("Escolha uma opção: ");
            opcao = lerInt(sc);
            sc.nextLine();

            switch (opcao) {
                case 1 -> registrarEmprestimo(sc);
                case 2 -> registrarDevolucao(sc);
                case 3 -> renovarEmprestimo(sc);
                case 4 -> listarAtivos();
                case 5 -> listarAtrasados();
                case 0 -> {}
                default -> System.out.println("Opção inválida!");
            }

        } while (opcao != 0);
    }

    // =====================================================================
    // 1 - Registrar Empréstimo
    // =====================================================================
    private void registrarEmprestimo(Scanner sc) {

        System.out.print("ID do usuário: ");
        int usuarioId = lerInt(sc);
        sc.nextLine();

        System.out.print("ID do livro: ");
        int livroId = lerInt(sc);
        sc.nextLine();

        int idGerado = service.registrarEmprestimo(usuarioId, livroId);

        if (idGerado > 0) {
            System.out.println("Empréstimo registrado com sucesso! ID: " + idGerado);
        } else {
            System.out.println("Falha ao registrar empréstimo.");
        }
    }

    // =====================================================================
    // 2 - Registrar Devolução
    // =====================================================================
    private void registrarDevolucao(Scanner sc) {

        System.out.print("ID do empréstimo: ");
        int id = lerInt(sc);
        sc.nextLine();

        if (service.registrarDevolucao(id)) {
            System.out.println("Devolução registrada com sucesso!");
        } else {
            System.out.println("Falha ao registrar devolução.");
        }
    }

    // =====================================================================
    // 3 - Renovar Empréstimo
    // =====================================================================
    private void renovarEmprestimo(Scanner sc) {

        System.out.print("ID do empréstimo: ");
        int id = lerInt(sc);
        sc.nextLine();

        if (service.renovarEmprestimo(id)) {
            System.out.println("Empréstimo renovado com sucesso!");
        } else {
            System.out.println("Falha ao renovar empréstimo.");
        }
    }

    // =====================================================================
    // 4 - Listar Empréstimos Ativos
    // =====================================================================
    private void listarAtivos() {

        List<Emprestimo> lista = service.listarEmprestimosAtivos();

        System.out.println("\n--- EMPRÉSTIMOS ATIVOS ---");

        if (lista.isEmpty()) {
            System.out.println("Nenhum empréstimo ativo.");
            return;
        }

        lista.forEach(this::exibirEmprestimo);
    }

    // =====================================================================
    // 5 - Listar Empréstimos Atrasados
    // =====================================================================
    private void listarAtrasados() {

        List<Emprestimo> lista = service.listarEmprestimosAtrasados();

        System.out.println("\n--- EMPRÉSTIMOS ATRASADOS ---");

        if (lista.isEmpty()) {
            System.out.println("Nenhum empréstimo atrasado.");
            return;
        }

        lista.forEach(this::exibirEmprestimo);
    }

    // =====================================================================
    // AUXILIARES - VALIDAÇÃO
    // =====================================================================
    private int lerInt(Scanner sc) {
        while (!sc.hasNextInt()) {
            System.out.println("Opção inválida");
            sc.next();
        }
        return sc.nextInt();
    }

    private void exibirEmprestimo(Emprestimo e) {
        System.out.println(
            "ID: " + e.getId() +
            " | Usuário: " + e.getUsuarioId() +
            " | Livro: " + e.getLivroId() +
            " | Empréstimo: " + e.getDataEmprestimo() +
            " | Prevista: " + e.getDataDevolucaoPrevista() +
            " | Devolvido: " + (e.isDevolvido() ? "Sim" : "Não") +
            " | Renovado: " + (e.isRenovado() ? "Sim" : "Não")
        );
    }
}
