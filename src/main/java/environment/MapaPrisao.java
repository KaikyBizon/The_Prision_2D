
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

        criarAlojamento();

        criarSalaComPorta(590, 30, 280, 220, "ENFERMARIA", Color.rgb(185, 205, 210),80);

        criarSalaComPorta(900, 30, 280, 220, "GUARDAS", Color.rgb(180, 190, 205), 80);

        criarSalaComPorta(1210, 30, 350, 220, "SEGURANÇA", Color.rgb(180, 190, 205), 80);

        // CORREDOR NORTE
        criarCorredor(590, 270, 970, 90, "CORREDOR NORTE", Color.rgb(210, 205, 190));

        criarLigacaoCorredores();

        // SETOR CENTRAL
        criarSalaComPortaSuperior(
        590, 380, 300, 220,
        "ACADEMIA",
        Color.rgb(190, 205, 175),
        80
);

        criarSalaComPortaSuperior(
        920, 380, 640, 220,
        "PÁTIO",
        Color.rgb(145, 185, 125),
        100
);

        // CORREDOR PRINCIPAL
        criarCorredorPrincipal(
        30, 630, 1530, 100,
        "CORREDOR PRINCIPAL",
        Color.rgb(210, 205, 190)
);

        // SETOR INFERIOR
        criarSalaComDuasPortas(30, 760, 380, 240, "REFEITÓRIO", Color.rgb(225, 195, 135), 80, 80
);

        criarSalaComPortaSuperior(30, 1030, 380, 140, "COZINHA",
                Color.rgb(215, 190, 150), 80);

        criarSalaComPortaSuperior(440, 760, 340, 240, "OFICINA",
                Color.rgb(205, 160, 125), 80);

        criarSalaComPortaSuperior(810, 760, 300, 240, "LAVANDERIA",
                Color.rgb(175, 195, 205), 80);

        criarSalaComDuasPortas(
        1140, 760, 420, 240,
        "DEPÓSITO",
        Color.rgb(185, 180, 165),
        80, 80
);


       criarSalaComPortaSuperior(
        1140, 1030, 420, 140,
        "PORTARIA",
        Color.rgb(175, 190, 205),
        80
);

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

private void criarAlojamento() {

    // Piso do alojamento
    criarPiso(30, 30, 520, 480,
            Color.rgb(210, 185, 145));

    // Piso do corredor central entre as celas
    criarPiso(35, 200, 510, 140,
            Color.rgb(190, 185, 170));

    // Paredes externas do alojamento
    criarParede(30, 30, 520, 5);
    criarParede(30, 30, 5, 480);

    // Parede direita com abertura para a passagem lateral
    criarParede(545, 30, 5, 240);
    criarParede(545, 330, 5, 180);

    // Parede inferior, sem saída
    criarParede(30, 505, 520, 5);

    // Identificação
    Text texto = new Text(42, 48, "ALOJAMENTO");
    texto.setFill(Color.rgb(55, 55, 55));
    texto.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
    mapa.getChildren().add(texto);

    criarCelas();
}

private void criarCelas() {

    for (int i = 0; i < 8; i++) {

        int coluna = i % 4;
        int linha = i / 4;

        double x = 50 + coluna * 125;
        double y = linha == 0 ? 50 : 345;

        // Celas superiores: porta inferior
        // Celas inferiores: porta superior
        criarCela(x, y, 115, 145,
                "CELA " + (i + 1),
                linha == 0);
    }
}

        private void criarCela(
                double x, double y,
                double largura, double altura,
                String nome,
                boolean portaInferior
        ) {

        criarPiso(x, y, largura, altura,
                Color.rgb(220, 195, 155));

        double larguraPorta = 50;
        double inicioPorta = x + (largura - larguraPorta) / 2;
        double fimPorta = inicioPorta + larguraPorta;

        // Paredes laterais
        criarParede(x, y, 5, altura);
        criarParede(x + largura - 5, y, 5, altura);

        if (portaInferior) {

                // Parede superior fechada
                criarParede(x, y, largura, 5);

                // Parede inferior com porta
                criarParede(x, y + altura - 5,
                        inicioPorta - x, 5);

                criarParede(fimPorta, y + altura - 5,
                        x + largura - fimPorta, 5);

        } else {

                // Parede superior com porta
                criarParede(x, y,
                        inicioPorta - x, 5);

                criarParede(fimPorta, y,
                        x + largura - fimPorta, 5);

                // Parede inferior fechada
                criarParede(x, y + altura - 5, largura, 5);
        }

        // Nome da cela
        Text texto = new Text(x + 12, y + 25, nome);
        texto.setFill(Color.rgb(55, 55, 55));
        texto.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        mapa.getChildren().add(texto);
        }

    private void criarSalaComPorta(
        double x, double y,
        double largura, double altura,
        String nome, Color cor,
        double larguraPorta
        ) {
        // Cria o piso
        criarPiso(x, y, largura, altura, cor);

        // Calcula a posição da porta, centralizada
        double portaInicio = x + (largura - larguraPorta) / 2;

        double portaFim = portaInicio + larguraPorta;

        // Parede superior
        criarParede(x, y, largura, 5);

        // Parede esquerda
        criarParede(x, y, 5, altura);

        // Parede direita
        criarParede(x + largura - 5, y, 5, altura);

        // Parede inferior - lado esquerdo da porta
        criarParede(
                x,
                y + altura - 5,
                portaInicio - x,
                5
        );

        // Parede inferior - lado direito da porta
        criarParede(
                portaFim,
                y + altura - 5,
                x + largura - portaFim,
                5
        );

        // Nome da sala
        if (!nome.isEmpty()) {

                Text texto = new Text(
                        x + 12,
                        y + 28,
                        nome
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

        // Parede superior: portas da enfermaria, guardas e segurança
        criarParede(590, 270, 100, 5);
        criarParede(770, 270, 230, 5);
        criarParede(1080, 270, 265, 5);
        criarParede(1425, 270, 135, 5);

        // Parede inferior: portas da academia e do pátio
        criarParede(590, 355, 110, 5);
        criarParede(780, 355, 410, 5);
        criarParede(1290, 355, 270, 5);

        if (!nome.isEmpty()) {
                Text texto = new Text(x + 12, y + 28, nome);

                texto.setFill(Color.rgb(55, 55, 55));
                texto.setStyle(
                        "-fx-font-size: 18px; -fx-font-weight: bold;"
                );

                mapa.getChildren().add(texto);
        }
        }

        private void criarCorredorPrincipal(
        double x, double y,
        double largura, double altura,
        String nome, Color cor
        ) {
        criarPiso(x, y, largura, altura, cor);

        // Parede inferior com aberturas alinhadas às quatro salas

        // Parede inferior com somente quatro portas

        // Antes do refeitório
        criarParede(30, 725, 150, 5);

        // Entre refeitório e oficina
        criarParede(260, 725, 310, 5);

        // Entre oficina e lavanderia
        criarParede(650, 725, 270, 5);

        // Entre lavanderia e depósito
        criarParede(1000, 725, 310, 5);

        // Depois do depósito
        criarParede(1390, 725, 170, 5);

        if (!nome.isEmpty()) {
                Text texto = new Text(x + 12, y + 28, nome);
                texto.setFill(Color.rgb(55, 55, 55));
                texto.setStyle(
                        "-fx-font-size: 18px; -fx-font-weight: bold;"
                );
                mapa.getChildren().add(texto);
        }
        }

        private void criarLigacaoCorredores() {

                // Piso da passagem vertical
                criarPiso(550, 270, 40, 360,
                        Color.rgb(210, 205, 190));

                // Parede esquerda da passagem
                criarParede(550, 330, 5, 300);

                // Parede direita da passagem
                criarParede(585, 360, 5, 270);
                }

        private void criarSalaComPortaSuperior(
        double x, double y,
        double largura, double altura,
        String nome, Color cor,
        double larguraPorta
        ) {
        // Piso
        criarPiso(x, y, largura, altura, cor);

        // Posição central da porta
        double portaInicio = x + (largura - larguraPorta) / 2;
        double portaFim = portaInicio + larguraPorta;

        // Parede inferior
        criarParede(x, y + altura - 5, largura, 5);

        // Parede esquerda
        criarParede(x, y, 5, altura);

        // Parede direita
        criarParede(x + largura - 5, y, 5, altura);

        // Parede superior - lado esquerdo da porta
        criarParede(x, y, portaInicio - x, 5);

        // Parede superior - lado direito da porta
        criarParede(portaFim, y, x + largura - portaFim, 5);

        // Nome
        if (!nome.isEmpty()) {
                Text texto = new Text(x + 12, y + 28, nome);

                texto.setFill(Color.rgb(55, 55, 55));
                texto.setStyle(
                        "-fx-font-size: 18px; -fx-font-weight: bold;"
                );

                mapa.getChildren().add(texto);
        }
        }

        private void criarSalaComDuasPortas(
        double x, double y,
        double largura, double altura,
        String nome, Color cor,
        double larguraPortaSuperior,
        double larguraPortaInferior
        ) {
        criarPiso(x, y, largura, altura, cor);

        double inicioSuperior =
                x + (largura - larguraPortaSuperior) / 2;

        double fimSuperior =
                inicioSuperior + larguraPortaSuperior;

        double inicioInferior =
                x + (largura - larguraPortaInferior) / 2;

        double fimInferior =
                inicioInferior + larguraPortaInferior;

        // Parede superior com abertura
        criarParede(x, y, inicioSuperior - x, 5);
        criarParede(fimSuperior, y,
                x + largura - fimSuperior, 5);

        // Paredes laterais
        criarParede(x, y, 5, altura);
        criarParede(x + largura - 5, y, 5, altura);

        // Parede inferior com abertura
        criarParede(x, y + altura - 5,
                inicioInferior - x, 5);

        criarParede(fimInferior, y + altura - 5,
                x + largura - fimInferior, 5);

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