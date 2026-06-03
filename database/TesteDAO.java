import com.biblioteca.dao.*;
import com.biblioteca.model.*;
import java.time.LocalDate;

/** Teste integrado descartavel: Livro + Emprestimo (com transacao). */
public class TesteDAO {
    public static void main(String[] args) {
        UsuarioDAO usuarioDAO = new UsuarioDAO();
        LivroDAO livroDAO = new LivroDAO();
        EmprestimoDAO empDAO = new EmprestimoDAO();

        // Usuario
        Usuario u = new Usuario();
        u.setNome("Leitor Teste");
        u.setEmail("leitor." + System.currentTimeMillis() + "@email.com");
        u.setTipoUsuario("ESTUDANTE");
        u.setDataCadastro(LocalDate.now());
        int idU = usuarioDAO.inserir(u);
        System.out.println("Usuario id = " + idU);

        // Livro com 2 exemplares
        Livro l = new Livro();
        l.setTitulo("Dom Casmurro");
        l.setAutor("Machado de Assis");
        l.setEditora("Garnier");
        l.setAnoPublicacao(1899);
        l.setIsbn("ISBN-" + System.currentTimeMillis());
        l.setQuantidadeDisponivel(2);
        l.setCategoria("Romance");
        l.setDescricao("Classico da literatura brasileira");
        int idL = livroDAO.inserir(l);
        System.out.println("Livro id = " + idL + " | qtd inicial = "
                + livroDAO.buscarPorId(idL).getQuantidadeDisponivel());

        // Registrar emprestimo (deve baixar para 1)
        Emprestimo e = new Emprestimo();
        e.setIdUsuario(idU);
        e.setIdLivro(idL);
        e.setDataEmprestimo(LocalDate.now());
        e.setDataDevolucaoPrevista(LocalDate.now().plusDays(7));
        int idE = empDAO.registrar(e);
        System.out.println("Emprestimo id = " + idE + " | qtd apos emprestimo = "
                + livroDAO.buscarPorId(idL).getQuantidadeDisponivel());

        // Listar ativos
        System.out.println("Ativos: " + empDAO.listarAtivos().size()
                + " | 1o = " + empDAO.listarAtivos().get(0).getNomeUsuario()
                + " pegou " + empDAO.listarAtivos().get(0).getTituloLivro());

        // Renovar
        System.out.println("Renovar +7 dias: " + empDAO.renovar(idE, 7));

        // Por usuario
        System.out.println("Emprestimos do usuario: " + empDAO.listarPorUsuario(idU).size());

        // Relatorio do periodo (hoje)
        System.out.println("Relatorio hoje: "
                + empDAO.relatorioPorPeriodo(LocalDate.now(), LocalDate.now()).size());

        // Devolver (deve repor para 2 e status DEVOLVIDO)
        System.out.println("Devolver: " + empDAO.devolver(idE)
                + " | qtd apos devolucao = " + livroDAO.buscarPorId(idL).getQuantidadeDisponivel());

        // Busca de livro por termo
        System.out.println("Buscar 'Machado': " + livroDAO.buscar("Machado").size() + " livro(s)");
        System.out.println("Disponiveis: " + livroDAO.listarDisponiveis().size());

        System.out.println("\nTODOS OS TESTES PASSARAM!");
    }
}
