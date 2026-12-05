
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
        System.out.println("\n                      BIBLIOTECA");
        System.out.println("         Projeto Integrador I-B - ADS / PUC Goiás\n");
    }

    private static void mostrarMenu(Connection conexao, Console console) throws SQLException {
        while (true) {
            System.out.println("\n=== Biblioteca ===");
            System.out.println("1 - Cadastrar livro");
            System.out.println("2 - Listar livros");
            System.out.println("3 - Atualizar título");
            System.out.println("4 - Excluir livro");
            System.out.println("5 - Registrar empréstimo");
            System.out.println("6 - Listar empréstimos");
            System.out.println("7 - Registrar devolução");
            System.out.println("8 - Cadastrar leitor");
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
                case "5" ->
                    registrarEmprestimo(conexao, console);
                case "6" ->
                    listarEmprestimos(conexao);
                case "7" ->
                    registrarDevolucao(conexao, console);
                case "8" ->
                    cadastrarLeitor(conexao, console);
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

    private static void registrarEmprestimo(Connection conexao, Console console)
            throws SQLException {
        listarLivros(conexao);
        int livroId = lerId(console);
        if (livroId == 0) {
            return;
        }

        String tituloLivro;
        String sqlLivro = """
            SELECT l.titulo,
                   EXISTS (SELECT 1 FROM emprestimos e
                           WHERE e.livro_id = l.id AND e.data_devolucao IS NULL) AS emprestado
            FROM livros l
            WHERE l.id = ?
            """;
        try (var consulta = conexao.prepareStatement(sqlLivro)) {
            consulta.setInt(1, livroId);
            try (var livro = consulta.executeQuery()) {
                if (!livro.next()) {
                    System.out.println("Livro não encontrado.");
                    return;
                }
                tituloLivro = livro.getString("titulo");
                if (livro.getBoolean("emprestado")) {
                    System.out.printf("O livro \"%s\" já está emprestado.%n", tituloLivro);
                    return;
                }
            }
        }

        System.out.println("\nLeitores cadastrados");
        String sqlLeitores = "SELECT id, nome, email FROM usuarios ORDER BY id ASC";
        try (var consulta = conexao.prepareStatement(sqlLeitores); var leitores = consulta.executeQuery()) {
            boolean encontrouLeitor = false;
            System.out.println("ID | Nome | E-mail");
            while (leitores.next()) {
                encontrouLeitor = true;
                System.out.printf("%d | %s | %s%n", leitores.getInt("id"),
                        leitores.getString("nome"), leitores.getString("email"));
            }
            if (!encontrouLeitor) {
                System.out.println("Nenhum leitor cadastrado. Cadastre um leitor pela opção 8.");
                return;
            }
        }

        String entrada = console.readLine("ID do leitor: ");
        if (entrada == null) {
            return;
        }

        int leitorId;
        try {
            leitorId = Integer.parseInt(entrada.trim());
        } catch (NumberFormatException erro) {
            System.out.println("Digite o número exibido ao lado do nome do leitor.");
            return;
        }

        if (leitorId <= 0) {
            System.out.println("Informe um ID de leitor positivo.");
            return;
        }

        String nomeLeitor;
        String emailLeitor;
        try (var consulta = conexao.prepareStatement("SELECT nome, email FROM usuarios WHERE id = ?")) {
            consulta.setInt(1, leitorId);
            try (var leitor = consulta.executeQuery()) {
                if (!leitor.next()) {
                    System.out.println("Leitor não encontrado.");
                    return;
                }
                nomeLeitor = leitor.getString("nome");
                emailLeitor = leitor.getString("email");
            }
        }

        System.out.println("\n=== Confirmar empréstimo ===");
        System.out.printf("Livro: %s - %s%n", formatarCodigo(livroId), tituloLivro);
        System.out.printf("Leitor: %d - %s%n", leitorId, nomeLeitor);
        System.out.printf("E-mail: %s%n", emailLeitor);
        String resposta = console.readLine("Confirmar empréstimo? [s/N]: ");
        if (resposta == null || !resposta.trim().equalsIgnoreCase("s")) {
            System.out.println("Empréstimo cancelado.");
            return;
        }

        String sqlEmprestimo = """
            INSERT INTO emprestimos (livro_id, usuario_id, data_emprestimo)
            SELECT l.id, u.id, CURRENT_DATE
            FROM livros l
            CROSS JOIN usuarios u
            WHERE l.id = ? AND u.id = ?
              AND NOT EXISTS (
                  SELECT 1
                  FROM emprestimos e
                  WHERE e.livro_id = l.id AND e.data_devolucao IS NULL
              )
            """;

        conexao.setAutoCommit(false);
        try {
            // Bloqueia o livro até terminar o registro para evitar empréstimos simultâneos.
            try (var consulta = conexao.prepareStatement("SELECT id FROM livros WHERE id = ? FOR UPDATE")) {
                consulta.setInt(1, livroId);
                try (var livro = consulta.executeQuery()) {
                    if (!livro.next()) {
                        conexao.rollback();
                        System.out.println("Livro não encontrado.");
                        return;
                    }
                }
            }

            int linhas;
            try (var comando = conexao.prepareStatement(sqlEmprestimo)) {
                comando.setInt(1, livroId);
                comando.setInt(2, leitorId);
                linhas = comando.executeUpdate();
            }

            conexao.commit();
            if (linhas == 1) {
                System.out.printf("O livro \"%s\" (%s) foi emprestado para %s.%n",
                        tituloLivro, formatarCodigo(livroId), nomeLeitor);
            } else {
                System.out.println("O leitor não existe ou o livro já está emprestado.");
            }
        } catch (SQLException erro) {
            conexao.rollback();
            System.out.println("Erro ao registrar empréstimo: " + erro.getMessage());
        } finally {
            conexao.setAutoCommit(true);
        }
    }

    private static void listarEmprestimos(Connection conexao) throws SQLException {
        String sql = """
            SELECT e.id, l.titulo, u.nome AS leitor,
                   e.data_emprestimo, e.data_devolucao
            FROM emprestimos e
            JOIN livros l ON l.id = e.livro_id
            JOIN usuarios u ON u.id = e.usuario_id
            ORDER BY e.id
            """;

        try (var consulta = conexao.prepareStatement(sql); var emprestimos = consulta.executeQuery()) {
            System.out.println("\nID | Livro | Leitor | Empréstimo | Devolução");
            while (emprestimos.next()) {
                var devolucao = emprestimos.getDate("data_devolucao");
                System.out.printf("%d | %s | %s | %s | %s%n",
                        emprestimos.getInt("id"),
                        emprestimos.getString("titulo"),
                        emprestimos.getString("leitor"),
                        emprestimos.getDate("data_emprestimo"),
                        devolucao == null ? "Em aberto" : devolucao.toString());
            }
        }
    }

    private static void registrarDevolucao(Connection conexao, Console console)
            throws SQLException {
        listarEmprestimos(conexao);

        String entrada = console.readLine("ID do empréstimo a devolver: ");
        if (entrada == null) {
            return;
        }

        int id;
        try {
            id = Integer.parseInt(entrada.trim());
        } catch (NumberFormatException erro) {
            System.out.println("Digite o número da primeira coluna.");
            return;
        }

        if (id <= 0) {
            System.out.println("Informe um ID positivo.");
            return;
        }

        String sql = """
            UPDATE emprestimos
            SET data_devolucao = CURRENT_DATE
            WHERE id = ? AND data_devolucao IS NULL
            """;

        try (var comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, id);
            if (comando.executeUpdate() == 1) {
                System.out.println("Devolução registrada.");
            } else {
                System.out.println("Empréstimo inexistente ou já devolvido.");
            }
        }
    }

    private static void cadastrarLeitor(Connection conexao, Console console)
            throws SQLException {
        String nome = console.readLine("Nome do leitor: ");
        if (nome == null) {
            return;
        }

        nome = nome.trim();
        if (nome.isBlank() || nome.length() > 150) {
            System.out.println("Informe um nome de 1 a 150 caracteres.");
            return;
        }

        String email = console.readLine("E-mail do leitor: ");
        if (email == null) {
            return;
        }

        email = email.trim();
        if (email.length() > 254 || !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            System.out.println("Informe um e-mail no formato nome@dominio.com.");
            return;
        }

        String sql = "INSERT INTO usuarios (nome, email) VALUES (?, ?)";
        try (var comando = conexao.prepareStatement(sql)) {
            comando.setString(1, nome);
            comando.setString(2, email);
            comando.executeUpdate();
            System.out.println("Leitor cadastrado.");
        } catch (SQLException erro) {
            if (erro.getErrorCode() == 1062) {
                System.out.println("Já existe um leitor com esse e-mail.");
                return;
            }
            throw erro;
        }
    }
}
