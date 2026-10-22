
import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.RoundRectangle;

public class Jogador {

    private final Group visual;
    private final double velocidade;
    private final double tamanho;

    public Jogador(double x, double y) {
        tamanho = 36;
        velocidade = 10;

        visual = new Group();

        // Paleta de cores
        Color contorno = Color.rgb(48, 35, 31);
        Color pele = Color.rgb(232, 177, 133);
        Color uniforme = Color.rgb(235, 112, 35);
        Color uniformeEscuro = Color.rgb(181, 68, 24);
        Color uniformeClaro = Color.rgb(255, 157, 72);
        Color cabelo = Color.rgb(62, 43, 32);
        Color calca = Color.rgb(48, 65, 91);
        Color bota = Color.rgb(38, 35, 34);

        // Sombra no chão
        Ellipse sombra = new Ellipse(18, 25, 13, 9);
        sombra.setFill(Color.rgb(0, 0, 0, 0.18));

        // Pernas
        Rectangle pernaEsquerda = new Rectangle(
                9, 23, 7, 9
        );
        pernaEsquerda.setArcWidth(3);
        pernaEsquerda.setArcHeight(3);
        pernaEsquerda.setFill(calca);
        pernaEsquerda.setStroke(contorno);
        pernaEsquerda.setStrokeWidth(1.5);

        Rectangle pernaDireita = new Rectangle(
                20, 23, 7, 9
        );
        pernaDireita.setArcWidth(3);
        pernaDireita.setArcHeight(3);
        pernaDireita.setFill(calca);
        pernaDireita.setStroke(contorno);
        pernaDireita.setStrokeWidth(1.5);

        // Botas
        Rectangle botaEsquerda = new Rectangle(
                8, 29, 8, 5
        );
        botaEsquerda.setArcWidth(2);
        botaEsquerda.setArcHeight(2);
        botaEsquerda.setFill(bota);
        botaEsquerda.setStroke(contorno);

        Rectangle botaDireita = new Rectangle(
                20, 29, 8, 5
        );
        botaDireita.setArcWidth(2);
        botaDireita.setArcHeight(2);
        botaDireita.setFill(bota);
        botaDireita.setStroke(contorno);

        // Braços
        Rectangle bracoEsquerdo = new Rectangle(
                3, 13, 7, 12
        );
        bracoEsquerdo.setArcWidth(4);
        bracoEsquerdo.setArcHeight(4);
        bracoEsquerdo.setFill(uniformeEscuro);
        bracoEsquerdo.setStroke(contorno);
        bracoEsquerdo.setStrokeWidth(1.5);

        Rectangle bracoDireito = new Rectangle(
                26, 13, 7, 12
        );
        bracoDireito.setArcWidth(4);
        bracoDireito.setArcHeight(4);
        bracoDireito.setFill(uniformeEscuro);
        bracoDireito.setStroke(contorno);
        bracoDireito.setStrokeWidth(1.5);

        // Mãos
        Circle maoEsquerda = new Circle(6, 25, 3, pele);
        maoEsquerda.setStroke(contorno);
        maoEsquerda.setStrokeWidth(1);

        Circle maoDireita = new Circle(30, 25, 3, pele);
        maoDireita.setStroke(contorno);
        maoDireita.setStrokeWidth(1);

        // Tronco do uniforme
        Rectangle tronco = new Rectangle(
                8, 10, 20, 16
        );
        tronco.setArcWidth(5);
        tronco.setArcHeight(5);
        tronco.setFill(uniforme);
        tronco.setStroke(contorno);
        tronco.setStrokeWidth(1.8);

        // Sombra lateral do uniforme
        Rectangle sombraUniforme = new Rectangle(
                23, 13, 4, 10
        );
        sombraUniforme.setFill(uniformeEscuro);

        // Faixa clara no uniforme
        Rectangle faixa = new Rectangle(
                11, 14, 14, 2
        );
        faixa.setFill(uniformeClaro);

        // Gola
        Line golaEsquerda = new Line(13, 10, 17, 14);
        golaEsquerda.setStroke(contorno);
        golaEsquerda.setStrokeWidth(1.5);

        Line golaDireita = new Line(23, 10, 19, 14);
        golaDireita.setStroke(contorno);
        golaDireita.setStrokeWidth(1.5);

        // Bolso
        Rectangle bolso = new Rectangle(
                19, 17, 5, 5
        );
        bolso.setFill(uniformeClaro);
        bolso.setStroke(contorno);
        bolso.setStrokeWidth(0.8);

        // Pequeno número de identificação
        Line identificacao = new Line(20, 19, 23, 19);
        identificacao.setStroke(contorno);
        identificacao.setStrokeWidth(0.8);

        // Pescoço
        Rectangle pescoco = new Rectangle(
                14, 7, 8, 5
        );
        pescoco.setFill(pele);
        pescoco.setStroke(contorno);
        pescoco.setStrokeWidth(1);

        // Orelhas
        Circle orelhaEsquerda = new Circle(9, 7, 3, pele);
        orelhaEsquerda.setStroke(contorno);
        orelhaEsquerda.setStrokeWidth(1);

        Circle orelhaDireita = new Circle(27, 7, 3, pele);
        orelhaDireita.setStroke(contorno);
        orelhaDireita.setStrokeWidth(1);

        // Rosto
        Ellipse rosto = new Ellipse(
                18, 6, 9, 9
        );
        rosto.setFill(pele);
        rosto.setStroke(contorno);
        rosto.setStrokeWidth(1.5);

        // Cabelo
        Ellipse cabeloBase = new Ellipse(
                18, 2.5, 9.5, 5
        );
        cabeloBase.setFill(cabelo);
        cabeloBase.setStroke(contorno);
        cabeloBase.setStrokeWidth(1.5);

        // Franja
        Circle franjaEsquerda = new Circle(
                12, 3.5, 3.2, cabelo
        );
        Circle franjaCentro = new Circle(
                17, 1.8, 3.2, cabelo
        );
        Circle franjaDireita = new Circle(
                22, 3.5, 3.2, cabelo
        );

        // Olhos
        Circle olhoEsquerdo = new Circle(
                14.5, 6.5, 1, Color.WHITE
        );
        Circle olhoDireito = new Circle(
                21.5, 6.5, 1, Color.WHITE
        );

        Circle pupilaEsquerda = new Circle(
                14.8, 6.7, 0.55, Color.BLACK
        );
        Circle pupilaDireita = new Circle(
                21.8, 6.7, 0.55, Color.BLACK
        );

        // Boca
        Line boca = new Line(16, 10, 20, 10);
        boca.setStroke(contorno);
        boca.setStrokeWidth(0.8);

        // Ordem das camadas: fundo primeiro, detalhes por último
        visual.getChildren().addAll(
                sombra,
                pernaEsquerda,
                pernaDireita,
                botaEsquerda,
                botaDireita,
                bracoEsquerdo,
                bracoDireito,
                maoEsquerda,
                maoDireita,
                pescoco,
                tronco,
                sombraUniforme,
                faixa,
                golaEsquerda,
                golaDireita,
                bolso,
                identificacao,
                orelhaEsquerda,
                orelhaDireita,
                rosto,
                cabeloBase,
                franjaEsquerda,
                franjaCentro,
                franjaDireita,
                olhoEsquerdo,
                olhoDireito,
                pupilaEsquerda,
                pupilaDireita,
                boca
        );

        visual.setLayoutX(x);
        visual.setLayoutY(y);
    }

    public void mover(double dx, double dy) {
        visual.setLayoutX(
                visual.getLayoutX() + dx * velocidade
        );

        visual.setLayoutY(
                visual.getLayoutY() + dy * velocidade
        );
    }

    public Group getVisual() {
        return visual;
    }

    public double getX() {
        return visual.getLayoutX();
    }

    public double getY() {
        return visual.getLayoutY();
    }

    public void setX(double x) {
        visual.setLayoutX(x);
    }

    public void setY(double y) {
        visual.setLayoutY(y);
    }

    public double getTamanho() {
        return tamanho;
    }
}
