import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LivroDAO {

    public void inserir(Livro livro) throws SQLException {
        String sql = "INSERT INTO livros (titulo, autor, ano_publicacao) VALUES (?, ?, ?)";
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, livro.getTitulo());
            ps.setString(2, livro.getAutor());
            ps.setInt(3, livro.getAnoPublicacao());
            ps.executeUpdate();
        }
    }

    public List<Livro> listar() throws SQLException {
        return consultar("SELECT * FROM livros ORDER BY titulo", null);
    }

    public List<Livro> buscarPorTitulo(String termo) throws SQLException {
        return consultar("SELECT * FROM livros WHERE titulo LIKE ? ORDER BY titulo",
                         "%" + termo + "%");
    }

    public boolean atualizar(Livro livro) throws SQLException {
        String sql = "UPDATE livros SET titulo = ?, autor = ?, ano_publicacao = ? WHERE id = ?";
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, livro.getTitulo());
            ps.setString(2, livro.getAutor());
            ps.setInt(3, livro.getAnoPublicacao());
            ps.setInt(4, livro.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean remover(int id) throws SQLException {
        String sql = "DELETE FROM livros WHERE id = ?";
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // Só empresta se o livro estiver disponível
    public boolean emprestar(int id, String nomeLeitor) throws SQLException {
        String sql = "UPDATE livros SET disponivel = FALSE, emprestado_para = ? "
                   + "WHERE id = ? AND disponivel = TRUE";
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nomeLeitor);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    // Só devolve se o livro estiver emprestado
    public boolean devolver(int id) throws SQLException {
        String sql = "UPDATE livros SET disponivel = TRUE, emprestado_para = NULL "
                   + "WHERE id = ? AND disponivel = FALSE";
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // ---------- auxiliares ----------
    private List<Livro> consultar(String sql, String parametro) throws SQLException {
        List<Livro> livros = new ArrayList<>();
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (parametro != null) ps.setString(1, parametro);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) livros.add(mapear(rs));
            }
        }
        return livros;
    }

    private Livro mapear(ResultSet rs) throws SQLException {
        Livro l = new Livro();
        l.setId(rs.getInt("id"));
        l.setTitulo(rs.getString("titulo"));
        l.setAutor(rs.getString("autor"));
        l.setAnoPublicacao(rs.getInt("ano_publicacao"));
        l.setDisponivel(rs.getBoolean("disponivel"));
        l.setEmprestadoPara(rs.getString("emprestado_para"));
        return l;
    }
}