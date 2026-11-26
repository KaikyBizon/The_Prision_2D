
import com.almasb.fxgl.dsl.FXGL;

import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;

public class GerenciadorHUD {

    private final SistemaTasks sistemaTasks;
    private final Inventario inventario;

    private Text painelTarefas;
    private Text painelHorario;

    private Rectangle fundoPainelTarefas;
    private Rectangle fundoPainelHorario;

    public GerenciadorHUD(
            SistemaTasks sistemaTasks,
            Inventario inventario) {

        this.sistemaTasks = sistemaTasks;
        this.inventario = inventario;
    }

    public void criarPainelTarefas() {

        fundoPainelTarefas = new Rectangle(350, 250);
        fundoPainelTarefas.setFill(Color.rgb(15, 22, 32, 0.90));
        fundoPainelTarefas.setStroke(Color.rgb(100, 120, 145, 0.8));
        fundoPainelTarefas.setStrokeWidth(1.5);

        painelTarefas = new Text();

        painelTarefas.setX(45);
        painelTarefas.setY(85);
        painelTarefas.setFill(Color.WHITE);

        painelTarefas.setStyle(
            "-fx-font-size: 12px; " +
            "-fx-font-family: 'Consolas';"
        );

        FXGL.addUINode(fundoPainelTarefas, 25, 45);
        FXGL.addUINode(painelTarefas);

        atualizarPainelTarefas();
    }

    public void atualizarPainelTarefas() {

        String texto = "=== MISSÕES ===\n\n";

        for (Task tarefa : sistemaTasks.getTarefas()) {

            texto += tarefa.getTitulo();
            texto += " - " + tarefa.getEstado();

            if (tarefa.getTempoNecessario() > 0) {

                texto += String.format(
                    " (%.1f/%.0f min)",
                    tarefa.getTempoAcumulado(),
                    tarefa.getTempoNecessario()
                );
            }

            texto += "\n\n";
        }

        texto += "FRAGMENTOS: "
                + inventario.quantidadeItens()
                + "/3";

        painelTarefas.setText(texto);
    }

    public void criarPainelHorario() {

        fundoPainelHorario = new Rectangle(170, 65);

        fundoPainelHorario.setFill(
            Color.rgb(15, 22, 32, 0.90)
        );

        fundoPainelHorario.setStroke(
            Color.rgb(100, 120, 145, 0.8)
        );

        fundoPainelHorario.setStrokeWidth(1.5);

        painelHorario = new Text("HORÁRIO: 07:00");

        painelHorario.setFill(Color.rgb(255, 220, 90));

        painelHorario.setStyle(
            "-fx-font-size: 18px; " +
            "-fx-font-weight: bold; " +
            "-fx-font-family: 'Consolas';"
        );

        FXGL.addUINode(fundoPainelHorario, 975, 25);
        FXGL.addUINode(painelHorario, 985, 65);
    }

    public void atualizarHorario(String horario) {

        painelHorario.setText("HORÁRIO: " + horario);
    }
}