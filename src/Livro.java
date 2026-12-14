public class Livro {
    private int id;
    private String titulo;
    private String autor;
    private int anoPublicacao;
    private boolean disponivel;
    private String emprestadoPara;

    public Livro() {}

    public Livro(String titulo, String autor, int anoPublicacao) {
        this.titulo = titulo;
        this.autor = autor;
        this.anoPublicacao = anoPublicacao;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }
    public int getAnoPublicacao() { return anoPublicacao; }
    public void setAnoPublicacao(int ano) { this.anoPublicacao = ano; }
    public boolean isDisponivel() { return disponivel; }
    public void setDisponivel(boolean disponivel) { this.disponivel = disponivel; }
    public String getEmprestadoPara() { return emprestadoPara; }
    public void setEmprestadoPara(String nome) { this.emprestadoPara = nome; }

    @Override
    public String toString() {
        String status = disponivel ? "Disponível" : "Emprestado para " + emprestadoPara;
        return String.format("[%d] %s - %s (%d) | %s", id, titulo, autor, anoPublicacao, status);
    }
}