package sistemaBiblioteca.service;

import sistemaBiblioteca.dao.EmprestimoDAO;
import sistemaBiblioteca.dao.LivroDAO;
import sistemaBiblioteca.dao.UsuarioDAO;
import sistemaBiblioteca.model.Emprestimo;
import sistemaBiblioteca.model.Livro;
import sistemaBiblioteca.model.Usuario;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class EmprestimoService {

    private final EmprestimoDAO emprestimoDAO;
    private final UsuarioDAO usuarioDAO;
    private final LivroDAO livroDAO;

    private static final int PRAZO_DIAS = 14;
    private static final int MAX_EMPRESTIMOS_POR_USUARIO = 3;

    public EmprestimoService() {
        this.emprestimoDAO = new EmprestimoDAO();
        this.usuarioDAO = new UsuarioDAO();
        this.livroDAO = new LivroDAO();
    }


    public int registrarEmprestimo(int usuarioId, int livroId) {
        Optional<Usuario> optUser = usuarioDAO.buscarPorId(usuarioId);
        if (optUser.isEmpty()) {
            System.out.println("Usuário não encontrado.");
            return -1;
        }
        Usuario usuario = optUser.get();

        if (!usuario.isAtivo()) {
            System.out.println("Usuário não está ativo.");
            return -1;
        }

        Optional<Livro> optLivro = livroDAO.buscarPorId(livroId);
        if (optLivro.isEmpty()) {
            System.out.println("Livro não encontrado.");
            return -1;
        }
        Livro livro = optLivro.get();

        if (!livro.disponivelParaEmprestimo()) {
            System.out.println("Livro não disponível para empréstimo.");
            return -1;
        }

        if (emprestimoDAO.usuarioTemAtraso(usuarioId)) {
            System.out.println("Usuário possui empréstimo atrasado e não pode realizar novos empréstimos.");
            return -1;
        }

        int ativos = emprestimoDAO.contarEmprestimosAtivos(usuarioId);
        if (ativos >= MAX_EMPRESTIMOS_POR_USUARIO) {
            System.out.println("Usuário já possui " + ativos + " empréstimos ativos (limite = " + MAX_EMPRESTIMOS_POR_USUARIO + ").");
            return -1;
        }

        Emprestimo emp = new Emprestimo();
        emp.setUsuarioId(usuarioId);
        emp.setLivroId(livroId);
        LocalDate hoje = LocalDate.now();
        emp.setDataEmprestimo(hoje);
        emp.setDataDevolucaoPrevista(hoje.plusDays(PRAZO_DIAS));
        emp.setDataDevolucaoReal(null);
        emp.setDevolvido(false);
        emp.setRenovado(false);

        int emprestimoId = emprestimoDAO.inserir(emp);
        if (emprestimoId <= 0) {
            System.out.println("Falha ao registrar empréstimo no banco.");
            return -1;
        }

        boolean livroAtualizado;
        if (livro.registrarEmprestimo()) {
            livroAtualizado = livroDAO.atualizar(livro);
        } else {
            emprestimoDAO.deletar(emprestimoId);
            System.out.println("Erro ao registrar empréstimo: livro não pôde ser atualizado.");
            return -1;
        }

        if (!livroAtualizado) {
            emprestimoDAO.deletar(emprestimoId);
            System.out.println("Erro ao atualizar dados do livro; operação revertida.");
            return -1;
        }

        return emprestimoId;
    }

    public boolean registrarDevolucao(int emprestimoId) {
        Optional<Emprestimo> opt = emprestimoDAO.buscarPorId(emprestimoId);
        if (opt.isEmpty()) {
            System.out.println("Empréstimo não encontrado.");
            return false;
        }

        Emprestimo emp = opt.get();
        if (emp.isDevolvido()) {
            System.out.println("Empréstimo já foi devolvido.");
            return false;
        }

        Optional<Livro> optLivro = livroDAO.buscarPorId(emp.getLivroId());
        if (optLivro.isEmpty()) {
            System.out.println("Livro do empréstimo não encontrado.");
            return false;
        }

        Livro livro = optLivro.get();

        emp.setDevolvido(true);
        emp.setDataDevolucaoReal(LocalDate.now());

        boolean atualizadoEmp = emprestimoDAO.atualizar(emp);
        if (!atualizadoEmp) {
            System.out.println("Erro ao atualizar empréstimo no banco.");
            return false;
        }

        livro.registrarDevolucao();
        boolean atualizadoLivro = livroDAO.atualizar(livro);
        if (!atualizadoLivro) {
            System.out.println("Devolução registrada, mas falha ao atualizar livro (considere verificar manualmente).");
            return false;
        }

        return true;
    }

    public boolean renovarEmprestimo(int emprestimoId) {
        Optional<Emprestimo> opt = emprestimoDAO.buscarPorId(emprestimoId);
        if (opt.isEmpty()) {
            System.out.println("Empréstimo não encontrado.");
            return false;
        }

        Emprestimo emp = opt.get();
        if (emp.isDevolvido()) {
            System.out.println("Empréstimo já foi devolvido; não é possível renovar.");
            return false;
        }

        if (emp.isRenovado()) {
            System.out.println("Empréstimo já foi renovado uma vez; não é possível renovar novamente.");
            return false;
        }

        int usuarioId = emp.getUsuarioId();
        if (emprestimoDAO.usuarioTemAtraso(usuarioId)) {
            System.out.println("Usuário possui empréstimo atrasado; renovação não permitida.");
            return false;
        }

        emp.setRenovado(true);
        emp.setDataDevolucaoPrevista(emp.getDataDevolucaoPrevista().plusDays(PRAZO_DIAS));

        boolean ok = emprestimoDAO.atualizar(emp);
        if (!ok) {
            System.out.println("Erro ao gravar renovação no banco.");
        }
        return ok;
    }

    // ============================
    // Métodos de listagem / utilitários
    // ============================

    public List<Emprestimo> listarEmprestimosAtivos() {
        List<Emprestimo> todos = emprestimoDAO.listarTodos();
        return todos.stream().filter(e -> !e.isDevolvido()).toList();
    }

    public List<Emprestimo> listarEmprestimosAtrasados() {
        List<Emprestimo> todos = emprestimoDAO.listarTodos();
        LocalDate hoje = LocalDate.now();
        return todos.stream()
                .filter(e -> !e.isDevolvido() && e.getDataDevolucaoPrevista().isBefore(hoje))
                .toList();
    }

    public int contarEmprestimosTotais() {
        List<Emprestimo> todos = emprestimoDAO.listarTodos();
        return todos.size();
    }
}
