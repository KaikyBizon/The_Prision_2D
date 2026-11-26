
import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.entity.Entity;

import environment.MapaPrisao;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javafx.animation.AnimationTimer;
import javafx.scene.shape.Rectangle;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;

public class GerenciadorNPCs {

    // NPCs
    private final List<Entity> npcs = new ArrayList<>();

    // Dependências
    private final MapaPrisao mapa;
    private final SistemaRotina sistemaRotina;
    private final Entity jogadorEntidade;

    // Temporizador
    private AnimationTimer temporizadorNPC;

    private final List<Polygon> conesVisao = new ArrayList<>();
    private final Runnable acaoCaptura;

    private boolean ativo = true;


    // =====================================================
    // CONSTRUTOR
    // =====================================================

    public GerenciadorNPCs(MapaPrisao mapa, SistemaRotina sistemaRotina, Entity jogadorEntidade, Runnable acaoCaptura) {

        this.mapa = mapa;
        this.sistemaRotina = sistemaRotina;
        this.jogadorEntidade = jogadorEntidade;
        this.acaoCaptura = acaoCaptura;
    }


    // =====================================================
    // CRIAÇÃO DOS NPCs
    // =====================================================

    public void criarNPCs() {

        // GUARDA 1 - PATRULHA SUPERIOR
        adicionarNPC(NPC.Tipo.GUARDA, 850, 300);

        NPC guarda1 = (NPC) npcs.get(0).getObject("npc");

        guarda1.setVelocidade(1.2);

        guarda1.setRota(new double[][] {
            {850, 300},
            {1100, 300},
            {1400, 300},
            {1750, 300}
        });

        // GUARDA 2 - PATRULHA INFERIOR
        adicionarNPC(NPC.Tipo.GUARDA, 300, 665);

        NPC guarda2 = (NPC) npcs.get(1).getObject("npc");

        guarda2.setVelocidade(1.5);

        guarda2.setRota(new double[][] {
            {300, 665},
            {700, 665},
            {1100, 665},
            {1500, 665},
            {1800, 665}
        });
    }


    private void adicionarNPC(NPC.Tipo tipo, double x, double y) {

        NPC npc = new NPC(tipo);

        Entity entidade = FXGL.entityBuilder()
                .at(x, y)
                .view(npc.getVisual())
                .buildAndAttach();

        entidade.setProperty("npc", npc);

        npcs.add(entidade);

        Polygon cone = criarConeVisao();

        conesVisao.add(cone);

        FXGL.entityBuilder().view(cone).buildAndAttach();
    }


    // =====================================================
    // ACESSO AOS NPCs
    // =====================================================

    public List<Entity> getNPCs() {
        return Collections.unmodifiableList(npcs);
    }


    // =====================================================
    // COLISÕES
    // =====================================================

    private boolean colideComParede(double x, double y, double tamanho) {

        for (Rectangle parede : mapa.getParedes()) {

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


    // =====================================================
    // MOVIMENTAÇÃO
    // =====================================================

    public void movimentarNPCs() {

        temporizadorNPC = new AnimationTimer() {

            private long ultimoMovimento = 0;

            @Override
            public void handle(long agora) {

                if (!ativo) return;

                if (agora - ultimoMovimento < 16000000L) {
                    return;
                }

                ultimoMovimento = agora;

                for (Entity entidade : npcs) {

                    NPC npc = (NPC) entidade.getObject("npc");

                    if (npc.isPerseguindoJogador()) {
                        perseguirJogador(entidade, npc);
                        continue;
                    }

                    double[][] rota = npc.getRota();

                    if (rota == null || rota.length == 0) {
                        continue;
                    }

                    int indice = npc.getPontoAtual();

                    double destinoX = rota[indice][0];
                    double destinoY = rota[indice][1];

                    double dx = destinoX - entidade.getX();
                    double dy = destinoY - entidade.getY();

                    double distancia = Math.sqrt(dx * dx + dy * dy);

                    if (distancia < 5) {
                        npc.avancarPonto();
                        continue;
                    }

                    double direcaoX = dx / distancia;
                    double direcaoY = dy / distancia;

                    npc.setDirecao(direcaoX, direcaoY);

                    double novoX = entidade.getX()
                            + direcaoX * npc.getVelocidade();

                    double novoY = entidade.getY()
                            + direcaoY * npc.getVelocidade();

                    if (!colideComParede(novoX, novoY, 30)) {
                        entidade.setPosition(novoX, novoY);
                    } else {
                        npc.avancarPonto();
                    }
                }

                verificarVisaoGuardas();
                atualizarConesVisao();
            }
        };

        temporizadorNPC.start();
    }


    private Polygon criarConeVisao() {

        Polygon cone = new Polygon();

        cone.setFill(Color.rgb(255, 220, 50, 0.20));
        cone.setStroke(Color.rgb(255, 220, 50, 0.35));
        cone.setStrokeWidth(1);

        cone.setMouseTransparent(true);

        return cone;
    }


    private void atualizarConesVisao() {

        for (int i = 0; i < npcs.size(); i++) {

            Entity entidade = npcs.get(i);
            NPC guarda = (NPC) entidade.getObject("npc");

            Polygon cone = conesVisao.get(i);

            double centroX = entidade.getX() + 15;
            double centroY = entidade.getY() + 15;

            double direcaoX = guarda.getDirecaoX();
            double direcaoY = guarda.getDirecaoY();

            if (direcaoX == 0 && direcaoY == 0) {
                direcaoX = 1;
            }

            double angulo = Math.atan2(direcaoY, direcaoX);

            double alcance = 180;
            int segmentos = 30;

            List<Double> pontos = new ArrayList<>();

            pontos.add(centroX);
            pontos.add(centroY);

            for (int j = 0; j <= segmentos; j++) {

                double anguloAtual =
                        angulo - Math.PI / 8
                        + (Math.PI / 4) * j / segmentos;

                double x = centroX
                        + Math.cos(anguloAtual) * alcance;

                double y = centroY
                        + Math.sin(anguloAtual) * alcance;

                pontos.add(x);
                pontos.add(y);
            }

            cone.getPoints().setAll(pontos);
        }
    }


    private boolean existeParedeEntre(double x1, double y1, double x2, double y2) {

        int passos = 20;

        for (int i = 1; i < passos; i++) {

            double proporcao = (double) i / passos;

            double x = x1 + (x2 - x1) * proporcao;
            double y = y1 + (y2 - y1) * proporcao;

            for (Rectangle parede : mapa.getParedes()) {

                if (parede.getBoundsInParent().contains(x, y)) {
                    return true;
                }
            }
        }

        return false;
    }


    private boolean guardaVeJogador(Entity guardaEntidade, NPC guarda) {

        double centroGuardaX = guardaEntidade.getX() + 15;
        double centroGuardaY = guardaEntidade.getY() + 15;

        double centroJogadorX = jogadorEntidade.getX() + 15;
        double centroJogadorY = jogadorEntidade.getY() + 15;

        double dx = centroJogadorX - centroGuardaX;
        double dy = centroJogadorY - centroGuardaY;

        double distancia = Math.sqrt(dx * dx + dy * dy);

        // Verifica o alcance da visão
        if (distancia > 150 || distancia == 0) {
            return false;
        }

        // Verifica se o jogador está à frente do guarda
        double produtoEscalar =
                guarda.getDirecaoX() * dx +
                guarda.getDirecaoY() * dy;

        double cosAngulo = produtoEscalar / distancia;

        if (cosAngulo < Math.cos(Math.PI / 8)) {
            return false;
        }

        // Verifica se existe uma parede entre os dois
        if (existeParedeEntre(
                centroGuardaX, centroGuardaY,
                centroJogadorX, centroJogadorY)) {
            return false;
        }

        return true;
    }


    public void verificarVisaoGuardas() {

        for (Entity entidade : npcs) {

            NPC guarda = (NPC) entidade.getObject("npc");

            boolean viuJogador = guardaVeJogador(entidade, guarda);

            guarda.setPerseguindoJogador(viuJogador);
        }
    }
    
    
    private void perseguirJogador(Entity entidade, NPC guarda) {

        double dx = jogadorEntidade.getX() - entidade.getX();
        double dy = jogadorEntidade.getY() - entidade.getY();

        double distancia = Math.sqrt(dx * dx + dy * dy);

        if (guardaAlcancouJogador(entidade)) {
            capturarJogador();
            return;
        }

        if (distancia < 1) {
            return;
        }

        double direcaoX = dx / distancia;
        double direcaoY = dy / distancia;

        guarda.setDirecao(direcaoX, direcaoY);

        double velocidade = 2.0;

        double novoX = entidade.getX() + direcaoX * velocidade;
        double novoY = entidade.getY() + direcaoY * velocidade;

        if (!colideComParede(novoX, novoY, 30)) {
            entidade.setPosition(novoX, novoY);
        }
    }


    private boolean guardaAlcancouJogador(Entity guarda) {

        double dx = guarda.getX() - jogadorEntidade.getX();
        double dy = guarda.getY() - jogadorEntidade.getY();

        double distancia = Math.sqrt(dx * dx + dy * dy);

        return distancia < 30;
    }

    private void capturarJogador() {
        acaoCaptura.run();
    }

    public void atualizarRotinaGuardas() {

        for (int i = 0; i < npcs.size(); i++) {

            Entity entidade = npcs.get(i);
            NPC npc = (NPC) entidade.getObject("npc");

            String novoPeriodo;

            if (sistemaRotina.estaNoIntervalo(7, 0, 19, 0)) {

                novoPeriodo = "DIA";

            } else if (sistemaRotina.estaNoIntervalo(19, 0, 22, 0)) {

                novoPeriodo = "ENTARDECER";

            } else {

                novoPeriodo = "NOITE";
            }

            // Só altera a rota quando o período mudar
            if (novoPeriodo.equals(npc.getPeriodoAtual())) {
                continue;
            }

            npc.setPeriodoAtual(novoPeriodo);

            double xAtual = entidade.getX();
            double yAtual = entidade.getY();

            if (i == 0) {

                // GUARDA 1 - REGIÃO SUPERIOR

                if (novoPeriodo.equals("DIA")) {

                    npc.setVelocidade(1.2);

                    npc.setRota(new double[][] {
                        {xAtual, yAtual},
                        {850, 300},
                        {1100, 300},
                        {1400, 300},
                        {1750, 300}
                    });

                } else if (novoPeriodo.equals("ENTARDECER")) {

                    npc.setVelocidade(1.0);

                    npc.setRota(new double[][] {
                        {xAtual, yAtual},
                        {1000, 300},
                        {1400, 300},
                        {1750, 300}
                    });

                } else {

                    npc.setVelocidade(0.7);

                    npc.setRota(new double[][] {
                        {xAtual, yAtual},
                        {1700, 300},
                        {1750, 300}
                    });
                }

            } else {

                // GUARDA 2 - REGIÃO INFERIOR

                if (novoPeriodo.equals("DIA")) {

                    npc.setVelocidade(1.5);

                    npc.setRota(new double[][] {
                        {xAtual, yAtual},
                        {300, 665},
                        {700, 665},
                        {1100, 665},
                        {1500, 665},
                        {1800, 665}
                    });

                } else if (novoPeriodo.equals("ENTARDECER")) {

                    npc.setVelocidade(1.0);

                    npc.setRota(new double[][] {
                        {xAtual, yAtual},
                        {700, 665},
                        {1100, 665},
                        {1500, 665}
                    });

                } else {

                    npc.setVelocidade(0.7);

                    npc.setRota(new double[][] {
                        {xAtual, yAtual},
                        {1450, 665},
                        {1500, 665}
                    });
                }
            }

            System.out.println(
                "Guarda " + (i + 1) + " mudou para: " + novoPeriodo
            );
        }
    }

    public void reiniciarPerseguicao() {
        for (Entity entidade : npcs) {
            NPC npc = (NPC) entidade.getObject("npc");
            npc.setPerseguindoJogador(false);
        }
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

}