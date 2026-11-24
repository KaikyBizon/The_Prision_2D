
import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;

public class NPC {

    public enum Tipo {
        GUARDA,
        PRISIONEIRO
    }

    private final Tipo tipo;
    private final Group visual;

    private double velocidade;
    private double direcaoX;
    private double direcaoY;

    public NPC(Tipo tipo) {

        this.tipo = tipo;
        this.visual = criarVisual();

        if (tipo == Tipo.PRISIONEIRO) {
            velocidade = 1.2;
        } else {
            velocidade = 0;
        }
    }

    private Group criarVisual() {

        Group personagem = new Group();

        Color uniforme;

        if (tipo == Tipo.GUARDA) {
            uniforme = Color.rgb(55, 85, 145);
        } else {
            uniforme = Color.rgb(225, 125, 45);
        }

        Rectangle corpo = new Rectangle(5, 9, 20, 17);
        corpo.setFill(uniforme);
        corpo.setStroke(Color.rgb(40, 40, 40));
        corpo.setStrokeWidth(1.5);

        Circle cabeca = new Circle(15, 6, 6);
        cabeca.setFill(Color.rgb(220, 180, 145));
        cabeca.setStroke(Color.rgb(70, 55, 45));

        Rectangle detalhe = new Rectangle(13, 12, 4, 9);
        detalhe.setFill(Color.rgb(235, 235, 225));

        personagem.getChildren().addAll(
                corpo,
                cabeca,
                detalhe
        );

        return personagem;
    }

    public Group getVisual() {
        return visual;
    }

    public Tipo getTipo() {
        return tipo;
    }

    public double getVelocidade() {
        return velocidade;
    }

    public double getDirecaoX() {
        return direcaoX;
    }

    public double getDirecaoY() {
        return direcaoY;
    }

    public void setDirecao(double x, double y) {
        direcaoX = x;
        direcaoY = y;
    }
}
