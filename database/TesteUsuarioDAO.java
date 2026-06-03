import com.biblioteca.dao.UsuarioDAO;
import com.biblioteca.model.Usuario;
import java.time.LocalDate;
import java.util.List;

/** Teste descartavel do UsuarioDAO contra o banco real. */
public class TesteUsuarioDAO {
    public static void main(String[] args) {
        UsuarioDAO dao = new UsuarioDAO();

        // 1. Inserir
        Usuario u = new Usuario();
        u.setNome("Caroline Teste");
        u.setEmail("caroline.teste." + System.currentTimeMillis() + "@email.com");
        u.setTelefone("11999990000");
        u.setEndereco("Rua das Flores, 100");
        u.setTipoUsuario("ESTUDANTE");
        u.setDataCadastro(LocalDate.now());
        int id = dao.inserir(u);
        System.out.println("1) Inserido com id = " + id);

        // 2. Buscar por id
        Usuario achado = dao.buscarPorId(id);
        System.out.println("2) buscarPorId -> " + achado.getNome() + " | " + achado.getTipoUsuario());

        // 3. Atualizar
        achado.setNome("Caroline Atualizada");
        achado.setTipoUsuario("PROFESSOR");
        boolean ok = dao.atualizar(achado);
        System.out.println("3) atualizar -> " + ok);

        // 4. Buscar por nome (parcial)
        List<Usuario> lista = dao.buscarPorNome("Caroline");
        System.out.println("4) buscarPorNome('Caroline') -> " + lista.size() + " encontrado(s)");

        // 5. Listar todos
        System.out.println("5) listarTodos -> " + dao.listarTodos().size() + " usuario(s) no banco");
    }
}
