
import java.util.ArrayList;
import java.util.List;

public class SistemaTasks {

    private final List<Task> tarefas = new ArrayList<>();

    public SistemaTasks() {
        cadastrarTarefas();
    }

    private void cadastrarTarefas() {

        tarefas.add(new Task(
                "conhecer_oficina",
                "Uma oportunidade",
                "Investigue a oficina.",
                Task.Categoria.PRINCIPAL,
                "oficina",
                10
        ));

        tarefas.add(new Task(
                "investigar_seguranca",
                "Investigar segurança",
                "Investigue esse ambiente.",
                Task.Categoria.PRINCIPAL,
                "seguranca",
                5
        ));

        tarefas.add(new Task(
                "investigar_deposito",
                "Investigar depósito",
                "Procure informações nesse ambiente.",
                Task.Categoria.PRINCIPAL,
                "deposito",
                5
        ));

        tarefas.add(new Task(
                "investigar_administracao",
                "Investigar administração",
                "Procure informações nesse ambiente.",
                Task.Categoria.PRINCIPAL,
                "administracao",
                5
        ));

        tarefas.add(new Task(
                "preparar_fuga",
                "Preparação",
                "Reúna os fragmentos e conclua a atividade.",
                Task.Categoria.PRINCIPAL,
                "oficina",
                20
        ));

        tarefas.add(new Task(
                "escapar",
                "O momento decisivo",
                "Chegue ao objetivo final.",
                Task.Categoria.PRINCIPAL,
                "portaria",
                0
        ));

        buscarTarefa("conhecer_oficina").desbloquear();
    }

    public Task buscarTarefa(String id) {

        for (Task tarefa : tarefas) {

            if (tarefa.getId().equals(id)) {
                return tarefa;
            }
        }

        return null;
    }

    public Task getProximaTarefa() {

        for (Task tarefa : tarefas) {

            if (tarefa.getEstado() == Task.Estado.DISPONIVEL ||
                tarefa.getEstado() == Task.Estado.EM_ANDAMENTO) {

                return tarefa;
            }
        }

        return null;
    }

    public void iniciarTarefa(String id) {

        Task tarefa = buscarTarefa(id);

        if (tarefa != null) {
            tarefa.iniciar();
        }
    }

    public void pausarTarefa(String id) {

        Task tarefa = buscarTarefa(id);

        if (tarefa != null) {
            tarefa.pausar();
        }
    }

    public void atualizarProgresso(String id, double minutos) {

        Task tarefa = buscarTarefa(id);

        if (tarefa == null) {
            return;
        }

        tarefa.adicionarTempo(minutos);

        if (tarefa.getEstado() == Task.Estado.CONCLUIDA) {
            desbloquearProxima(id);
        }
    }

    public void concluirTarefa(String id) {

        Task tarefa = buscarTarefa(id);

        if (tarefa != null) {

            tarefa.concluir();

            if (tarefa.getEstado() == Task.Estado.CONCLUIDA) {
                desbloquearProxima(id);
            }
        }
    }

    private void desbloquearProxima(String id) {

        if (id.equals("conhecer_oficina")) {
            desbloquearTarefa("investigar_seguranca");
        }

        if (id.equals("investigar_seguranca")) {
            desbloquearTarefa("investigar_deposito");
        }

        if (id.equals("investigar_deposito")) {
            desbloquearTarefa("investigar_administracao");
        }

        if (id.equals("investigar_administracao")) {
            desbloquearTarefa("preparar_fuga");
        }

        if (id.equals("preparar_fuga")) {
            desbloquearTarefa("escapar");
        }
    }

    public void desbloquearTarefa(String id) {

        Task tarefa = buscarTarefa(id);

        if (tarefa != null) {
            tarefa.desbloquear();
        }
    }

    public List<Task> getTarefas() {
        return tarefas;
    }

    public void reiniciar() {

        for (Task tarefa : tarefas) {
            tarefa.reiniciar();
        }

        buscarTarefa("conhecer_oficina").desbloquear();
    }
}