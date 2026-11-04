
package environment;

import com.almasb.fxgl.dsl.FXGL;
import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import java.util.ArrayList;
import java.util.List;

public class MapaPrisao {

    public static final double LARGURA = 1600;
    public static final double ALTURA = 1200;

    private final Group mapa = new Group();

    private final List<Rectangle> paredes = new ArrayList<>();

    public List<Rectangle> getParedes() {
        return paredes;
    }

    public void criar() {

        criarPiso(0, 0, LARGURA, ALTURA,
                Color.rgb(174, 174, 160));

        // SETOR SUPERIOR
        criarSalaComPorta(30, 30, 520, 480,"ALOJAMENTO", Color.rgb(210, 185, 145),80);

        criarSala(590, 30, 280, 220, "ENFERMARIA",
                Color.rgb(185, 205, 210));

        criarSala(900, 30, 280, 220, "GUARDAS",
                Color.rgb(180, 190, 205));

        criarSala(1210, 30, 350, 220, "SEGURANÇA",
                Color.rgb(180, 190, 205));

        // CORREDOR NORTE
        criarCorredor(590, 270, 970, 90, "CORREDOR NORTE",
                Color.rgb(210, 205, 190));

        // SETOR CENTRAL
        criarSalaComPorta(590, 380, 300, 220, "ACADEMIA",
                Color.rgb(190, 205, 175), 0);

        criarSala(920, 380, 640, 220, "PÁTIO",
                Color.rgb(145, 185, 125));

        // CORREDOR PRINCIPAL
        criarCorredor(30, 630, 1530, 100,
                "CORREDOR PRINCIPAL",
                Color.rgb(210, 205, 190));

        // SETOR INFERIOR
        criarSala(30, 760, 380, 240, "REFEITÓRIO",
                Color.rgb(225, 195, 135));

        criarSala(30, 1030, 380, 140, "COZINHA",
                Color.rgb(215, 190, 150));

        criarSala(440, 760, 340, 240, "OFICINA",
                Color.rgb(205, 160, 125));

        criarSala(810, 760, 300, 240, "LAVANDERIA",
                Color.rgb(175, 195, 205));

        criarSala(1140, 760, 420, 240, "DEPÓSITO",
                Color.rgb(185, 180, 165));

        criarSala(1140, 1030, 420, 140, "PORTARIA",
                Color.rgb(175, 190, 205));

        // CORREDORES DE LIGAÇÃO
        criarSala(290, 470, 90, 160, "",
                Color.rgb(210, 205, 190));

        criarSala(720, 600, 90, 130, "",
                Color.rgb(210, 205, 190));

        criarSala(1060, 600, 90, 130, "",
                Color.rgb(210, 205, 190));

        // CELAS
        criarCelas();

        // PAREDES EXTERNAS
        criarParede(0, 0, 1600, 25);
        criarParede(0, 0, 25, 1200);
        criarParede(1575, 0, 25, 1200);
        criarParede(0, 1175, 1600, 25);

        FXGL.entityBuilder()
        .at(0, 0)
        .view(mapa)
        .buildAndAttach();
    }

    private void criarSala(
            double x, double y,
            double largura, double altura,
            String nome, Color cor
    ) {
        criarPiso(x, y, largura, altura, cor);

        Rectangle contorno = new Rectangle(
                x, y, largura, altura
        );

        contorno.setFill(Color.TRANSPARENT);
        contorno.setStroke(Color.rgb(65, 65, 65));
        contorno.setStrokeWidth(5);

        mapa.getChildren().add(contorno);

        // Registra o contorno como obstáculo
        paredes.add(new Rectangle(
                x, y, largura, 5
        ));

        paredes.add(new Rectangle(
                x, y + altura - 5, largura, 5
        ));

        paredes.add(new Rectangle(
                x, y, 5, altura
        ));

        paredes.add(new Rectangle(
                x + largura - 5, y, 5, altura
        ));

        if (!nome.isEmpty()) {
            Text texto = new Text(x + 12, y + 28, nome);
            texto.setFill(Color.rgb(55, 55, 55));
            texto.setStyle(
                    "-fx-font-size: 18px; -fx-font-weight: bold;"
            );

            mapa.getChildren().add(texto);
        }
    }

    private void criarPiso(
            double x, double y,
            double largura, double altura,
            Color cor
    ) {
        Rectangle piso = new Rectangle(
                x, y, largura, altura
        );

        piso.setFill(cor);
        mapa.getChildren().add(piso);
    }

    private void criarParede(
            double x, double y,
            double largura, double altura
    ) {
        Rectangle parede = new Rectangle(
                x, y, largura, altura
        );

        parede.setFill(Color.rgb(75, 78, 82));

        mapa.getChildren().add(parede);

        // Registra a parede para as colisões
        paredes.add(parede);
    }

    private void criarCelas() {

        for (int i = 0; i < 8; i++) {

            int coluna = i % 4;
            int linha = i / 4;

            double x = 50 + coluna * 125;
            double y = 65 + linha * 210;

            criarSala(
                    x, y, 115, 180,
                    "CELA " + (i + 1),
                    Color.rgb(220, 195, 155)
            );
        }
    }

    private void criarSalaComPorta(double x, double y, double largura, double altura, String nome, Color cor, double larguraPorta) {
        // Piso da sala
        criarPiso(x, y, largura, altura, cor);

        // Contorno visual
        Rectangle contorno = new Rectangle(
                x, y, largura, altura
        );

        contorno.setFill(Color.TRANSPARENT);
        contorno.setStroke(Color.rgb(65, 65, 65));
        contorno.setStrokeWidth(5);

        mapa.getChildren().add(contorno);

        // Parede superior
        double portaInicio = x + (largura - larguraPorta) / 2;

        criarParede(
                x, y + altura - 5,
                portaInicio - x, 5
        );

        criarParede(
                portaInicio + larguraPorta,
                y + altura - 5,
                largura - (portaInicio - x) - larguraPorta,
                5
        );

        // Parede inferior
        criarParede(
                x, y + altura - 5,
                largura, 5
        );

        // Parede esquerda
        criarParede(x, y, 5, altura);

        // Parede direita
        criarParede(
                x + largura - 5, y,
                5, altura
        );

        // Nome da sala
        if (!nome.isEmpty()) {
            Text texto = new Text(
                    x + 12, y + 28, nome
            );

            texto.setFill(Color.rgb(55, 55, 55));
            texto.setStyle(
                    "-fx-font-size: 18px; -fx-font-weight: bold;"
            );

            mapa.getChildren().add(texto);
        }
    }

    private void criarCorredor(
        double x, double y,
        double largura, double altura,
        String nome, Color cor
    ) {
        criarPiso(x, y, largura, altura, cor);

        // Não cria paredes laterais:
        // o corredor permanece aberto nas extremidades.

        if (!nome.isEmpty()) {
            Text texto = new Text(x + 12, y + 28, nome);
            texto.setFill(Color.rgb(55, 55, 55));
            texto.setStyle(
                    "-fx-font-size: 18px; -fx-font-weight: bold;"
            );
            mapa.getChildren().add(texto);
        }
    }
}
