
import java.util.ArrayList;
import java.util.List;

public class SistemaTasks {

    private final List<Task> tarefas = new ArrayList<>();

    public SistemaTasks() {
        cadastrarTarefas();
    }

    private void cadastrarTarefas() {

        // MISSÕES PRINCIPAIS

        tarefas.add(new Task(
                "conhecer_oficina",
                "Conhecer a oficina",
                "Explore a oficina da prisão.",
                Task.Categoria.PRINCIPAL
        ));

        tarefas.add(new Task(
                "investigar_prisao",
                "Investigar a prisão",
                "Explore os ambientes e descubra informações importantes.",
                Task.Categoria.PRINCIPAL
        ));

        tarefas.add(new Task(
                "preparar_fuga",
                "Preparar a fuga",
                "Complete os requisitos necessários para avançar.",
                Task.Categoria.PRINCIPAL
        ));

        tarefas.add(new Task(
                "escapar",
                "Escapar da prisão",
                "Alcance a saída e conclua sua fuga.",
                Task.Categoria.PRINCIPAL
        ));

        // MISSÕES OPCIONAIS

        tarefas.add(new Task(
                "visitar_refeitorio",
                "Visitar o refeitório",
                "Explore o refeitório da prisão.",
                Task.Categoria.OPCIONAL
        ));

        tarefas.add(new Task(
                "visitar_academia",
                "Visitar a academia",
                "Conheça a academia e suas instalações.",
                Task.Categoria.OPCIONAL
        ));

        tarefas.add(new Task(
                "visitar_enfermaria",
                "Visitar a enfermaria",
                "Explore a enfermaria da prisão.",
                Task.Categoria.OPCIONAL
        ));

        // Primeira missão disponível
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

    public void iniciarTarefa(String id) {

        Task tarefa = buscarTarefa(id);

        if (tarefa != null) {
            tarefa.iniciar();
        }
    }

    public void concluirTarefa(String id) {

        Task tarefa = buscarTarefa(id);

        if (tarefa != null) {

            tarefa.concluir();

            // Progressão das missões principais
            if (id.equals("conhecer_oficina")) {
                desbloquearTarefa("investigar_prisao");
            }

            if (id.equals("investigar_prisao")) {
                desbloquearTarefa("preparar_fuga");
            }

            if (id.equals("preparar_fuga")) {
                desbloquearTarefa("escapar");
            }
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
}