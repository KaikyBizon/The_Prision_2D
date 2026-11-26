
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

import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.Group;
import javafx.scene.shape.Circle;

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
    private SistemaRotina sistemaRotina;
    private Text painelHorario;
    private Rectangle fundoPainelTarefas;
    private Rectangle fundoPainelHorario;
    private Text textoVitoria;


    private final List<Entity> npcs = new ArrayList<>();
    

    private static final double VELOCIDADE = 5;
    private static final double TAMANHO_JOGADOR = 30;

    private boolean jogadorAvistado = false;
    private boolean jogadorCapturado = false;
    private boolean jogoConcluido = false;

    private AnimationTimer temporizadorNPC;

    private final List< javafx.scene.shape.Polygon > conesVisao = new ArrayList<>();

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

        criarPainelTarefas();
        criarPainelHorario();
        atualizarHorario();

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



    private void movimentarNPCs() {

        temporizadorNPC = new AnimationTimer() {

            private long ultimoMovimento = 0;

            @Override
            public void handle(long agora) {

                if (jogadorCapturado || jogoConcluido) {
                    return;
                }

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

                    // Pega o próximo ponto da rota
                    int indice = npc.getPontoAtual();

                    double destinoX = rota[indice][0];
                    double destinoY = rota[indice][1];

                    double dx = destinoX - entidade.getX();
                    double dy = destinoY - entidade.getY();

                    double distancia = Math.sqrt(dx * dx + dy * dy);

                    // Chegou ao destino
                    if (distancia < 5) {

                        npc.avancarPonto();
                        continue;
                    }

                    // Normaliza a direção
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

                        // Se houver colisão, avança para o próximo ponto
                        npc.avancarPonto();
                    }
                }
                verificarVisaoGuardas();
                atualizarConesVisao();
            }
        };

        temporizadorNPC.start();
    }

    private void criarPainelTarefas() {

        fundoPainelTarefas = new Rectangle(350, 250);
        fundoPainelTarefas.setFill(Color.rgb(15, 22, 32, 0.90));
        fundoPainelTarefas.setStroke(Color.rgb(100, 120, 145, 0.8));
        fundoPainelTarefas.setStrokeWidth(1.5);

        painelTarefas = new Text();

        painelTarefas.setX(45);
        painelTarefas.setY(85);

        painelTarefas.setFill(Color.WHITE);

        painelTarefas.setStyle(
            "-fx-font-size: 12px; " +
            "-fx-font-family: 'Consolas';"
        );

        FXGL.addUINode(fundoPainelTarefas, 25, 45);
        FXGL.addUINode(painelTarefas);

        atualizarPainelTarefas();
    }


    private void atualizarPainelTarefas() {

        String texto = "=== MISSÕES ===\n\n";

        for (Task tarefa : sistemaTasks.getTarefas()) {

            texto += tarefa.getTitulo();

            texto += " - " + tarefa.getEstado();

            if (tarefa.getTempoNecessario() > 0) {

                texto += String.format(
                        " (%.1f/%.0f min)",
                        tarefa.getTempoAcumulado(),
                        tarefa.getTempoNecessario()
                );
            }

            texto += "\n\n";
        }

        texto += "FRAGMENTOS: "
                + inventario.quantidadeItens()
                + "/3";

        painelTarefas.setText(texto);
    }



    private void verificarTarefas() {

        verificarColeta(
            itemTeste,
            "fragmento_01",
            "Peça metálica",
            "Uma pequena peça metálica encontrada na oficina."
        );

        verificarColeta(
            itemTeste2,
            "fragmento_02",
            "Bilhete dobrado",
            "Um bilhete encontrado entre as roupas da lavanderia."
        );

        verificarColeta(
            itemTeste3,
            "fragmento_03",
            "Componente eletrônico",
            "Um componente encontrado no depósito."
        );
    }

    private void criarItemTeste() {

        // Peça metálica na oficina
        itemTeste = criarItemVisual(500, 850, "metal");

        // Bilhete escondido na lavanderia
        itemTeste2 = criarItemVisual(950, 850, "bilhete");

        // Componente eletrônico no depósito
        itemTeste3 = criarItemVisual(1250, 850, "eletronico");
    }


    private Entity criarItemVisual(double x, double y, String tipo) {

        Group visual = new Group();

        switch (tipo) {

            case "metal":

                // Peça metálica
                Rectangle placa = new Rectangle(1, 4, 18, 12);
                placa.setFill(Color.rgb(115, 125, 135));
                placa.setStroke(Color.rgb(45, 50, 55));
                placa.setStrokeWidth(1.5);

                Circle furo1 = new Circle(4, 7, 1.5);
                furo1.setFill(Color.BLACK);

                Circle furo2 = new Circle(16, 13, 1.5);
                furo2.setFill(Color.BLACK);

                visual.getChildren().addAll(
                    placa, furo1, furo2
                );

                break;

            case "bilhete":

                // Papel dobrado
                Rectangle papel = new Rectangle(3, 1, 14, 18);
                papel.setFill(Color.rgb(235, 225, 185));
                papel.setStroke(Color.rgb(120, 105, 75));
                papel.setStrokeWidth(1);

                Rectangle linha1 = new Rectangle(6, 6, 8, 1);
                linha1.setFill(Color.rgb(100, 90, 70));

                Rectangle linha2 = new Rectangle(6, 10, 7, 1);
                linha2.setFill(Color.rgb(100, 90, 70));

                Rectangle linha3 = new Rectangle(6, 14, 5, 1);
                linha3.setFill(Color.rgb(100, 90, 70));

                visual.getChildren().addAll(
                    papel, linha1, linha2, linha3
                );

                break;

            case "eletronico":

                // Pequena placa eletrônica
                Rectangle placaEletronica =
                    new Rectangle(1, 3, 18, 14);

                placaEletronica.setFill(
                    Color.rgb(45, 110, 75)
                );

                placaEletronica.setStroke(
                    Color.rgb(20, 55, 40)
                );

                placaEletronica.setStrokeWidth(1.5);

                Rectangle chip = new Rectangle(6, 6, 8, 7);
                chip.setFill(Color.rgb(35, 40, 45));

                Circle contato1 = new Circle(4, 6, 1);
                Circle contato2 = new Circle(16, 6, 1);
                Circle contato3 = new Circle(4, 14, 1);
                Circle contato4 = new Circle(16, 14, 1);

                contato1.setFill(Color.GOLD);
                contato2.setFill(Color.GOLD);
                contato3.setFill(Color.GOLD);
                contato4.setFill(Color.GOLD);

                visual.getChildren().addAll(
                    placaEletronica,
                    chip,
                    contato1,
                    contato2,
                    contato3,
                    contato4
                );

                break;
        }

        return FXGL.entityBuilder()
                .at(x, y)
                .view(visual)
                .buildAndAttach();
    }


    private void verificarColeta(Entity item, String id, String nome, String descricao) {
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
                nome,
                descricao
            );

            inventario.adicionarItem(novoItem);

            item.removeFromWorld();

            System.out.println("Item coletado: " + nome);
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

    private void criarPainelHorario() {

        fundoPainelHorario = new Rectangle(170, 65);

        fundoPainelHorario.setFill(
            Color.rgb(15, 22, 32, 0.90)
        );

        fundoPainelHorario.setStroke(
            Color.rgb(100, 120, 145, 0.8)
        );

        fundoPainelHorario.setStrokeWidth(1.5);

        painelHorario = new Text("HORÁRIO: 07:00");

        painelHorario.setFill(Color.rgb(255, 220, 90));

        painelHorario.setStyle(
            "-fx-font-size: 18px; " +
            "-fx-font-weight: bold; " +
            "-fx-font-family: 'Consolas';"
        );

        FXGL.addUINode(fundoPainelHorario, 975, 25);
        FXGL.addUINode(painelHorario, 985, 65);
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

                    double minutosJogo =
                            sistemaRotina.atualizar(tempoReal);

                    painelHorario.setText(
                            "HORÁRIO: "
                            + sistemaRotina.getHorarioFormatado()
                    );

                    atualizarProgressoMissoes(minutosJogo);
                    atualizarRotinaGuardas();
                }
            }
        };

        temporizadorHorario.start();
    }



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
                atualizarPainelTarefas();
            }

            return;
        }

        // Verifica se o jogador está no ambiente da missão
        boolean estaNoAmbiente = estaNoLocal(tarefa.getLocal());

        if (!estaNoAmbiente) {

            if (tarefa.getEstado() == Task.Estado.EM_ANDAMENTO) {

                tarefa.pausar();

                atualizarPainelTarefas();

                System.out.println("Atividade pausada.");
            }

            return;
        }

        // Missão final
        if (tarefa.getId().equals("escapar")) {

            sistemaTasks.iniciarTarefa("escapar");
            sistemaTasks.concluirTarefa("escapar");

            jogoConcluido = true;

            atualizarPainelTarefas();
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

            atualizarPainelTarefas();

            if (tarefa.getEstado() == Task.Estado.CONCLUIDA) {

                System.out.println(
                        "Missão concluída: " + tarefa.getTitulo()
                );
            }
        }
    }

    private void atualizarRotinaGuardas() {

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

    private boolean guardaVeJogador(Entity guardaEntidade, NPC guarda) {

        double centroGuardaX = guardaEntidade.getX() + 15;
        double centroGuardaY = guardaEntidade.getY() + 15;

        double centroJogadorX = jogadorEntidade.getX() + TAMANHO_JOGADOR / 2;
        double centroJogadorY = jogadorEntidade.getY() + TAMANHO_JOGADOR / 2;

        double dx = centroJogadorX - centroGuardaX;
        double dy = centroJogadorY - centroGuardaY;

        double distancia = Math.sqrt(dx * dx + dy * dy);

        // Verifica o alcance da visão
        if (distancia > 150) {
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

        if (existeParedeEntre(
                centroGuardaX, centroGuardaY,
                centroJogadorX, centroJogadorY)) {
            return false;
        }

        return true;
    }

    private void verificarVisaoGuardas() {

        boolean avistadoAgora = false;

        for (Entity entidade : npcs) {

            NPC guarda = (NPC) entidade.getObject("npc");

            boolean viuJogador = guardaVeJogador(entidade, guarda);

            guarda.setPerseguindoJogador(viuJogador);

            if (viuJogador) {
                avistadoAgora = true;
            }
        }

        if (avistadoAgora && !jogadorAvistado) {
            System.out.println("ALERTA: UM GUARDA AVISTOU O JOGADOR!");
        }

        if (!avistadoAgora && jogadorAvistado) {
            System.out.println("O jogador saiu do campo de visão dos guardas.");
        }

        jogadorAvistado = avistadoAgora;
    }

    private boolean existeParedeEntre(
        double x1, double y1,
        double x2, double y2) {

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

        System.out.println("JOGADOR CAPTURADO!");

        // Retorna o jogador para a cela
        jogadorEntidade.setPosition(400, 340);

        // Reinicia as missões
        sistemaTasks.reiniciar();

        // Limpa o inventário
        inventario.limpar();

        // Recoloca os três itens no mapa
        reiniciarItensColetaveis();

        // Atualiza o painel de missões
        atualizarPainelTarefas();

        // Reseta o estado de perseguição dos guardas
        for (Entity entidade : npcs) {

            NPC guarda = (NPC) entidade.getObject("npc");

            guarda.setPerseguindoJogador(false);
        }

        jogadorAvistado = false;

        jogadorCapturado = true;
        criarTelaCaptura();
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

            // Mantém uma direção padrão caso o guarda esteja parado
            if (direcaoX == 0 && direcaoY == 0) {
                direcaoX = 1;
            }

            double angulo = Math.atan2(direcaoY, direcaoX);

            double alcance = 180;
            int segmentos = 30;

            List<Double> pontos = new ArrayList<>();

            // Centro do cone
            pontos.add(centroX);
            pontos.add(centroY);

            // Desenha a abertura de 180 graus
            for (int j = 0; j <= segmentos; j++) {

                double anguloAtual = angulo - Math.PI / 8 + (Math.PI / 4) * j / segmentos;

                double x = centroX + Math.cos(anguloAtual) * alcance;
                double y = centroY + Math.sin(anguloAtual) * alcance;

                pontos.add(x);
                pontos.add(y);
            }

            cone.getPoints().setAll(pontos);
        }
    }

    private void reiniciarItensColetaveis() {

        // Remove os itens antigos que ainda estiverem no mapa
        if (itemTeste != null && itemTeste.isActive()) {
            itemTeste.removeFromWorld();
        }

        if (itemTeste2 != null && itemTeste2.isActive()) {
            itemTeste2.removeFromWorld();
        }

        if (itemTeste3 != null && itemTeste3.isActive()) {
            itemTeste3.removeFromWorld();
        }

        // Cria novamente os três itens
        criarItemTeste();
    }

}
