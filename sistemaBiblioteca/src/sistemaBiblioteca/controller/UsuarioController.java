package sistemaBiblioteca.controller;

import sistemaBiblioteca.model.Usuario;
import sistemaBiblioteca.service.UsuarioService;

import java.util.List;
import java.util.Scanner;

public class UsuarioController {

    private final UsuarioService service = new UsuarioService();

    public void menuUsuarios(Scanner sc) {
        int opcao;

        do {
            System.out.println("\n=== MENU USUÁRIOS ===");
            System.out.println("1 - Cadastrar");
            System.out.println("2 - Listar");
            System.out.println("3 - Editar");
            System.out.println("4 - Deletar");
            System.out.println("0 - Voltar");
            System.out.println("Opção:");

            opcao = lerInt(sc);
            sc.nextLine();

            switch (opcao) {
                case 1 -> cadastrar(sc);
                case 2 -> listar();
                case 3 -> editar(sc);
                case 4 -> deletar(sc);
                case 0 -> {}
                default -> System.out.println("Opção inválida");
            }

        } while (opcao != 0);
    }

    private void cadastrar(Scanner sc) {
        System.out.println("Nome: ");
        String nome = sc.nextLine();

        System.out.println("Email: ");
        String email = sc.nextLine();

        System.out.println("Telefone: ");
        String telefone = sc.nextLine();

        Usuario u = new Usuario();
        u.setNome(nome);
        u.setEmail(email);
        u.setTelefone(telefone);
        u.setAtivo(true);

        service.cadastrarUsuario(u);

        System.out.println("Usuário cadastrado!");
    }

    private void listar() {
        List<Usuario> lista = service.listarUsuarios();

        if (lista.isEmpty()) {
            System.out.println("Nenhum usuário cadastrado.");
            return;
        }

        lista.forEach(System.out::println);
    }

    private void editar(Scanner sc) {
        System.out.println("ID do usuário a editar:");
        int id = lerInt(sc);
        sc.nextLine();

        Usuario usuario = service.buscarUsuarioPorId(id);

        if (usuario == null) {
            System.out.println("Usuário não encontrado!");
            return;
        }

        System.out.println("Novo nome (" + usuario.getNome() + "):");
        String nome = sc.nextLine();
        if (!nome.isBlank()) usuario.setNome(nome);

        System.out.println("Novo email (" + usuario.getEmail() + "):");
        String email = sc.nextLine();
        if (!email.isBlank()) usuario.setEmail(email);

        System.out.println("Novo telefone (" + usuario.getTelefone() + "):");
        String telefone = sc.nextLine();
        if (!telefone.isBlank()) usuario.setTelefone(telefone);

        int ativo;
        do {
            System.out.println("Ativo (1 = sim, 0 = não) [" + usuario.isAtivo() + "]:");
            ativo = lerInt(sc);
            if (ativo != 0 && ativo != 1) {
                System.out.println("Opção inválida");
            }
        } while (ativo != 0 && ativo != 1);

        usuario.setAtivo(ativo == 1);
        sc.nextLine();

        service.atualizarUsuario(usuario);

        System.out.println("Usuário atualizado com sucesso!");
    }

    private void deletar(Scanner sc) {
        System.out.println("ID do usuário a deletar:");
        int id = lerInt(sc);
        sc.nextLine();

        Usuario usuario = service.buscarUsuarioPorId(id);

        if (usuario == null) {
            System.out.println("Usuário não encontrado!");
            return;
        }

        service.deletarUsuario(id);

        System.out.println("Usuário deletado com sucesso!");
    }

    private int lerInt(Scanner sc) {
        while (!sc.hasNextInt()) {
            System.out.println("Opção inválida");
            sc.next();
        }
        return sc.nextInt();
    }
}
