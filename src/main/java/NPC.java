import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;

public class NPC {

    public enum Tipo {
        GUARDA
    }

    private final Tipo tipo;
    private final Group visual;

    private double velocidade;
    private double direcaoX;
    private double direcaoY;

    private double[][] rota;
    private int pontoAtual = 0;
    private String periodoAtual = "";

    private boolean perseguindoJogador = false;

    public NPC(Tipo tipo) {

        this.tipo = tipo;
        this.visual = criarVisual();

        velocidade = 1.2;
        direcaoX = 0;
        direcaoY = 0;
    }

    
    private Group criarVisual() {

        Group personagem = new Group();

        // =========================
        // PERNAS E BOTAS
        // =========================

        Rectangle pernaEsquerda = new Rectangle(7, 22, 7, 7);
        pernaEsquerda.setFill(Color.rgb(35, 48, 75));

        Rectangle pernaDireita = new Rectangle(16, 22, 7, 7);
        pernaDireita.setFill(Color.rgb(35, 48, 75));

        Rectangle botaEsquerda = new Rectangle(6, 27, 8, 4);
        botaEsquerda.setFill(Color.rgb(30, 30, 32));

        Rectangle botaDireita = new Rectangle(16, 27, 8, 4);
        botaDireita.setFill(Color.rgb(30, 30, 32));

        // =========================
        // BRAÇOS
        // =========================

        Rectangle bracoEsquerdo = new Rectangle(1, 12, 6, 12);
        bracoEsquerdo.setArcWidth(4);
        bracoEsquerdo.setArcHeight(4);
        bracoEsquerdo.setFill(Color.rgb(45, 70, 120));

        Rectangle bracoDireito = new Rectangle(23, 12, 6, 12);
        bracoDireito.setArcWidth(4);
        bracoDireito.setArcHeight(4);
        bracoDireito.setFill(Color.rgb(45, 70, 120));

        // =========================
        // CORPO / UNIFORME
        // =========================

        Rectangle corpo = new Rectangle(6, 9, 18, 16);
        corpo.setArcWidth(5);
        corpo.setArcHeight(5);
        corpo.setFill(Color.rgb(48, 78, 135));
        corpo.setStroke(Color.rgb(20, 35, 65));
        corpo.setStrokeWidth(1.5);

        // Gola
        Rectangle gola = new Rectangle(11, 9, 8, 4);
        gola.setFill(Color.rgb(25, 40, 70));

        // Cinto
        Rectangle cinto = new Rectangle(6, 20, 18, 3);
        cinto.setFill(Color.rgb(30, 30, 35));

        // Distintivo
        Circle distintivo = new Circle(19, 14, 2);
        distintivo.setFill(Color.GOLD);
        distintivo.setStroke(Color.rgb(120, 90, 20));

        // =========================
        // CABEÇA
        // =========================

        Circle cabeca = new Circle(15, 6, 6);
        cabeca.setFill(Color.rgb(220, 180, 145));
        cabeca.setStroke(Color.rgb(80, 55, 40));
        cabeca.setStrokeWidth(1);

        // Cabelo
        Rectangle cabelo = new Rectangle(10, 0, 10, 4);
        cabelo.setArcWidth(3);
        cabelo.setArcHeight(3);
        cabelo.setFill(Color.rgb(45, 35, 30));

        // Olhos
        Circle olhoEsquerdo = new Circle(12, 6, 0.8);
        olhoEsquerdo.setFill(Color.BLACK);

        Circle olhoDireito = new Circle(18, 6, 0.8);
        olhoDireito.setFill(Color.BLACK);

        // Boné
        Rectangle bone = new Rectangle(9, -2, 12, 4);
        bone.setArcWidth(3);
        bone.setArcHeight(3);
        bone.setFill(Color.rgb(25, 42, 80));

        Rectangle abaBone = new Rectangle(8, 1, 14, 3);
        abaBone.setArcWidth(3);
        abaBone.setArcHeight(3);
        abaBone.setFill(Color.rgb(18, 30, 60));

        // =========================
        // MONTAGEM
        // =========================

        personagem.getChildren().addAll(
            pernaEsquerda,
            pernaDireita,
            botaEsquerda,
            botaDireita,
            bracoEsquerdo,
            bracoDireito,
            corpo,
            gola,
            cinto,
            distintivo,
            cabeca,
            cabelo,
            olhoEsquerdo,
            olhoDireito,
            bone,
            abaBone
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

    public void setVelocidade(double velocidade) {
        this.velocidade = velocidade;
    }

    public void setRota(double[][] rota) {
        this.rota = rota;
        this.pontoAtual = 0;
    }

    public double[][] getRota() {
        return rota;
    }

    public int getPontoAtual() {
        return pontoAtual;
    }

    public void avancarPonto() {
        if (rota == null || rota.length == 0) {
            return;
        }

        pontoAtual = (pontoAtual + 1) % rota.length;
    }

    public String getPeriodoAtual() {
        return periodoAtual;
    }

    public void setPeriodoAtual(String periodo) {
        this.periodoAtual = periodo;
    }

    public boolean isPerseguindoJogador() {
        return perseguindoJogador;
    }

    public void setPerseguindoJogador(boolean perseguindoJogador) {
        this.perseguindoJogador = perseguindoJogador;
    }
}