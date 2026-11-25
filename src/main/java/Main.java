
import com.almasb.fxgl.app.GameApplication;
import com.almasb.fxgl.app.GameSettings;
import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.entity.Entity;

import environment.MapaPrisao;

import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;

import javafx.animation.AnimationTimer;
import java.util.Random;

import java.util.List;
import java.util.ArrayList;
import javafx.scene.shape.Rectangle;

public class Main extends GameApplication {

    private MapaPrisao mapa;
    private Jogador jogador;
    private Entity jogadorEntidade;
    private SistemaTasks sistemaTasks;
    private Inventario inventario;
    private Entity itemTeste;
    private Entity itemTeste2;
    private Entity itemTeste3;
    private Text painelTarefas;
    private Text textoVitoria;


    private final List<Entity> npcs = new ArrayList<>();
    

    private static final double VELOCIDADE = 5;
    private static final double TAMANHO_JOGADOR = 30;

    private boolean visitouSeguranca = false;
    private boolean visitouDeposito = false;
    private boolean visitouAdministracao = false;
    private boolean jogoConcluido = false;

    private final Random random = new Random();
    private AnimationTimer temporizadorNPC;

    @Override
    protected void initSettings(GameSettings settings) {
        settings.setWidth(1200);
        settings.setHeight(800);
        settings.setTitle("Prison Break 2D");
    }

    @Override
    protected void initGame() {

        sistemaTasks = new SistemaTasks();
        inventario = new Inventario();
        criarPainelTarefas();

        FXGL.getGameScene().setBackgroundColor(Color.BLACK);

        // Cria o mapa
        mapa = new MapaPrisao();
        mapa.criar();

        // Cria o personagem
        criarJogador();
        criarItemTeste();

        criarNPCs();
        movimentarNPCs();

        // Configura a câmera
        FXGL.getGameScene().getViewport()
        .bindToEntity(jogadorEntidade, 600, 400);

        FXGL.getGameScene()
                .getViewport()
                .setBounds(0, 0, 2000, 1500);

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
                .at(400, 340)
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

        if (jogoConcluido) {
            return;
        }

        double novoX = jogadorEntidade.getX() + dx;
        double novoY = jogadorEntidade.getY() + dy;

        if (!colideComParede(novoX, novoY)) {

            jogadorEntidade.setPosition(novoX, novoY);

            verificarTarefas();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }

    private boolean colideComParede(double x, double y) {
        return colideComParede(x, y, TAMANHO_JOGADOR);
    }

    private boolean colideComParede(double x, double y, double tamanho) {

        List<Rectangle> paredes = mapa.getParedes();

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

    private void criarNPCs() {

        // =========================
        // GUARDAS
        // =========================

        adicionarNPC(NPC.Tipo.GUARDA, 1000, 300);
        adicionarNPC(NPC.Tipo.GUARDA, 1500, 665);

        // =========================
        // PRISIONEIROS
        // =========================

        adicionarNPC(NPC.Tipo.PRISIONEIRO, 1300, 450);
        adicionarNPC(NPC.Tipo.PRISIONEIRO, 300, 900);
        adicionarNPC(NPC.Tipo.PRISIONEIRO, 650, 350);
    }

    private void adicionarNPC(NPC.Tipo tipo, double x, double y) {

        NPC npc = new NPC(tipo);

        Entity entidade = FXGL.entityBuilder()
                .at(x, y)
                .view(npc.getVisual())
                .buildAndAttach();

        entidade.setProperty("npc", npc);

        npcs.add(entidade);
    }



    private void movimentarNPCs() {

        temporizadorNPC = new AnimationTimer() {

            private long ultimoMovimento = 0;
            private long ultimaDirecao = 0;

            @Override
            public void handle(long agora) {

                // Troca a direção a cada 2 segundos
                if (agora - ultimaDirecao >= 2000000000L) {

                    ultimaDirecao = agora;

                    for (Entity entidade : npcs) {

                        NPC npc = (NPC) entidade.getObject("npc");

                        if (npc.getTipo() != NPC.Tipo.PRISIONEIRO) {
                            continue;
                        }

                        escolherNovaDirecao(entidade, npc);
                    }
                }

                // Controla a velocidade do movimento
                if (agora - ultimoMovimento < 16000000L) {
                    return;
                }

                ultimoMovimento = agora;

                for (Entity entidade : npcs) {

                    NPC npc = (NPC) entidade.getObject("npc");

                    if (npc.getTipo() != NPC.Tipo.PRISIONEIRO) {
                        continue;
                    }

                    double novoX = entidade.getX() + npc.getDirecaoX() * npc.getVelocidade();

                    double novoY = entidade.getY() + npc.getDirecaoY() * npc.getVelocidade();

                    // Verifica colisão com as paredes
                    if (!colideComParede(novoX, novoY, 30)) {

                        entidade.setPosition(novoX, novoY);

                    } else {

                        // Se encontrar uma parede, muda a direção
                        escolherNovaDirecao(entidade, npc);
                    }
                }
            }
        };

        temporizadorNPC.start();
    }

    private void escolherNovaDirecao(Entity entidade, NPC npc) {

        // Oito direções possíveis
        double[][] direcoes = {
                { 1, 0 },
                { -1, 0 },
                { 0, 1 },
                { 0, -1 },
                { 1, 1 },
                { 1, -1 },
                { -1, 1 },
                { -1, -1 }
        };

        // Embaralha a ordem das direções
        for (int i = direcoes.length - 1; i > 0; i--) {

            int j = random.nextInt(i + 1);

            double[] temp = direcoes[i];
            direcoes[i] = direcoes[j];
            direcoes[j] = temp;
        }

        // Procura uma direção sem colisão
        for (double[] direcao : direcoes) {

            double dx = direcao[0];
            double dy = direcao[1];

            double novoX = entidade.getX() + dx * npc.getVelocidade();
            double novoY = entidade.getY() + dy * npc.getVelocidade();

            if (!colideComParede(novoX, novoY, 30)) {

                npc.setDirecao(dx, dy);
                return;
            }
        }

        // Se nenhuma direção estiver livre, permanece parado
        npc.setDirecao(0, 0);
    }

    private void criarPainelTarefas() {

        painelTarefas = new Text();

        painelTarefas.setX(30);
        painelTarefas.setY(65);

        painelTarefas.setFill(Color.WHITE);

        painelTarefas.setStyle(
                "-fx-font-size: 14px;"
        );

        FXGL.getGameScene().addUINode(painelTarefas);

        atualizarPainelTarefas();
    }

    private void atualizarPainelTarefas() {

        StringBuilder texto = new StringBuilder();

        texto.append("=== MISSÕES ===\n\n");

        for (Task tarefa : sistemaTasks.getTarefas()) {

            texto.append(tarefa.getTitulo());
            texto.append(" - ");
            texto.append(tarefa.getEstado());
            texto.append("\n");
        }

        painelTarefas.setText(texto.toString());
    }


    private void verificarTarefas() {

        double x = jogadorEntidade.getX();
        double y = jogadorEntidade.getY();

        // =================================
        // MISSÃO 1 - CONHECER A OFICINA
        // =================================

        boolean entrouNaOficina =
                x + TAMANHO_JOGADOR > 440 &&
                x < 780 &&
                y + TAMANHO_JOGADOR > 760 &&
                y < 1000;

        Task oficina = sistemaTasks.buscarTarefa("conhecer_oficina");

        if (entrouNaOficina &&
                oficina.getEstado() == Task.Estado.DISPONIVEL) {

            sistemaTasks.iniciarTarefa("conhecer_oficina");
            sistemaTasks.concluirTarefa("conhecer_oficina");

            atualizarPainelTarefas();

            System.out.println("Missão concluída: Conhecer a oficina!");
        }

        // =================================
        // MISSÃO 2 - INVESTIGAR A PRISÃO
        // =================================

        boolean entrouNaSeguranca =
                x + TAMANHO_JOGADOR > 1410 &&
                x < 1860 &&
                y + TAMANHO_JOGADOR > 30 &&
                y < 250;

        boolean entrouNoDeposito =
                x + TAMANHO_JOGADOR > 1140 &&
                x < 1560 &&
                y + TAMANHO_JOGADOR > 760 &&
                y < 1000;

        boolean entrouNaAdministracao =
                x + TAMANHO_JOGADOR > 1600 &&
                x < 1900 &&
                y + TAMANHO_JOGADOR > 1030 &&
                y < 1170;

        if (entrouNaSeguranca && !visitouSeguranca) {
            visitouSeguranca = true;
            System.out.println("Ambiente descoberto: Segurança!");
        }

        if (entrouNoDeposito && !visitouDeposito) {
            visitouDeposito = true;
            System.out.println("Ambiente descoberto: Depósito!");
        }

        if (entrouNaAdministracao && !visitouAdministracao) {
            visitouAdministracao = true;
            System.out.println("Ambiente descoberto: Administração!");
        }

        Task investigacao = sistemaTasks.buscarTarefa("investigar_prisao");

        if (investigacao.getEstado() == Task.Estado.DISPONIVEL &&
                (visitouSeguranca || visitouDeposito || visitouAdministracao)) {

            sistemaTasks.iniciarTarefa("investigar_prisao");
        }

        if (investigacao.getEstado() == Task.Estado.EM_ANDAMENTO &&
                visitouSeguranca &&
                visitouDeposito &&
                visitouAdministracao) {

            sistemaTasks.concluirTarefa("investigar_prisao");

            atualizarPainelTarefas();

            System.out.println("Missão concluída: Investigar a prisão!");
        }

        // Verifica se o jogador coletou o item
        verificarColeta(itemTeste, "fragmento_01");
        verificarColeta(itemTeste2, "fragmento_02");
        verificarColeta(itemTeste3, "fragmento_03");

        // Verifica se os três fragmentos foram encontrados
        Task preparacao = sistemaTasks.buscarTarefa("preparar_fuga");

        if (preparacao.getEstado() == Task.Estado.DISPONIVEL
                && inventario.quantidadeItens() > 0) {

            sistemaTasks.iniciarTarefa("preparar_fuga");
        }

        if (preparacao.getEstado() == Task.Estado.EM_ANDAMENTO
                && inventario.quantidadeItens() >= 3) {

            sistemaTasks.concluirTarefa("preparar_fuga");

            atualizarPainelTarefas();

            System.out.println("Missão concluída: Preparar a fuga!");
        }

        // Verifica se o jogador chegou à portaria
        boolean chegouNaPortaria =
                jogadorEntidade.getX() + TAMANHO_JOGADOR / 2 > 1270 &&
                jogadorEntidade.getX() + TAMANHO_JOGADOR / 2 < 1430 &&
                jogadorEntidade.getY() + TAMANHO_JOGADOR / 2 > 1070 &&
                jogadorEntidade.getY() + TAMANHO_JOGADOR / 2 < 1130;

        Task fuga = sistemaTasks.buscarTarefa("escapar");

        if (chegouNaPortaria &&
                fuga.getEstado() == Task.Estado.DISPONIVEL) {

            sistemaTasks.iniciarTarefa("escapar");
            sistemaTasks.concluirTarefa("escapar");

            jogoConcluido = true;
            criarTelaVitoria();
            atualizarPainelTarefas();
            System.out.println("PARABÉNS! VOCÊ CONCLUIU A FUGA!");
        }
    }

    private void criarItemTeste() {

        itemTeste = criarItemVisual(500, 850);
        itemTeste2 = criarItemVisual(950, 850);
        itemTeste3 = criarItemVisual(1250, 450);
    }

    private Entity criarItemVisual(double x, double y) {

        Rectangle visual = new Rectangle(20, 20);
        visual.setFill(Color.GOLD);

        return FXGL.entityBuilder()
                .at(x, y)
                .view(visual)
                .buildAndAttach();
    }

    private void verificarColeta(Entity item, String id) {

        if (item == null || !item.isActive()) {
            return;
        }

        double xJogador = jogadorEntidade.getX();
        double yJogador = jogadorEntidade.getY();

        double xItem = item.getX();
        double yItem = item.getY();

        boolean encostouNoItem =
                xJogador + TAMANHO_JOGADOR > xItem &&
                xJogador < xItem + 20 &&
                yJogador + TAMANHO_JOGADOR > yItem &&
                yJogador < yItem + 20;

        if (encostouNoItem) {

            Item novoItem = new Item(
                    id,
                    "Fragmento de informação",
                    "Um fragmento encontrado na prisão."
            );

            inventario.adicionarItem(novoItem);

            item.removeFromWorld();

            System.out.println(
                    "Total de itens: " + inventario.quantidadeItens()
            );
        }
    }

    private void criarTelaVitoria() {

        Rectangle fundo = new Rectangle(1200, 800);
        fundo.setFill(Color.rgb(0, 0, 0, 0.85));

        Text titulo = new Text("FUGA CONCLUÍDA!");
        titulo.setFill(Color.GOLD);
        titulo.setStyle("-fx-font-size: 42px; -fx-font-weight: bold;");

        Text mensagem = new Text(
                "Você conseguiu escapar da prisão!\n\n"
                + "Todas as missões foram concluídas."
        );
        mensagem.setFill(Color.WHITE);
        mensagem.setStyle("-fx-font-size: 22px;");

        textoVitoria = titulo;

        FXGL.addUINode(fundo, 0, 0);
        FXGL.addUINode(titulo, 390, 330);
        FXGL.addUINode(mensagem, 365, 400);
    }

}
