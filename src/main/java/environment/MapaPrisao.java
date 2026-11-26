
package environment;

import com.almasb.fxgl.dsl.FXGL;
import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import java.util.ArrayList;
import java.util.List;

public class MapaPrisao {

    public static final double LARGURA = 1925;
    public static final double ALTURA = 1200;

    private final Group mapa = new Group();

    private final List<Rectangle> paredes = new ArrayList<>();

    public boolean colideComParede(double x, double y, double tamanho) {

        for (Rectangle parede : paredes) {

                boolean colisao =
                        x < parede.getX() + parede.getWidth() &&
                        x + tamanho > parede.getX() &&
                        y < parede.getY() + parede.getHeight() &&
                        y + tamanho > parede.getY();

                if (colisao) {
                return true;
                }
        }

        return false;
     }

    public void criar() {

        criarPiso(0, 0, LARGURA, ALTURA,
                Color.rgb(174, 174, 160));

        criarAlojamento();
        criarCelas();
        criarDetalhesAlojamento();

        criarSalaComPorta(790, 30, 280, 220, "ENFERMARIA", Color.rgb(185, 205, 210), 80);
        criarMobiliaEnfermaria();

        criarSalaComPorta(1100, 30, 280, 220, "GUARDAS", Color.rgb(180, 190, 205), 80);
        criarMobiliaGuardas();

        criarSalaComPorta(1410, 30, 450, 220, "SEGURANÇA", Color.rgb(180, 190, 205), 80);
        criarMobiliaSeguranca();

        // CORREDOR NORTE
        criarCorredor(790, 270, 1110, 90, "CORREDOR NORTE", Color.rgb(210, 205, 190));

        criarLigacaoCorredores();

        // SETOR CENTRAL
        criarSalaComPortaSuperior(
                920, 380, 200, 220,
                "ACADEMIA",
                Color.rgb(190, 205, 175),
                80
        );

        criarSalaComPortaSuperior(
        1150, 380, 750, 220,
        "PÁTIO",
        Color.rgb(145, 185, 125),
        100
        );

        // CORREDOR PRINCIPAL
        criarCorredorPrincipal(
        30, 630, 1870, 100,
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
                1600, 760, 300, 240,
                "VISITAS",
                Color.rgb(205, 190, 175),
                80, 80
        );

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

        criarSalaComPortaSuperior(1600, 1030, 300, 140, "ADMINISTRAÇÃO",
                Color.rgb(185, 195, 205), 80);

        criarMobiliaAmbientes();

        // PAREDES EXTERNAS
        criarParede(0, 0, LARGURA, 25);
        criarParede(0, 0, 25, ALTURA);
        criarParede(LARGURA - 25, 0, 25, ALTURA);
        criarParede(0, ALTURA - 25, LARGURA, 25);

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

    double x = 30, y = 55, largura = 760, altura = 575;

    criarPiso(x, y, largura, altura,
            Color.rgb(210, 185, 145));

    // Parede superior
    criarParede(x, y, largura, 5);

    // Parede esquerda
    criarParede(x, y, 5, altura);

    // Parede inferior
    criarParede(x, y + altura - 5, largura, 5);

    // Parede direita com abertura para o corredor
    criarParede(x + largura - 5, y, 5, 220);
    criarParede(x + largura - 5, y + 300, 5, altura - 300);

    Text texto = new Text(x + 12, y + 25, "ALOJAMENTO");
    texto.setFill(Color.rgb(55, 55, 55));
    texto.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

    mapa.getChildren().add(texto);
}


private void criarCelas() {

    double larguraCela = 155;
    double alturaCela = 190;

    double espacamentoHorizontal = 20;

    for (int i = 0; i < 8; i++) {

        int coluna = i % 4;
        int linha = i / 4;

        double x = 50 + coluna * (larguraCela + espacamentoHorizontal);

        double y = linha == 0 ? 85 : 410;

        // Celas superiores: porta inferior
        // Celas inferiores: porta superior
        criarCela(
                x, y,
                larguraCela, alturaCela,
                "CELA " + (i + 1),
                linha == 0
        );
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

        // Adiciona os móveis da cela
        criarMobiliaCela(x, y);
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

        // Parede superior: aberturas alinhadas às portas das três salas
        criarParede(790, 270, 100, 5);
        criarParede(970, 270, 230, 5);
        criarParede(1280, 270, 315, 5);
        criarParede(1675, 270, 225, 5);

        // Parede inferior: acesso à ligação vertical e à academia
        criarParede(890, 355, 90, 5);
        criarParede(1060, 355, 415, 5);

        // Parede inferior: depois da porta do pátio
        criarParede(1575, 355, 325, 5);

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

        // Parede inferior com aberturas alinhadas às salas do setor inferior
        criarParede(30, 725, 150, 5);
        criarParede(260, 725, 310, 5);
        criarParede(650, 725, 270, 5);
        criarParede(1000, 725, 310, 5);
        criarParede(1390, 725, 320, 5);
        criarParede(1790, 725, 110, 5);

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

                criarPiso(790, 360, 100, 270,
                        Color.rgb(210, 205, 190));

                // Parede esquerda
                criarParede(790, 360, 5, 270);

                // Parede direita
                criarParede(885, 360, 5, 270);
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

        
        private void criarMobiliaCela(double x, double y) {

                // SOMBRA DA CAMA
                Rectangle sombraCama = new Rectangle(
                        x + 13, y + 53, 40, 75
                );
                sombraCama.setFill(Color.rgb(100, 85, 65, 0.25));

                // ESTRUTURA DA CAMA
                Rectangle cama = new Rectangle(
                        x + 9, y + 46, 40, 77
                );
                cama.setFill(Color.rgb(105, 72, 50));
                cama.setStroke(Color.rgb(65, 45, 35));
                cama.setStrokeWidth(2);

                // COLCHÃO
                Rectangle colchao = new Rectangle(
                        x + 13, y + 50, 32, 69
                );
                colchao.setFill(Color.rgb(185, 185, 172));
                colchao.setStroke(Color.rgb(125, 125, 115));
                colchao.setStrokeWidth(1);

                // COBERTOR
                Rectangle cobertor = new Rectangle(
                        x + 14, y + 82, 30, 35
                );
                cobertor.setFill(Color.rgb(125, 145, 150));
                cobertor.setStroke(Color.rgb(90, 110, 115));
                cobertor.setStrokeWidth(1);

                // DETALHE DO COBERTOR
                Rectangle dobra = new Rectangle(
                        x + 17, y + 85, 24, 2
                );
                dobra.setFill(Color.rgb(165, 180, 180));

                // TRAVESSEIRO
                Rectangle travesseiro = new Rectangle(
                        x + 17, y + 54, 24, 15
                );
                travesseiro.setFill(Color.rgb(235, 232, 218));
                travesseiro.setStroke(Color.rgb(190, 190, 180));
                travesseiro.setStrokeWidth(1);
                travesseiro.setArcWidth(7);
                travesseiro.setArcHeight(7);

                // VASO SANITÁRIO - SOMBRA
                Rectangle sombraVaso = new Rectangle(
                        x + 77, y + 99, 27, 31
                );
                sombraVaso.setFill(Color.rgb(100, 85, 65, 0.2));

                // CAIXA DO VASO
                Rectangle caixaVaso = new Rectangle(
                        x + 79, y + 94, 21, 10
                );
                caixaVaso.setFill(Color.rgb(205, 205, 198));
                caixaVaso.setStroke(Color.rgb(110, 110, 105));
                caixaVaso.setStrokeWidth(1);

                // BASE DO VASO
                Rectangle vaso = new Rectangle(
                        x + 76, y + 101, 27, 27
                );
                vaso.setFill(Color.rgb(225, 225, 215));
                vaso.setStroke(Color.rgb(110, 110, 105));
                vaso.setStrokeWidth(2);
                vaso.setArcWidth(10);
                vaso.setArcHeight(10);

                // ASSENTO
                Rectangle assento = new Rectangle(
                        x + 81, y + 105, 17, 18
                );
                assento.setFill(Color.rgb(175, 180, 175));
                assento.setStroke(Color.rgb(120, 120, 115));
                assento.setStrokeWidth(1);
                assento.setArcWidth(8);
                assento.setArcHeight(8);

                // DETALHE DO ASSENTO
                Rectangle detalheAssento = new Rectangle(
                        x + 85, y + 109, 9, 10
                );
                detalheAssento.setFill(Color.rgb(215, 215, 205));
                detalheAssento.setArcWidth(5);
                detalheAssento.setArcHeight(5);

                // PEQUENA PRATELEIRA
                Rectangle prateleira = new Rectangle(
                        x + 72, y + 48, 31, 5
                );
                prateleira.setFill(Color.rgb(110, 80, 55));
                prateleira.setStroke(Color.rgb(70, 50, 35));
                prateleira.setStrokeWidth(1);

                // OBJETOS SOBRE A PRATELEIRA
                Rectangle livro1 = new Rectangle(
                        x + 75, y + 40, 9, 8
                );
                livro1.setFill(Color.rgb(150, 75, 65));

                Rectangle livro2 = new Rectangle(
                        x + 86, y + 42, 10, 6
                );
                livro2.setFill(Color.rgb(75, 105, 125));

                // ADICIONA TODOS OS OBJETOS
                mapa.getChildren().addAll(
                        sombraCama,
                        cama,
                        colchao,
                        cobertor,
                        dobra,
                        travesseiro,
                        sombraVaso,
                        caixaVaso,
                        vaso,
                        assento,
                        detalheAssento,
                        prateleira,
                        livro1,
                        livro2
                );
        }


        
        
        private void criarMobiliaEnfermaria() {

                // =========================
                // MACA 1
                // =========================

                Rectangle sombraMaca1 = new Rectangle(
                        812, 175, 62, 30
                );
                sombraMaca1.setFill(Color.rgb(60, 65, 65, 0.20));

                Rectangle estruturaMaca1 = new Rectangle(
                        810, 95, 55, 110
                );
                estruturaMaca1.setFill(Color.rgb(100, 110, 115));
                estruturaMaca1.setStroke(Color.rgb(55, 60, 65));
                estruturaMaca1.setStrokeWidth(2);

                Rectangle colchao1 = new Rectangle(
                        814, 99, 47, 102
                );
                colchao1.setFill(Color.rgb(225, 225, 215));
                colchao1.setStroke(Color.rgb(160, 165, 160));

                Rectangle lencol1 = new Rectangle(
                        815, 140, 45, 57
                );
                lencol1.setFill(Color.rgb(170, 195, 200));
                lencol1.setStroke(Color.rgb(125, 155, 160));

                Rectangle dobraLencol1 = new Rectangle(
                        818, 144, 39, 3
                );
                dobraLencol1.setFill(Color.rgb(205, 220, 220));

                Rectangle travesseiro1 = new Rectangle(
                        820, 103, 35, 20
                );
                travesseiro1.setFill(Color.WHITE);
                travesseiro1.setStroke(Color.rgb(180, 180, 175));
                travesseiro1.setArcWidth(8);
                travesseiro1.setArcHeight(8);


                // =========================
                // MACA 2
                // =========================

                Rectangle sombraMaca2 = new Rectangle(
                        892, 175, 62, 30
                );
                sombraMaca2.setFill(Color.rgb(60, 65, 65, 0.20));

                Rectangle estruturaMaca2 = new Rectangle(
                        890, 95, 55, 110
                );
                estruturaMaca2.setFill(Color.rgb(100, 110, 115));
                estruturaMaca2.setStroke(Color.rgb(55, 60, 65));
                estruturaMaca2.setStrokeWidth(2);

                Rectangle colchao2 = new Rectangle(
                        894, 99, 47, 102
                );
                colchao2.setFill(Color.rgb(225, 225, 215));
                colchao2.setStroke(Color.rgb(160, 165, 160));

                Rectangle lencol2 = new Rectangle(
                        895, 140, 45, 57
                );
                lencol2.setFill(Color.rgb(170, 195, 200));
                lencol2.setStroke(Color.rgb(125, 155, 160));

                Rectangle dobraLencol2 = new Rectangle(
                        898, 144, 39, 3
                );
                dobraLencol2.setFill(Color.rgb(205, 220, 220));

                Rectangle travesseiro2 = new Rectangle(
                        900, 103, 35, 20
                );
                travesseiro2.setFill(Color.WHITE);
                travesseiro2.setStroke(Color.rgb(180, 180, 175));
                travesseiro2.setArcWidth(8);
                travesseiro2.setArcHeight(8);


                // =========================
                // SUPORTES DE SORO
                // =========================

                Rectangle suporte1 = new Rectangle(
                        800, 85, 3, 125
                );
                suporte1.setFill(Color.rgb(100, 110, 115));

                Rectangle gancho1 = new Rectangle(
                        794, 84, 15, 3
                );
                gancho1.setFill(Color.rgb(80, 90, 95));

                Rectangle bolsa1 = new Rectangle(
                        790, 90, 12, 19
                );
                bolsa1.setFill(Color.rgb(195, 220, 220));
                bolsa1.setStroke(Color.rgb(110, 150, 155));

                Rectangle suporte2 = new Rectangle(
                        955, 85, 3, 125
                );
                suporte2.setFill(Color.rgb(100, 110, 115));

                Rectangle gancho2 = new Rectangle(
                        949, 84, 15, 3
                );
                gancho2.setFill(Color.rgb(80, 90, 95));

                Rectangle bolsa2 = new Rectangle(
                        945, 90, 12, 19
                );
                bolsa2.setFill(Color.rgb(195, 220, 220));
                bolsa2.setStroke(Color.rgb(110, 150, 155));


                // =========================
                // ARMÁRIO DE MEDICAMENTOS
                // =========================

                Rectangle sombraArmario = new Rectangle(
                        992, 110, 58, 75
                );
                sombraArmario.setFill(Color.rgb(60, 65, 65, 0.20));

                Rectangle armario = new Rectangle(
                        990, 100, 55, 75
                );
                armario.setFill(Color.rgb(165, 180, 175));
                armario.setStroke(Color.rgb(75, 90, 85));
                armario.setStrokeWidth(2);

                Rectangle portaArmario = new Rectangle(
                        995, 105, 45, 65
                );
                portaArmario.setFill(Color.rgb(195, 205, 195));
                portaArmario.setStroke(Color.rgb(125, 140, 130));

                Rectangle prateleira1 = new Rectangle(
                        997, 126, 41, 3
                );
                prateleira1.setFill(Color.rgb(110, 125, 115));

                Rectangle prateleira2 = new Rectangle(
                        997, 148, 41, 3
                );
                prateleira2.setFill(Color.rgb(110, 125, 115));

                Rectangle remedio1 = new Rectangle(
                        1001, 110, 8, 14
                );
                remedio1.setFill(Color.rgb(220, 225, 205));

                Rectangle remedio2 = new Rectangle(
                        1013, 112, 9, 12
                );
                remedio2.setFill(Color.rgb(190, 210, 225));

                Rectangle remedio3 = new Rectangle(
                        1001, 132, 10, 14
                );
                remedio3.setFill(Color.rgb(220, 190, 155));

                Rectangle remedio4 = new Rectangle(
                        1015, 133, 10, 13
                );
                remedio4.setFill(Color.rgb(195, 205, 220));


                // =========================
                // MESA DE ATENDIMENTO
                // =========================

                Rectangle sombraMesa = new Rectangle(
                        992, 198, 58, 28
                );
                sombraMesa.setFill(Color.rgb(60, 50, 40, 0.20));

                Rectangle mesa = new Rectangle(
                        990, 190, 55, 25
                );
                mesa.setFill(Color.rgb(130, 95, 65));
                mesa.setStroke(Color.rgb(75, 50, 35));
                mesa.setStrokeWidth(2);

                Rectangle papel = new Rectangle(
                        996, 194, 18, 13
                );
                papel.setFill(Color.rgb(235, 230, 210));

                Rectangle caneta = new Rectangle(
                        1017, 197, 12, 2
                );
                caneta.setFill(Color.rgb(55, 75, 100));


                // =========================
                // LIXEIRA HOSPITALAR
                // =========================

                Rectangle lixeira = new Rectangle(
                        960, 190, 20, 28
                );
                lixeira.setFill(Color.rgb(90, 155, 135));
                lixeira.setStroke(Color.rgb(50, 95, 80));
                lixeira.setStrokeWidth(2);
                lixeira.setArcWidth(5);
                lixeira.setArcHeight(5);

                Rectangle tampaLixeira = new Rectangle(
                        957, 187, 26, 5
                );
                tampaLixeira.setFill(Color.rgb(65, 120, 100));


                // =========================
                // ADICIONAR AO MAPA
                // =========================

                mapa.getChildren().addAll(
                        sombraMaca1,
                        estruturaMaca1, colchao1,
                        lencol1, dobraLencol1, travesseiro1,

                        sombraMaca2,
                        estruturaMaca2, colchao2,
                        lencol2, dobraLencol2, travesseiro2,

                        suporte1, gancho1, bolsa1,
                        suporte2, gancho2, bolsa2,

                        sombraArmario, armario, portaArmario,
                        prateleira1, prateleira2,
                        remedio1, remedio2,
                        remedio3, remedio4,

                        sombraMesa, mesa, papel, caneta,

                        lixeira, tampaLixeira
                );
        }




        
        private void criarMobiliaGuardas() {

                // =========================
                // MESA DE CONTROLE
                // =========================

                Rectangle sombraMesa = new Rectangle(
                        1127, 110, 115, 58
                );
                sombraMesa.setFill(Color.rgb(50, 45, 40, 0.22));

                // Pés da mesa
                Rectangle peMesa1 = new Rectangle(
                        1130, 145, 8, 20
                );
                Rectangle peMesa2 = new Rectangle(
                        1230, 145, 8, 20
                );

                peMesa1.setFill(Color.rgb(75, 55, 40));
                peMesa2.setFill(Color.rgb(75, 55, 40));

                Rectangle mesa = new Rectangle(
                        1125, 105, 110, 45
                );
                mesa.setFill(Color.rgb(125, 90, 65));
                mesa.setStroke(Color.rgb(65, 45, 35));
                mesa.setStrokeWidth(2);

                Rectangle detalheMesa = new Rectangle(
                        1129, 110, 102, 3
                );
                detalheMesa.setFill(Color.rgb(165, 125, 90));

                // Gaveta
                Rectangle gaveta = new Rectangle(
                        1160, 130, 40, 12
                );
                gaveta.setFill(Color.rgb(100, 70, 50));
                gaveta.setStroke(Color.rgb(65, 45, 35));

                Rectangle puxador = new Rectangle(
                        1176, 134, 8, 3
                );
                puxador.setFill(Color.rgb(195, 175, 125));


                // =========================
                // MONITOR 1
                // =========================

                Rectangle baseMonitor1 = new Rectangle(
                        1147, 100, 14, 5
                );
                baseMonitor1.setFill(Color.rgb(45, 50, 55));

                Rectangle monitor1 = new Rectangle(
                        1135, 75, 38, 28
                );
                monitor1.setFill(Color.rgb(40, 45, 50));
                monitor1.setStroke(Color.rgb(20, 25, 30));
                monitor1.setStrokeWidth(2);

                Rectangle tela1 = new Rectangle(
                        1139, 79, 30, 20
                );
                tela1.setFill(Color.rgb(85, 140, 150));

                Rectangle detalheTela1 = new Rectangle(
                        1142, 83, 23, 2
                );
                detalheTela1.setFill(Color.rgb(145, 195, 185));


                // =========================
                // MONITOR 2
                // =========================

                Rectangle baseMonitor2 = new Rectangle(
                        1197, 100, 14, 5
                );
                baseMonitor2.setFill(Color.rgb(45, 50, 55));

                Rectangle monitor2 = new Rectangle(
                        1185, 75, 38, 28
                );
                monitor2.setFill(Color.rgb(40, 45, 50));
                monitor2.setStroke(Color.rgb(20, 25, 30));
                monitor2.setStrokeWidth(2);

                Rectangle tela2 = new Rectangle(
                        1189, 79, 30, 20
                );
                tela2.setFill(Color.rgb(85, 140, 150));

                Rectangle detalheTela2 = new Rectangle(
                        1192, 83, 23, 2
                );
                detalheTela2.setFill(Color.rgb(145, 195, 185));


                // =========================
                // TECLADO E DOCUMENTOS
                // =========================

                Rectangle teclado = new Rectangle(
                        1150, 117, 45, 9
                );
                teclado.setFill(Color.rgb(55, 60, 65));
                teclado.setStroke(Color.rgb(30, 35, 40));

                Rectangle documento = new Rectangle(
                        1200, 115, 22, 17
                );
                documento.setFill(Color.rgb(225, 220, 200));
                documento.setStroke(Color.rgb(150, 145, 125));

                Rectangle linhaDocumento = new Rectangle(
                        1204, 120, 14, 2
                );
                linhaDocumento.setFill(Color.rgb(150, 150, 140));


                // =========================
                // CADEIRA
                // =========================

                Rectangle sombraCadeira = new Rectangle(
                        1157, 180, 47, 32
                );
                sombraCadeira.setFill(Color.rgb(40, 40, 40, 0.20));

                Rectangle encostoCadeira = new Rectangle(
                        1160, 165, 38, 22
                );
                encostoCadeira.setFill(Color.rgb(65, 80, 100));
                encostoCadeira.setStroke(Color.rgb(35, 45, 60));
                encostoCadeira.setStrokeWidth(2);
                encostoCadeira.setArcWidth(8);
                encostoCadeira.setArcHeight(8);

                Rectangle assentoCadeira = new Rectangle(
                        1155, 185, 48, 25
                );
                assentoCadeira.setFill(Color.rgb(85, 100, 120));
                assentoCadeira.setStroke(Color.rgb(35, 45, 60));
                assentoCadeira.setStrokeWidth(2);
                assentoCadeira.setArcWidth(6);
                assentoCadeira.setArcHeight(6);

                Rectangle baseCadeira = new Rectangle(
                        1175, 207, 8, 9
                );
                baseCadeira.setFill(Color.rgb(55, 60, 65));


                // =========================
                // PAINEL DE CÂMERAS
                // =========================

                Rectangle sombraPainel = new Rectangle(
                        1282, 90, 78, 68
                );
                sombraPainel.setFill(Color.rgb(40, 45, 50, 0.20));

                Rectangle painel = new Rectangle(
                        1280, 85, 75, 65
                );
                painel.setFill(Color.rgb(50, 60, 65));
                painel.setStroke(Color.rgb(25, 35, 40));
                painel.setStrokeWidth(3);

                Color corCamera = Color.rgb(85, 135, 125);

                Rectangle camera1 = new Rectangle(1287, 92, 28, 23);
                Rectangle camera2 = new Rectangle(1320, 92, 28, 23);
                Rectangle camera3 = new Rectangle(1287, 120, 28, 23);
                Rectangle camera4 = new Rectangle(1320, 120, 28, 23);

                camera1.setFill(corCamera);
                camera2.setFill(Color.rgb(105, 125, 145));
                camera3.setFill(Color.rgb(125, 140, 115));
                camera4.setFill(Color.rgb(95, 130, 145));

                // Linhas de monitoramento
                Rectangle linhaCamera1 = new Rectangle(1290, 97, 20, 2);
                Rectangle linhaCamera2 = new Rectangle(1323, 97, 20, 2);
                Rectangle linhaCamera3 = new Rectangle(1290, 125, 20, 2);
                Rectangle linhaCamera4 = new Rectangle(1323, 125, 20, 2);

                linhaCamera1.setFill(Color.rgb(175, 200, 185));
                linhaCamera2.setFill(Color.rgb(175, 200, 185));
                linhaCamera3.setFill(Color.rgb(175, 200, 185));
                linhaCamera4.setFill(Color.rgb(175, 200, 185));


                // =========================
                // ARMÁRIO DE EQUIPAMENTOS
                // =========================

                Rectangle sombraArmario = new Rectangle(
                        1282, 180, 78, 48
                );
                sombraArmario.setFill(Color.rgb(40, 45, 50, 0.20));

                Rectangle armario = new Rectangle(
                        1280, 175, 75, 45
                );
                armario.setFill(Color.rgb(125, 140, 150));
                armario.setStroke(Color.rgb(55, 65, 75));
                armario.setStrokeWidth(2);

                Rectangle portaEsquerda = new Rectangle(
                        1285, 180, 32, 35
                );
                portaEsquerda.setFill(Color.rgb(155, 165, 170));
                portaEsquerda.setStroke(Color.rgb(85, 95, 100));

                Rectangle portaDireita = new Rectangle(
                        1319, 180, 31, 35
                );
                portaDireita.setFill(Color.rgb(155, 165, 170));
                portaDireita.setStroke(Color.rgb(85, 95, 100));

                Rectangle puxador1 = new Rectangle(
                        1310, 193, 3, 8
                );
                Rectangle puxador2 = new Rectangle(
                        1322, 193, 3, 8
                );

                puxador1.setFill(Color.rgb(65, 70, 75));
                puxador2.setFill(Color.rgb(65, 70, 75));


                // =========================
                // ADICIONAR AO MAPA
                // =========================

                mapa.getChildren().addAll(
                        sombraMesa,
                        peMesa1, peMesa2,
                        mesa, detalheMesa,
                        gaveta, puxador,

                        baseMonitor1, monitor1,
                        tela1, detalheTela1,

                        baseMonitor2, monitor2,
                        tela2, detalheTela2,

                        teclado, documento, linhaDocumento,

                        sombraCadeira,
                        encostoCadeira, assentoCadeira,
                        baseCadeira,

                        sombraPainel, painel,
                        camera1, camera2, camera3, camera4,
                        linhaCamera1, linhaCamera2,
                        linhaCamera3, linhaCamera4,

                        sombraArmario, armario,
                        portaEsquerda, portaDireita,
                        puxador1, puxador2
                );
        }



        
        private void criarMobiliaSeguranca() {

                // =========================
                // PAINEL PRINCIPAL
                // =========================

                Rectangle sombraPainel = new Rectangle(1439, 69, 145, 85);
                sombraPainel.setFill(Color.rgb(30, 35, 40, 0.25));

                Rectangle painel = new Rectangle(1435, 65, 145, 85);
                painel.setFill(Color.rgb(45, 55, 65));
                painel.setStroke(Color.rgb(25, 30, 35));
                painel.setStrokeWidth(3);

                Rectangle bordaInterna = new Rectangle(1440, 70, 135, 75);
                bordaInterna.setFill(Color.rgb(65, 75, 85));
                bordaInterna.setStroke(Color.rgb(35, 40, 45));

                // SEIS TELAS DE MONITORAMENTO

                Color corTela = Color.rgb(65, 115, 125);

                Rectangle tela1 = new Rectangle(1443, 73, 40, 30);
                Rectangle tela2 = new Rectangle(1487, 73, 40, 30);
                Rectangle tela3 = new Rectangle(1531, 73, 40, 30);

                Rectangle tela4 = new Rectangle(1443, 110, 40, 30);
                Rectangle tela5 = new Rectangle(1487, 110, 40, 30);
                Rectangle tela6 = new Rectangle(1531, 110, 40, 30);

                Rectangle[] telas = {
                        tela1, tela2, tela3,
                        tela4, tela5, tela6
                };

                for (Rectangle tela : telas) {
                        tela.setFill(corTela);
                        tela.setStroke(Color.rgb(25, 35, 40));
                        tela.setStrokeWidth(2);
                }

                // Detalhes das imagens nas câmeras
                Rectangle detalhe1 = new Rectangle(1448, 80, 28, 2);
                Rectangle detalhe2 = new Rectangle(1492, 80, 28, 2);
                Rectangle detalhe3 = new Rectangle(1536, 80, 28, 2);

                Rectangle detalhe4 = new Rectangle(1448, 117, 28, 2);
                Rectangle detalhe5 = new Rectangle(1492, 117, 28, 2);
                Rectangle detalhe6 = new Rectangle(1536, 117, 28, 2);

                Rectangle[] detalhes = {
                        detalhe1, detalhe2, detalhe3,
                        detalhe4, detalhe5, detalhe6
                };

                for (Rectangle detalhe : detalhes) {
                        detalhe.setFill(Color.rgb(165, 195, 175));
                }

                // Pequenos indicadores do painel
                Rectangle indicador1 = new Rectangle(1550, 74, 5, 5);
                Rectangle indicador2 = new Rectangle(1559, 74, 5, 5);

                indicador1.setFill(Color.LIMEGREEN);
                indicador2.setFill(Color.ORANGE);


                // =========================
                // MESA DE CONTROLE
                // =========================

                Rectangle sombraMesa = new Rectangle(1439, 174, 145, 35);
                sombraMesa.setFill(Color.rgb(30, 30, 30, 0.22));

                Rectangle peMesa1 = new Rectangle(1445, 198, 8, 15);
                Rectangle peMesa2 = new Rectangle(1562, 198, 8, 15);

                peMesa1.setFill(Color.rgb(65, 50, 40));
                peMesa2.setFill(Color.rgb(65, 50, 40));

                Rectangle mesa = new Rectangle(1435, 170, 145, 35);
                mesa.setFill(Color.rgb(115, 85, 65));
                mesa.setStroke(Color.rgb(55, 45, 40));
                mesa.setStrokeWidth(2);

                Rectangle detalheMesa = new Rectangle(1440, 174, 135, 3);
                detalheMesa.setFill(Color.rgb(160, 120, 85));

                // Gaveta central
                Rectangle gaveta = new Rectangle(1485, 190, 45, 10);
                gaveta.setFill(Color.rgb(90, 65, 50));
                gaveta.setStroke(Color.rgb(55, 45, 35));

                Rectangle puxador = new Rectangle(1502, 193, 10, 3);
                puxador.setFill(Color.rgb(195, 175, 135));


                // =========================
                // COMPUTADOR 1
                // =========================

                Rectangle computador1 = new Rectangle(1450, 153, 35, 22);
                computador1.setFill(Color.rgb(35, 40, 45));
                computador1.setStroke(Color.rgb(20, 25, 30));
                computador1.setStrokeWidth(2);

                Rectangle telaComputador1 = new Rectangle(1454, 157, 27, 14);
                telaComputador1.setFill(Color.rgb(75, 145, 155));

                Rectangle baseComputador1 = new Rectangle(1461, 175, 13, 3);
                baseComputador1.setFill(Color.rgb(45, 50, 55));


                // =========================
                // COMPUTADOR 2
                // =========================

                Rectangle computador2 = new Rectangle(1525, 153, 35, 22);
                computador2.setFill(Color.rgb(35, 40, 45));
                computador2.setStroke(Color.rgb(20, 25, 30));
                computador2.setStrokeWidth(2);

                Rectangle telaComputador2 = new Rectangle(1529, 157, 27, 14);
                telaComputador2.setFill(Color.rgb(75, 145, 155));

                Rectangle baseComputador2 = new Rectangle(1536, 175, 13, 3);
                baseComputador2.setFill(Color.rgb(45, 50, 55));


                // =========================
                // TECLADOS
                // =========================

                Rectangle teclado1 = new Rectangle(1450, 180, 30, 6);
                Rectangle teclado2 = new Rectangle(1525, 180, 30, 6);

                teclado1.setFill(Color.rgb(45, 50, 55));
                teclado2.setFill(Color.rgb(45, 50, 55));


                // =========================
                // RACK DE SERVIDORES
                // =========================

                Rectangle sombraRack = new Rectangle(1644, 69, 75, 115);
                sombraRack.setFill(Color.rgb(30, 30, 30, 0.22));

                Rectangle rack = new Rectangle(1640, 65, 75, 115);
                rack.setFill(Color.rgb(50, 60, 70));
                rack.setStroke(Color.rgb(25, 30, 35));
                rack.setStrokeWidth(3);

                Rectangle lateralRack = new Rectangle(1708, 69, 3, 107);
                lateralRack.setFill(Color.rgb(85, 95, 105));

                // SERVIDORES

                Rectangle servidor1 = new Rectangle(1647, 73, 61, 28);
                Rectangle servidor2 = new Rectangle(1647, 108, 61, 28);
                Rectangle servidor3 = new Rectangle(1647, 143, 61, 28);

                Rectangle[] servidores = {
                        servidor1, servidor2, servidor3
                };

                for (Rectangle servidor : servidores) {
                        servidor.setFill(Color.rgb(90, 105, 115));
                        servidor.setStroke(Color.rgb(35, 45, 50));
                        servidor.setStrokeWidth(2);
                }

                // Linhas de ventilação
                Rectangle ventilacao1 = new Rectangle(1653, 80, 25, 2);
                Rectangle ventilacao2 = new Rectangle(1653, 85, 25, 2);
                Rectangle ventilacao3 = new Rectangle(1653, 90, 25, 2);

                Rectangle ventilacao4 = new Rectangle(1653, 115, 25, 2);
                Rectangle ventilacao5 = new Rectangle(1653, 120, 25, 2);
                Rectangle ventilacao6 = new Rectangle(1653, 125, 25, 2);

                Rectangle ventilacao7 = new Rectangle(1653, 150, 25, 2);
                Rectangle ventilacao8 = new Rectangle(1653, 155, 25, 2);
                Rectangle ventilacao9 = new Rectangle(1653, 160, 25, 2);

                Rectangle[] ventilacoes = {
                        ventilacao1, ventilacao2, ventilacao3,
                        ventilacao4, ventilacao5, ventilacao6,
                        ventilacao7, ventilacao8, ventilacao9
                };

                for (Rectangle ventilacao : ventilacoes) {
                        ventilacao.setFill(Color.rgb(40, 50, 55));
                }

                // INDICADORES DOS SERVIDORES

                Rectangle led1 = new Rectangle(1695, 82, 5, 5);
                Rectangle led2 = new Rectangle(1695, 117, 5, 5);
                Rectangle led3 = new Rectangle(1695, 152, 5, 5);

                led1.setFill(Color.LIMEGREEN);
                led2.setFill(Color.LIMEGREEN);
                led3.setFill(Color.LIMEGREEN);


                // =========================
                // ARMÁRIO DE EQUIPAMENTOS
                // =========================

                Rectangle sombraArmario = new Rectangle(1644, 194, 75, 35);
                sombraArmario.setFill(Color.rgb(30, 30, 30, 0.20));

                Rectangle armario = new Rectangle(1640, 190, 75, 35);
                armario.setFill(Color.rgb(125, 140, 150));
                armario.setStroke(Color.rgb(55, 65, 75));
                armario.setStrokeWidth(2);

                Rectangle porta1 = new Rectangle(1645, 194, 31, 27);
                Rectangle porta2 = new Rectangle(1679, 194, 31, 27);

                porta1.setFill(Color.rgb(150, 160, 165));
                porta2.setFill(Color.rgb(150, 160, 165));

                porta1.setStroke(Color.rgb(75, 85, 90));
                porta2.setStroke(Color.rgb(75, 85, 90));

                Rectangle puxador1 = new Rectangle(1670, 204, 3, 7);
                Rectangle puxador2 = new Rectangle(1681, 204, 3, 7);

                puxador1.setFill(Color.rgb(55, 60, 65));
                puxador2.setFill(Color.rgb(55, 60, 65));


                // =========================
                // ADICIONAR AO MAPA
                // =========================

                mapa.getChildren().addAll(
                        sombraPainel,
                        painel, bordaInterna,
                        tela1, tela2, tela3,
                        tela4, tela5, tela6,
                        detalhe1, detalhe2, detalhe3,
                        detalhe4, detalhe5, detalhe6,
                        indicador1, indicador2,

                        sombraMesa,
                        peMesa1, peMesa2,
                        mesa, detalheMesa,
                        gaveta, puxador,

                        computador1, telaComputador1, baseComputador1,
                        computador2, telaComputador2, baseComputador2,
                        teclado1, teclado2,

                        sombraRack,
                        rack, lateralRack,
                        servidor1, servidor2, servidor3,
                        ventilacao1, ventilacao2, ventilacao3,
                        ventilacao4, ventilacao5, ventilacao6,
                        ventilacao7, ventilacao8, ventilacao9,
                        led1, led2, led3,

                        sombraArmario,
                        armario, porta1, porta2,
                        puxador1, puxador2
                );
        }


        private void criarDetalhesAlojamento() {

                // =========================
                // BANCO 1
                // =========================

                Rectangle sombraBanco1 = new Rectangle(
                        105, 285, 100, 35
                );
                sombraBanco1.setFill(Color.rgb(70, 60, 45, 0.20));

                Rectangle pernasBanco1 = new Rectangle(
                        115, 275, 80, 30
                );
                pernasBanco1.setFill(Color.rgb(75, 55, 40));

                Rectangle assentoBanco1 = new Rectangle(
                        105, 270, 100, 12
                );
                assentoBanco1.setFill(Color.rgb(135, 90, 55));
                assentoBanco1.setStroke(Color.rgb(75, 50, 35));
                assentoBanco1.setStrokeWidth(2);

                Rectangle detalheBanco1 = new Rectangle(
                        112, 273, 86, 2
                );
                detalheBanco1.setFill(Color.rgb(175, 125, 80));


                // =========================
                // BANCO 2
                // =========================

                Rectangle sombraBanco2 = new Rectangle(
                        355, 285, 100, 35
                );
                sombraBanco2.setFill(Color.rgb(70, 60, 45, 0.20));

                Rectangle pernasBanco2 = new Rectangle(
                        365, 275, 80, 30
                );
                pernasBanco2.setFill(Color.rgb(75, 55, 40));

                Rectangle assentoBanco2 = new Rectangle(
                        355, 270, 100, 12
                );
                assentoBanco2.setFill(Color.rgb(135, 90, 55));
                assentoBanco2.setStroke(Color.rgb(75, 50, 35));
                assentoBanco2.setStrokeWidth(2);

                Rectangle detalheBanco2 = new Rectangle(
                        362, 273, 86, 2
                );
                detalheBanco2.setFill(Color.rgb(175, 125, 80));


                // =========================
                // QUADRO DE AVISOS
                // =========================

                Rectangle sombraQuadro = new Rectangle(
                        245, 235, 100, 65
                );
                sombraQuadro.setFill(Color.rgb(60, 50, 40, 0.18));

                Rectangle quadro = new Rectangle(
                        240, 230, 100, 65
                );
                quadro.setFill(Color.rgb(90, 65, 45));
                quadro.setStroke(Color.rgb(55, 40, 30));
                quadro.setStrokeWidth(3);

                Rectangle papel1 = new Rectangle(
                        250, 240, 35, 20
                );
                papel1.setFill(Color.rgb(235, 225, 190));

                Rectangle papel2 = new Rectangle(
                        295, 240, 35, 20
                );
                papel2.setFill(Color.rgb(220, 215, 195));

                Rectangle papel3 = new Rectangle(
                        260, 268, 60, 15
                );
                papel3.setFill(Color.rgb(195, 185, 155));


                // =========================
                // LIXEIRA
                // =========================

                Rectangle sombraLixeira = new Rectangle(
                        475, 285, 27, 35
                );
                sombraLixeira.setFill(Color.rgb(60, 50, 40, 0.20));

                Rectangle lixeira = new Rectangle(
                        475, 280, 25, 32
                );
                lixeira.setFill(Color.rgb(105, 115, 110));
                lixeira.setStroke(Color.rgb(55, 65, 60));
                lixeira.setStrokeWidth(2);
                lixeira.setArcWidth(5);
                lixeira.setArcHeight(5);

                Rectangle tampaLixeira = new Rectangle(
                        472, 277, 31, 5
                );
                tampaLixeira.setFill(Color.rgb(75, 85, 80));
                tampaLixeira.setStroke(Color.rgb(45, 55, 50));


                // =========================
                // DETALHES DO PISO
                // =========================

                Rectangle linhaPiso1 = new Rectangle(
                        220, 325, 100, 2
                );
                linhaPiso1.setFill(Color.rgb(145, 135, 115, 0.35));

                Rectangle linhaPiso2 = new Rectangle(
                        220, 335, 100, 2
                );
                linhaPiso2.setFill(Color.rgb(145, 135, 115, 0.35));


                // ADICIONA TODOS OS ELEMENTOS
                mapa.getChildren().addAll(
                        sombraBanco1,
                        pernasBanco1,
                        assentoBanco1,
                        detalheBanco1,

                        sombraBanco2,
                        pernasBanco2,
                        assentoBanco2,
                        detalheBanco2,

                        sombraQuadro,
                        quadro,
                        papel1,
                        papel2,
                        papel3,

                        sombraLixeira,
                        lixeira,
                        tampaLixeira,

                        linhaPiso1,
                        linhaPiso2
                );
        }



        private void adicionarObjeto(double x, double y, double largura, double altura,
                                     Color preenchimento, Color contorno) {
                Rectangle objeto = new Rectangle(x, y, largura, altura);
                objeto.setFill(preenchimento);
                objeto.setStroke(contorno);
                objeto.setStrokeWidth(2);
                objeto.setArcWidth(5);
                objeto.setArcHeight(5);
                mapa.getChildren().add(objeto);
        }

        private void criarMobiliaAmbientes() {
                // ACADEMIA: equipamentos e pesos
                adicionarObjeto(945, 430, 55, 90, Color.rgb(75, 85, 90), Color.rgb(35, 40, 45));
                adicionarObjeto(952, 438, 41, 12, Color.rgb(150, 155, 155), Color.rgb(55, 60, 65));
                adicionarObjeto(952, 500, 41, 12, Color.rgb(150, 155, 155), Color.rgb(55, 60, 65));
                adicionarObjeto(1030, 430, 55, 90, Color.rgb(100, 105, 105), Color.rgb(40, 45, 45));
                adicionarObjeto(1038, 445, 39, 8, Color.rgb(55, 60, 65), Color.rgb(25, 30, 35));
                adicionarObjeto(1038, 495, 39, 8, Color.rgb(55, 60, 65), Color.rgb(25, 30, 35));
                adicionarObjeto(980, 545, 90, 18, Color.rgb(125, 90, 60), Color.rgb(65, 45, 30));

                // PÁTIO: bancos, canteiros e quadra demarcada
                adicionarObjeto(1210, 430, 145, 12, Color.rgb(130, 90, 55), Color.rgb(70, 50, 35));
                adicionarObjeto(1218, 442, 12, 24, Color.rgb(80, 60, 45), Color.rgb(55, 40, 30));
                adicionarObjeto(1335, 442, 12, 24, Color.rgb(80, 60, 45), Color.rgb(55, 40, 30));
                adicionarObjeto(1660, 430, 145, 12, Color.rgb(130, 90, 55), Color.rgb(70, 50, 35));
                adicionarObjeto(1668, 442, 12, 24, Color.rgb(80, 60, 45), Color.rgb(55, 40, 30));
                adicionarObjeto(1785, 442, 12, 24, Color.rgb(80, 60, 45), Color.rgb(55, 40, 30));
                adicionarObjeto(1390, 450, 260, 115, Color.rgb(115, 160, 100), Color.rgb(75, 115, 65));
                adicionarObjeto(1400, 460, 240, 95, Color.rgb(130, 175, 110), Color.rgb(90, 130, 75));
                adicionarObjeto(1515, 480, 10, 55, Color.rgb(235, 235, 220), Color.rgb(235, 235, 220));
                adicionarObjeto(1485, 505, 70, 5, Color.rgb(235, 235, 220), Color.rgb(235, 235, 220));

                // REFEITÓRIO: mesas e bancos
                adicionarObjeto(75, 825, 115, 55, Color.rgb(145, 100, 65), Color.rgb(75, 50, 35));
                adicionarObjeto(215, 825, 115, 55, Color.rgb(145, 100, 65), Color.rgb(75, 50, 35));
                adicionarObjeto(75, 915, 115, 55, Color.rgb(145, 100, 65), Color.rgb(75, 50, 35));
                adicionarObjeto(215, 915, 115, 55, Color.rgb(145, 100, 65), Color.rgb(75, 50, 35));
                adicionarObjeto(85, 810, 95, 8, Color.rgb(185, 145, 100), Color.rgb(100, 70, 45));
                adicionarObjeto(225, 810, 95, 8, Color.rgb(185, 145, 100), Color.rgb(100, 70, 45));

                // COZINHA: bancada, fogões e pia
                adicionarObjeto(65, 1060, 125, 35, Color.rgb(115, 120, 115), Color.rgb(55, 60, 55));
                adicionarObjeto(210, 1060, 125, 35, Color.rgb(115, 120, 115), Color.rgb(55, 60, 55));
                adicionarObjeto(75, 1068, 35, 18, Color.rgb(55, 60, 60), Color.rgb(30, 35, 35));
                adicionarObjeto(125, 1068, 35, 18, Color.rgb(55, 60, 60), Color.rgb(30, 35, 35));
                adicionarObjeto(235, 1068, 80, 18, Color.rgb(190, 200, 195), Color.rgb(90, 100, 95));

                // OFICINA: bancadas e armários de ferramentas
                adicionarObjeto(475, 815, 255, 38, Color.rgb(135, 90, 55), Color.rgb(70, 45, 30));
                adicionarObjeto(490, 875, 90, 65, Color.rgb(100, 110, 115), Color.rgb(45, 55, 60));
                adicionarObjeto(600, 875, 90, 65, Color.rgb(100, 110, 115), Color.rgb(45, 55, 60));
                adicionarObjeto(500, 822, 18, 18, Color.rgb(190, 175, 135), Color.rgb(90, 80, 55));
                adicionarObjeto(535, 822, 18, 18, Color.rgb(190, 175, 135), Color.rgb(90, 80, 55));
                adicionarObjeto(570, 822, 18, 18, Color.rgb(190, 175, 135), Color.rgb(90, 80, 55));

                // LAVANDERIA: máquinas e tanque
                adicionarObjeto(835, 815, 75, 90, Color.rgb(190, 200, 200), Color.rgb(85, 100, 105));
                adicionarObjeto(845, 830, 55, 55, Color.rgb(105, 135, 145), Color.rgb(55, 70, 75));
                adicionarObjeto(930, 815, 75, 90, Color.rgb(190, 200, 200), Color.rgb(85, 100, 105));
                adicionarObjeto(940, 830, 55, 55, Color.rgb(105, 135, 145), Color.rgb(55, 70, 75));
                adicionarObjeto(1025, 815, 60, 35, Color.rgb(155, 165, 160), Color.rgb(75, 85, 80));

                // DEPÓSITO: prateleiras e caixas
                adicionarObjeto(1170, 805, 350, 18, Color.rgb(115, 85, 60), Color.rgb(65, 45, 30));
                adicionarObjeto(1170, 885, 350, 18, Color.rgb(115, 85, 60), Color.rgb(65, 45, 30));
                adicionarObjeto(1190, 835, 55, 42, Color.rgb(175, 135, 85), Color.rgb(95, 65, 40));
                adicionarObjeto(1260, 835, 55, 42, Color.rgb(175, 135, 85), Color.rgb(95, 65, 40));
                adicionarObjeto(1340, 835, 55, 42, Color.rgb(175, 135, 85), Color.rgb(95, 65, 40));
                adicionarObjeto(1420, 835, 75, 42, Color.rgb(175, 135, 85), Color.rgb(95, 65, 40));
                adicionarObjeto(1200, 915, 65, 55, Color.rgb(155, 120, 80), Color.rgb(85, 60, 40));
                adicionarObjeto(1300, 915, 65, 55, Color.rgb(155, 120, 80), Color.rgb(85, 60, 40));

                // VISITAS: mesas e cadeiras
                adicionarObjeto(1640, 825, 95, 35, Color.rgb(145, 105, 75), Color.rgb(75, 50, 35));
                adicionarObjeto(1760, 825, 95, 35, Color.rgb(145, 105, 75), Color.rgb(75, 50, 35));
                adicionarObjeto(1650, 885, 75, 25, Color.rgb(75, 95, 110), Color.rgb(35, 50, 65));
                adicionarObjeto(1770, 885, 75, 25, Color.rgb(75, 95, 110), Color.rgb(35, 50, 65));
                adicionarObjeto(1645, 940, 210, 12, Color.rgb(130, 90, 55), Color.rgb(70, 50, 35));

                // PORTARIA: balcão e controle de acesso
                adicionarObjeto(1180, 1070, 330, 28, Color.rgb(115, 85, 65), Color.rgb(65, 45, 35));
                adicionarObjeto(1200, 1080, 55, 32, Color.rgb(45, 55, 60), Color.rgb(20, 30, 35));
                adicionarObjeto(1280, 1080, 55, 32, Color.rgb(45, 55, 60), Color.rgb(20, 30, 35));
                adicionarObjeto(1390, 1055, 100, 55, Color.rgb(145, 155, 155), Color.rgb(70, 80, 80));

                // ADMINISTRAÇÃO: mesa, armário e computador
                adicionarObjeto(1640, 1070, 220, 42, Color.rgb(135, 95, 65), Color.rgb(70, 45, 30));
                adicionarObjeto(1660, 1038, 42, 28, Color.rgb(40, 45, 50), Color.rgb(20, 25, 30));
                adicionarObjeto(1665, 1043, 32, 18, Color.rgb(80, 145, 155), Color.rgb(45, 75, 80));
                adicionarObjeto(1780, 1045, 75, 75, Color.rgb(150, 160, 160), Color.rgb(75, 85, 85));
        }

}