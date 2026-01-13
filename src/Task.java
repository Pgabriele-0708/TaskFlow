public class Task {

    enum Prioridade {
        BAIXA, MEDIA, ALTA
    }

    String titulo;
    String descricao;
    boolean concluida;
    Prioridade prioridade;

    Task(String titulo, String descricao, Prioridade prioridade) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.concluida = false;
        this.prioridade = (prioridade == null) ? Prioridade.MEDIA : prioridade;
    }

    @Override
    public String toString() {
        String status = concluida ? "[OK] " : "[PENDENTE] ";
        String pr = switch (prioridade) {
            case BAIXA -> "↓";
            case MEDIA -> "→";
            case ALTA -> "↑";
        };
        return status + pr + " " + titulo;
    }
}
