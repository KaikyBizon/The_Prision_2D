
import com.almasb.fxgl.app.GameApplication;
import com.almasb.fxgl.app.GameSettings;
import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.entity.Entity;

import environment.MapaPrisao;

import javafx.animation.AnimationTimer;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import java.util.List;

public class Main extends GameApplication {

    // =====================================================
    // ATRIBUTOS E CONFIGURAÇÕES
    // =====================================================

    // Objetos principais
    private MapaPrisao mapa;
    private Jogador jogador;
    private Entity jogadorEntidade;

    // Sistemas do jogo
    private SistemaTasks sistemaTasks;
    private SistemaRotina sistemaRotina;
    private Inventario inventario;

    private GerenciadorHUD gerenciadorHUD;
    private GerenciadorItens gerenciadorItens;

    private GerenciadorNPCs gerenciadorNPCs;

    // Constantes
    private static final double VELOCIDADE = 5;
    private static final double TAMANHO_JOGADOR = 30;

    // Estados do jogo
    private boolean jogadorCapturado = false;
    private boolean jogoConcluido = false;


    // =====================================================
    // INICIALIZAÇÃO DO JOGO
    // =====================================================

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
        sistemaRotina = new SistemaRotina();

        gerenciadorHUD = new GerenciadorHUD(sistemaTasks, inventario);

        gerenciadorItens = new GerenciadorItens(inventario);

        FXGL.getGameScene().setBackgroundColor(Color.BLACK);

        // Cria primeiro o mapa
        mapa = new MapaPrisao();
        mapa.criar();

        // Cria os itens depois do mapa
        gerenciadorItens.criarItens();

        // Cria a interface
        gerenciadorHUD.criarPainelTarefas();
        gerenciadorHUD.criarPainelHorario();

        // Inicializa o relógio
        atualizarHorario();

        // Cria o personagem
        criarJogador();

        gerenciadorNPCs = new GerenciadorNPCs(mapa, sistemaRotina, jogadorEntidade, this::capturarJogador);
        gerenciadorNPCs.criarNPCs();
        gerenciadorNPCs.movimentarNPCs();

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

    public static void main(String[] args) {
        launch(args);
    }


    // =====================================================
    // JOGADOR E MOVIMENTAÇÃO
    // =====================================================

    private void criarJogador() {

        jogador = new Jogador(600, 400, 30);

        jogadorEntidade = FXGL.entityBuilder()
                .at(400, 340)
                .view(jogador.getVisual())
                .buildAndAttach();

        System.out.println("Jogador criado: "
                + jogadorEntidade.getPosition());
    }

    private void mover(double dx, double dy) {

        if (jogadorCapturado || jogoConcluido) {
            return;
        }

        double novoX = jogadorEntidade.getX() + dx;
        double novoY = jogadorEntidade.getY() + dy;

        if (!colideComParede(novoX, novoY)) {

            jogadorEntidade.setPosition(novoX, novoY);

            verificarTarefas();
        }
    }


    // =====================================================
    // MAPA E COLISÕES
    // =====================================================

    private boolean colideComParede(double x, double y) {
        return colideComParede(x, y, TAMANHO_JOGADOR);
    }

    private boolean colideComParede(double x, double y, double tamanho) {
        return mapa.colideComParede(x, y, tamanho);
    }

    private void atualizarHorario() {

        AnimationTimer temporizadorHorario = new AnimationTimer() {
            private long ultimoTempo = 0;

            @Override
            public void handle(long agora) {

                if (ultimoTempo == 0) {
                    ultimoTempo = agora;
                    return;
                }

                double tempoReal =
                        (agora - ultimoTempo) / 1_000_000_000.0;

                ultimoTempo = agora;

                if (!jogoConcluido) {

                    double minutosJogo = sistemaRotina.atualizar(tempoReal);

                    gerenciadorHUD.atualizarHorario(sistemaRotina.getHorarioFormatado());

                    atualizarProgressoMissoes(minutosJogo);
                    gerenciadorNPCs.atualizarRotinaGuardas();
                }
            }
        };

        temporizadorHorario.start();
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

        FXGL.addUINode(fundo, 0, 0);
        FXGL.addUINode(titulo, 390, 330);
        FXGL.addUINode(mensagem, 365, 400);
    }

    private void criarTelaCaptura() {

        Rectangle fundo = new Rectangle(1200, 800);
        fundo.setFill(Color.rgb(0, 0, 0, 0.80));

        Text titulo = new Text("VOCÊ FOI CAPTURADO!");
        titulo.setFill(Color.WHITE);
        titulo.setStyle("-fx-font-size: 38px; -fx-font-weight: bold;");
        titulo.setX(350);
        titulo.setY(300);

        Text mensagem = new Text(
                "Você foi levado de volta à sua cela e perdeu seu progresso."
        );
        mensagem.setFill(Color.WHITE);
        mensagem.setStyle("-fx-font-size: 18px;");
        mensagem.setX(250);
        mensagem.setY(360);

        javafx.scene.control.Button botao =
                new javafx.scene.control.Button("CONTINUAR");

        botao.setLayoutX(520);
        botao.setLayoutY(420);
        botao.setPrefWidth(160);
        botao.setPrefHeight(45);

        botao.setOnAction(event -> {

            FXGL.getGameScene().removeUINode(fundo);
            FXGL.getGameScene().removeUINode(titulo);
            FXGL.getGameScene().removeUINode(mensagem);
            FXGL.getGameScene().removeUINode(botao);

            jogadorCapturado = false;
        });

        FXGL.getGameScene().addUINode(fundo);
        FXGL.getGameScene().addUINode(titulo);
        FXGL.getGameScene().addUINode(mensagem);
        FXGL.getGameScene().addUINode(botao);
    }

    private void verificarTarefas() {
        gerenciadorItens.verificarColetas(jogadorEntidade);
    }


    // =====================================================
    // MISSÕES E ROTINA DO JOGO
    // =====================================================

    private boolean estaNoLocal(String local) {

        double centroX =
                jogadorEntidade.getX() + TAMANHO_JOGADOR / 2;

        double centroY =
                jogadorEntidade.getY() + TAMANHO_JOGADOR / 2;

        switch (local) {

            case "oficina":
                return centroX >= 440 && centroX <= 780
                        && centroY >= 760 && centroY <= 1000;

            case "seguranca":
                return centroX >= 1410 && centroX <= 1860
                        && centroY >= 30 && centroY <= 250;

            case "deposito":
                return centroX >= 1140 && centroX <= 1560
                        && centroY >= 760 && centroY <= 1000;

            case "administracao":
                return centroX >= 1600 && centroX <= 1900
                        && centroY >= 1030 && centroY <= 1170;

            case "portaria":
                return centroX >= 1140 && centroX <= 1560
                        && centroY >= 1030 && centroY <= 1170;

            default:
                return false;
        }
    }

    private void atualizarProgressoMissoes(double minutosJogo) {

        if (jogoConcluido) {
            return;
        }

        Task tarefa = sistemaTasks.getProximaTarefa();

        if (tarefa == null) {
            return;
        }

        // A preparação exige os três fragmentos
        if (tarefa.getId().equals("preparar_fuga")
                && inventario.quantidadeItens() < 3) {

            if (tarefa.getEstado() == Task.Estado.EM_ANDAMENTO) {
                tarefa.pausar();
                gerenciadorHUD.atualizarPainelTarefas();
            }

            return;
        }

        // Verifica se o jogador está no ambiente da missão
        boolean estaNoAmbiente = estaNoLocal(tarefa.getLocal());

        if (!estaNoAmbiente) {

            if (tarefa.getEstado() == Task.Estado.EM_ANDAMENTO) {

                tarefa.pausar();

                gerenciadorHUD.atualizarPainelTarefas();

                System.out.println("Atividade pausada.");
            }

            return;
        }

        // Missão final
        if (tarefa.getId().equals("escapar")) {

            sistemaTasks.iniciarTarefa("escapar");
            sistemaTasks.concluirTarefa("escapar");

            gerenciadorNPCs.setAtivo(false);
            jogoConcluido = true;

            gerenciadorHUD.atualizarPainelTarefas();
            criarTelaVitoria();

            System.out.println("PARABÉNS! VOCÊ CONCLUIU A FUGA!");

            return;
        }

        // Inicia a atividade
        if (tarefa.getEstado() == Task.Estado.DISPONIVEL) {

            sistemaTasks.iniciarTarefa(tarefa.getId());

            System.out.println(
                    "Atividade iniciada: " + tarefa.getTitulo()
            );
        }

        // Atualiza o tempo de execução
        if (tarefa.getEstado() == Task.Estado.EM_ANDAMENTO) {

            sistemaTasks.atualizarProgresso(
                    tarefa.getId(),
                    minutosJogo
            );

            gerenciadorHUD.atualizarPainelTarefas();

            if (tarefa.getEstado() == Task.Estado.CONCLUIDA) {

                System.out.println(
                        "Missão concluída: " + tarefa.getTitulo()
                );
            }
        }
    }

    private void capturarJogador() {

        gerenciadorNPCs.setAtivo(false);

        System.out.println("JOGADOR CAPTURADO!");

        // Retorna o jogador para a cela
        jogadorEntidade.setPosition(400, 340);

        // Reinicia as missões
        sistemaTasks.reiniciar();

        // Limpa o inventário
        inventario.limpar();

        // Recoloca os três itens no mapa
        gerenciadorItens.reiniciarItens();

        // Atualiza o painel de missões
        gerenciadorHUD.atualizarPainelTarefas();

        gerenciadorNPCs.reiniciarPerseguicao();

        jogadorCapturado = true;
        criarTelaCaptura();
    }

}