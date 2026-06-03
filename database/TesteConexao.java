import com.biblioteca.util.ConnectionFactory;
import java.sql.Connection;

/** Teste rapido e descartavel de conexao com o banco. */
public class TesteConexao {
    public static void main(String[] args) {
        try (Connection conn = ConnectionFactory.getConnection()) {
            if (conn != null && !conn.isClosed()) {
                System.out.println("SUCESSO: conectado ao banco 'biblioteca'!");
                System.out.println("Catalogo: " + conn.getCatalog());
            }
        } catch (Exception e) {
            System.out.println("FALHA na conexao:");
            e.printStackTrace();
        }
    }
}
