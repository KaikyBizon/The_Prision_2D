
public class Task {

    public enum Categoria {
        PRINCIPAL,
        OPCIONAL
    }

    public enum Estado {
        BLOQUEADA,
        DISPONIVEL,
        EM_ANDAMENTO,
        CONCLUIDA
    }

    private final String id;
    private final String titulo;
    private final String descricao;
    private final Categoria categoria;

    private Estado estado;

    public Task(
            String id,
            String titulo,
            String descricao,
            Categoria categoria
    ) {
        this.id = id;
        this.titulo = titulo;
        this.descricao = descricao;
        this.categoria = categoria;

        this.estado = Estado.BLOQUEADA;
    }

    public void desbloquear() {
        if (estado == Estado.BLOQUEADA) {
            estado = Estado.DISPONIVEL;
        }
    }

    public void iniciar() {
        if (estado == Estado.DISPONIVEL) {
            estado = Estado.EM_ANDAMENTO;
        }
    }

    public void concluir() {
        if (estado == Estado.EM_ANDAMENTO) {
            estado = Estado.CONCLUIDA;
        }
    }

    public String getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public Estado getEstado() {
        return estado;
    }
}