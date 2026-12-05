
import java.io.Console;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Arrays;

public class Main {

    public static void main(String[] args) {
        mostrarAbertura();
        Console console = System.console();
        if (console == null) {
            System.err.println("Execute o programa pelo terminal integrado do VS Code.");
            return;
        }

        char[] senha = console.readPassword("Senha do MySQL: ");
        if (senha == null) {
            return;
        }

        String url = "jdbc:mysql://127.0.0.1:3306/biblioteca";

        try (var conexao = DriverManager.getConnection(url, "root", new String(senha))) {
            mostrarMenu(conexao, console);
        } catch (SQLException erro) {
            System.err.println("Erro no MySQL: " + erro.getMessage());
        } finally {
            Arrays.fill(senha, '\0');
        }
    }

    private static void mostrarAbertura() {
        System.out.println("             .-~~~~~~~~~-._       _.-~~~~~~~~~-.");
        System.out.println("           __.'             ~.   .~             `.__");
        System.out.println("         .'//                 \\./                 \\\\`.");
        System.out.println("       .'//                    |                    \\\\`.");
        System.out.println("     .'// .-~\"\"\"\"\"\"\"~~~~-._    |    _,-~~~~\"\"\"\"\"\"\"~-. \\\\`.");
        System.out.println("   .'//.-\"                `-.  |  .-'                \"-.\\\\`.");
        System.out.println(" .'//______.============-..   \\ | /   ..-============.______\\\\`.");
        System.out.println(".'____________________________\\|/____________________________`.");
        System.out.println("\n                      BIBLIOTECA\n");
    }

    private static void mostrarMenu(Connection conexao, Console console) throws SQLException {
        while (true) {
            System.out.println("\n=== Biblioteca ===");
            System.out.println("1 - Cadastrar livro");
            System.out.println("2 - Listar livros");
            System.out.println("3 - Atualizar título");
            System.out.println("4 - Excluir livro");
            System.out.println("0 - Sair");

            String opcao = console.readLine("Escolha uma opção: ");
            if (opcao == null) {
                return;
            }

            switch (opcao.trim()) {
                case "1" ->
                    cadastrarLivro(conexao, console);
                case "2" ->
                    listarLivros(conexao);
                case "3" ->
                    atualizarLivro(conexao, console);
                case "4" ->
                    excluirLivro(conexao, console);
                case "0" -> {
                    return;
                }
                default ->
                    System.out.println("Opção inválida.");
            }
        }
    }

    private static void cadastrarLivro(Connection conexao, Console console) throws SQLException {
        String titulo = console.readLine("Título: ");
        if (titulo == null) {
            return;
        }

        titulo = titulo.trim();
        if (titulo.isBlank() || titulo.length() > 200) {
            System.out.println("Informe um título de 1 a 200 caracteres.");
            return;
        }

        String sql = "INSERT INTO livros (titulo) VALUES (?)";
        try (var comando = conexao.prepareStatement(sql)) {
            comando.setString(1, titulo);
            comando.executeUpdate();
            System.out.println("Livro cadastrado.");
        }
    }

    private static void listarLivros(Connection conexao) throws SQLException {
        String sql = "SELECT id, titulo FROM livros ORDER BY id";

        try (var consulta = conexao.prepareStatement(sql); var livros = consulta.executeQuery()) {
            System.out.println("\nLivros cadastrados");
            System.out.printf("%-12s %s%n", "Código", "Título");
            while (livros.next()) {
                System.out.printf("%-12s %s%n", formatarCodigo(livros.getInt("id")), livros.getString("titulo"));
            }
        }
    }

    private static void atualizarLivro(Connection conexao, Console console) throws SQLException {
        listarLivros(conexao);
        int id = lerId(console);
        if (id == 0) {
            return;
        }

        try (var consulta = conexao.prepareStatement("SELECT titulo FROM livros WHERE id = ?")) {
            consulta.setInt(1, id);
            try (var resultado = consulta.executeQuery()) {
                if (!resultado.next()) {
                    System.out.println("Nenhum livro encontrado com o código " + formatarCodigo(id) + ".");
                    return;
                }
                System.out.printf("Livro selecionado: %s - %s%n", formatarCodigo(id), resultado.getString("titulo"));
            }
        }

        String titulo = console.readLine("Novo título: ");
        if (titulo == null) {
            return;
        }

        titulo = titulo.trim();
        if (titulo.isBlank() || titulo.length() > 200) {
            System.out.println("Informe um título de 1 a 200 caracteres.");
            return;
        }

        String sql = "UPDATE livros SET titulo = ? WHERE id = ?";
        try (var comando = conexao.prepareStatement(sql)) {
            comando.setString(1, titulo);
            comando.setInt(2, id);
            int linhas = comando.executeUpdate();
            System.out.println(linhas > 0 ? "Livro atualizado." : "Livro não encontrado.");
        }
    }

    private static void excluirLivro(Connection conexao, Console console) throws SQLException {
        System.out.println("\n\u001B[33m=== Excluir livro ===\u001B[0m");
        listarLivros(conexao);

        int id = lerId(console);
        if (id == 0) {
            return;
        }

        String titulo;
        String buscarLivro = "SELECT titulo FROM livros WHERE id = ?";
        try (var consulta = conexao.prepareStatement(buscarLivro)) {
            consulta.setInt(1, id);
            try (var resultado = consulta.executeQuery()) {
                if (!resultado.next()) {
                    System.out.println("Nenhum livro encontrado com o código " + formatarCodigo(id) + ".");
                    return;
                }
                titulo = resultado.getString("titulo");
            }
        }

        String resposta = console.readLine("Excluir \"%s\" (%s)? [s/N]: ", titulo, formatarCodigo(id));
        if (resposta == null || !resposta.trim().equalsIgnoreCase("s")) {
            System.out.println("Exclusão cancelada.");
            return;
        }

        String sql = "DELETE FROM livros WHERE id = ?";
        try (var comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, id);
            int linhas = comando.executeUpdate();
            if (linhas == 0) {
                System.out.println("O livro já foi removido.");
                return;
            }

            System.out.println("Livro excluído.");
            listarLivros(conexao);
        } catch (SQLException erro) {
            if (erro.getErrorCode() == 1451) {
                System.out.printf("\"%s\" tem histórico de empréstimos e não pode ser excluído.%n", titulo);
                return;
            }
            throw erro;
        }
    }

    private static String formatarCodigo(int id) {
        return String.format(java.util.Locale.ROOT, "LIV-%03d", id);
    }

    private static int lerId(Console console) {
        String entrada = console.readLine("Código do livro (ex.: LIV-007 ou 7): ");
        if (entrada == null) {
            return 0;
        }

        entrada = entrada.trim();
        if (entrada.regionMatches(true, 0, "LIV-", 0, 4)) {
            entrada = entrada.substring(4);
        }

        try {
            int id = entrada.matches("[0-9]+") ? Integer.parseInt(entrada) : 0;
            if (id > 0) {
                return id;
            }
        } catch (NumberFormatException erro) {
            // A mensagem abaixo também cobre entradas que não são números.
        }

        System.out.println("Informe um código válido, como LIV-007 ou 7.");
        return 0;
    }
}
