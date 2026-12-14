import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final LivroDAO dao = new LivroDAO();

    public static void main(String[] args) {
        int opcao;
        do {
            exibirMenu();
            opcao = lerInt("Escolha uma opção: ");
            try {
                switch (opcao) {
                    case 1 -> cadastrar();
                    case 2 -> listar();
                    case 3 -> buscar();
                    case 4 -> atualizar();
                    case 5 -> remover();
                    case 6 -> emprestar();
                    case 7 -> devolver();
                    case 0 -> System.out.println("Encerrando... Até logo!");
                    default -> System.out.println("Opção inválida.");
                }
            } catch (SQLException e) {
                System.out.println("Erro de banco de dados: " + e.getMessage());
            }
        } while (opcao != 0);
    }

    private static void exibirMenu() {
        System.out.println("\n===== BIBLIOTECA =====");
        System.out.println("1 - Cadastrar livro");
        System.out.println("2 - Listar livros");
        System.out.println("3 - Buscar por título");
        System.out.println("4 - Atualizar livro");
        System.out.println("5 - Remover livro");
        System.out.println("6 - Emprestar livro");
        System.out.println("7 - Devolver livro");
        System.out.println("0 - Sair");
    }

    private static void cadastrar() throws SQLException {
        String titulo = lerTexto("Título: ");
        String autor = lerTexto("Autor: ");
        int ano = lerInt("Ano de publicação: ");
        dao.inserir(new Livro(titulo, autor, ano));
        System.out.println("Livro cadastrado com sucesso!");
    }

    private static void listar() throws SQLException {
        imprimir(dao.listar());
    }

    private static void buscar() throws SQLException {
        imprimir(dao.buscarPorTitulo(lerTexto("Termo de busca: ")));
    }

    private static void atualizar() throws SQLException {
        Livro l = new Livro();
        l.setId(lerInt("ID do livro: "));
        l.setTitulo(lerTexto("Novo título: "));
        l.setAutor(lerTexto("Novo autor: "));
        l.setAnoPublicacao(lerInt("Novo ano: "));
        System.out.println(dao.atualizar(l) ? "Livro atualizado!" : "Livro não encontrado.");
    }

    private static void remover() throws SQLException {
        int id = lerInt("ID do livro: ");
        System.out.println(dao.remover(id) ? "Livro removido!" : "Livro não encontrado.");
    }

    private static void emprestar() throws SQLException {
        int id = lerInt("ID do livro: ");
        String nome = lerTexto("Nome do leitor: ");
        System.out.println(dao.emprestar(id, nome)
            ? "Empréstimo registrado!"
            : "Não foi possível emprestar (livro inexistente ou já emprestado).");
    }

    private static void devolver() throws SQLException {
        int id = lerInt("ID do livro: ");
        System.out.println(dao.devolver(id)
            ? "Devolução registrada!"
            : "Não foi possível devolver (livro inexistente ou já disponível).");
    }

    // ---------- utilitários ----------
    private static void imprimir(List<Livro> livros) {
        if (livros.isEmpty()) {
            System.out.println("Nenhum livro encontrado.");
            return;
        }
        livros.forEach(System.out::println);
    }

    private static String lerTexto(String msg) {
        System.out.print(msg);
        return sc.nextLine().trim();
    }

    private static int lerInt(String msg) {
        while (true) {
            try {
                System.out.print(msg);
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Digite um número válido.");
            }
        }
    }
}