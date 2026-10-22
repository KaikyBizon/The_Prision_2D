
import java.util.ArrayList;
import java.util.List;

import com.almasb.fxgl.app.GameApplication;
import com.almasb.fxgl.app.GameSettings;
import com.almasb.fxgl.dsl.FXGL;

import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;

public class Main extends GameApplication {

    private Jogador jogador;
    private final List<Rectangle> paredes = new ArrayList<>();

    private static final double TAMANHO_JOGADOR = 30;
    private static final double VELOCIDADE = 10;

    @Override
    protected void initSettings(GameSettings settings) {
        settings.setWidth(800);
        settings.setHeight(600);
        settings.setTitle("Prison Break 2D");
    }

    @Override
    protected void initGame() {
        FXGL.getGameScene().setBackgroundColor(Color.BEIGE);

        criarMapa();
        criarJogador();

        Text titulo = new Text(
                30, 25, "PRISON BREAK 2D | BLOCO A"
        );
        titulo.setFill(Color.BLACK);
        titulo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        FXGL.getGameScene().addUINode(titulo);
    }

    private void criarMapa() {
        // Paredes externas
        criarParede(20, 40, 760, 20);
        criarParede(20, 40, 20, 520);
        criarParede(760, 40, 20, 520);
        criarParede(20, 540, 760, 20);

        // Divisão entre celas e corredor central
        criarParede(220, 60, 15, 210);
        criarParede(220, 310, 15, 220);

        // Paredes horizontais das celas
        criarParede(40, 160, 180, 12);
        criarParede(40, 270, 180, 12);
        criarParede(40, 380, 180, 12);

        // Pequenas divisões internas das celas
        criarParede(125, 60, 12, 100);
        criarParede(125, 172, 12, 98);
        criarParede(125, 282, 12, 98);
        criarParede(125, 392, 12, 138);

        // Separação entre corredor e pátio
        criarParede(430, 60, 15, 160);
        criarParede(430, 270, 15, 260);

        // Obstáculos do pátio
        criarParede(500, 150, 100, 15);
        criarParede(650, 300, 80, 15);
        criarParede(500, 420, 15, 70);

        // Saída visual no topo do pátio
        Rectangle porta = new Rectangle(
                480, 40, 80, 20
        );
        porta.setFill(Color.DARKGREEN);
        FXGL.getGameScene().addUINode(porta);

        Text textoPorta = new Text(487, 35, "SAÍDA");
        textoPorta.setFill(Color.DARKGREEN);
        FXGL.getGameScene().addUINode(textoPorta);
    }

    private void criarParede(
            double x, double y, double largura, double altura
    ) {
        Rectangle parede = new Rectangle(
                x, y, largura, altura
        );

        parede.setFill(Color.DIMGRAY);
        paredes.add(parede);
        FXGL.getGameScene().addUINode(parede);
    }

    private void criarJogador() {
        jogador = new Jogador(270, 300);

        FXGL.getGameScene().addUINode(jogador.getVisual());
    }

    @Override
    protected void initInput() {
        FXGL.onKey(KeyCode.W, () -> mover(0, -VELOCIDADE));
        FXGL.onKey(KeyCode.S, () -> mover(0, VELOCIDADE));
        FXGL.onKey(KeyCode.A, () -> mover(-VELOCIDADE, 0));
        FXGL.onKey(KeyCode.D, () -> mover(VELOCIDADE, 0));

        FXGL.onKey(KeyCode.UP, () -> mover(0, -VELOCIDADE));
        FXGL.onKey(KeyCode.DOWN, () -> mover(0, VELOCIDADE));
        FXGL.onKey(KeyCode.LEFT, () -> mover(-VELOCIDADE, 0));
        FXGL.onKey(KeyCode.RIGHT, () -> mover(VELOCIDADE, 0));
    }

    private void mover(double dx, double dy) {
        // Guarda a posição anterior
        double xAnterior = jogador.getX();
        double yAnterior = jogador.getY();

        // Tenta movimentar o jogador
        jogador.mover(dx / VELOCIDADE, dy / VELOCIDADE);

        // Verifica se houve colisão
        if (colideComParede()) {
            jogador.setX(xAnterior);
            jogador.setY(yAnterior);
        }
    }

    private boolean colideComParede() {
        for (Rectangle parede : paredes) {
            if (jogador.getVisual()
                    .getBoundsInParent()
                    .intersects(parede.getBoundsInParent())) {
                return true;
            }
        }

        return false;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
