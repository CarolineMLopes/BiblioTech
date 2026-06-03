import com.biblioteca.dao.BibliotecarioDAO;
import com.biblioteca.model.Bibliotecario;

/** Teste descartavel da autenticacao. */
public class TesteLogin {
    public static void main(String[] args) {
        BibliotecarioDAO dao = new BibliotecarioDAO();

        Bibliotecario ok = dao.autenticar("admin", "admin123");
        System.out.println("admin/admin123  -> " + (ok != null ? "OK: " + ok.getNome() : "FALHOU"));

        Bibliotecario errado = dao.autenticar("admin", "senhaerrada");
        System.out.println("admin/senhaerrada -> " + (errado != null ? "OK (PROBLEMA!)" : "rejeitado (correto)"));

        System.out.println("Hash de admin123 = " + BibliotecarioDAO.gerarHash("admin123"));
    }
}
