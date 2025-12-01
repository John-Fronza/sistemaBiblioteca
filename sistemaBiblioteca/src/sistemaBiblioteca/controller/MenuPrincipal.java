package sistemaBiblioteca.controller;

import java.util.Scanner;

public class MenuPrincipal {

    private final UsuarioController usuarioController = new UsuarioController();
    private final LivroController livroController = new LivroController();
    private final EmprestimoController emprestimoController = new EmprestimoController();

    public void exibirMenu() {
        Scanner sc = new Scanner(System.in);
        int opcao;

        do {
            System.out.println("\n=== MENU PRINCIPAL ===");
            System.out.println("1 - Usuários");
            System.out.println("2 - Livros");
            System.out.println("3 - Empréstimos");
            System.out.println("0 - Sair");
            System.out.println("Opção:");

            opcao = lerInt(sc);
            sc.nextLine();

            switch (opcao) {
                case 1 -> usuarioController.menuUsuarios(sc);
                case 2 -> livroController.menuLivros(sc);
                case 3 -> emprestimoController.menuEmprestimos(sc);
                case 0 -> System.out.println("Encerrando...");
                default -> System.out.println("Opção inválida");
            }

        } while (opcao != 0);
    }

    private int lerInt(Scanner sc) {
        while (!sc.hasNextInt()) {
            System.out.println("Opção inválida");
            sc.next();
        }
        return sc.nextInt();
    }
}
