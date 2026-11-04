
import com.almasb.fxgl.app.GameApplication;
import com.almasb.fxgl.app.GameSettings;
import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.entity.Entity;

import environment.MapaPrisao;

import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;

import java.util.List;
import javafx.scene.shape.Rectangle;

public class Main extends GameApplication {

    private MapaPrisao mapa;
    private Jogador jogador;
    private Entity jogadorEntidade;

    private static final double VELOCIDADE = 5;
    private static final double TAMANHO_JOGADOR = 30;

    @Override
    protected void initSettings(GameSettings settings) {
        settings.setWidth(1200);
        settings.setHeight(800);
        settings.setTitle("Prison Break 2D");
    }

    @Override
    protected void initGame() {

        FXGL.getGameScene().setBackgroundColor(Color.BLACK);

        // Cria o mapa
        mapa = new MapaPrisao();
        mapa.criar();

        // Cria o personagem
        criarJogador();

        // Configura a câmera
        FXGL.getGameScene().getViewport()
        .bindToEntity(jogadorEntidade, 600, 400);

        FXGL.getGameScene()
                .getViewport()
                .setBounds(0, 0, 1600, 1200);

        // Título fixo na tela
        Text titulo = new Text(
                30, 25, "PRISON BREAK 2D | BLOCO A"
        );

        titulo.setFill(Color.BLACK);
        titulo.setStyle(
                "-fx-font-size: 16px; -fx-font-weight: bold;"
        );

        FXGL.getGameScene().addUINode(titulo);
    }

    private void criarJogador() {

        jogador = new Jogador(600, 400, 30);

        jogadorEntidade = FXGL.entityBuilder()
                .at(600, 400)
                .view(jogador.getVisual())
                .buildAndAttach();

        System.out.println("Jogador criado: "
                + jogadorEntidade.getPosition());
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

        double novoX = jogadorEntidade.getX() + dx;
        double novoY = jogadorEntidade.getY() + dy;

        if (!colideComParede(novoX, novoY)) {
            jogadorEntidade.setPosition(novoX, novoY);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }

    private boolean colideComParede(double x, double y) {

        List<Rectangle> paredes = mapa.getParedes();

        for (Rectangle parede : paredes) {

            boolean colisao =
                    x < parede.getX() + parede.getWidth() &&
                    x + TAMANHO_JOGADOR > parede.getX() &&
                    y < parede.getY() + parede.getHeight() &&
                    y + TAMANHO_JOGADOR > parede.getY();

            if (colisao) {
                return true;
            }
        }

        return false;
    }
}
