
import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.entity.Entity;

import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;

public class GerenciadorItens {

    private final Inventario inventario;

    private Entity itemMetal;
    private Entity itemBilhete;
    private Entity itemEletronico;

    private static final double TAMANHO_JOGADOR = 30;

    public GerenciadorItens(Inventario inventario) {
        this.inventario = inventario;
    }

    public void criarItens() {

        itemMetal = criarItemVisual(500, 850, "metal");
        itemBilhete = criarItemVisual(950, 850, "bilhete");
        itemEletronico = criarItemVisual(1250, 850, "eletronico");
    }

    private Entity criarItemVisual(double x, double y, String tipo) {

        Group visual = new Group();

        switch (tipo) {

            case "metal":

                Rectangle placa = new Rectangle(1, 4, 18, 12);
                placa.setFill(Color.rgb(115, 125, 135));
                placa.setStroke(Color.rgb(45, 50, 55));
                placa.setStrokeWidth(1.5);

                Circle furo1 = new Circle(4, 7, 1.5);
                furo1.setFill(Color.BLACK);

                Circle furo2 = new Circle(16, 13, 1.5);
                furo2.setFill(Color.BLACK);

                visual.getChildren().addAll(placa, furo1, furo2);

                break;

            case "bilhete":

                Rectangle papel = new Rectangle(3, 1, 14, 18);
                papel.setFill(Color.rgb(235, 225, 185));
                papel.setStroke(Color.rgb(120, 105, 75));
                papel.setStrokeWidth(1);

                Rectangle linha1 = new Rectangle(6, 6, 8, 1);
                Rectangle linha2 = new Rectangle(6, 10, 7, 1);
                Rectangle linha3 = new Rectangle(6, 14, 5, 1);

                linha1.setFill(Color.rgb(100, 90, 70));
                linha2.setFill(Color.rgb(100, 90, 70));
                linha3.setFill(Color.rgb(100, 90, 70));

                visual.getChildren().addAll(
                    papel, linha1, linha2, linha3
                );

                break;

            case "eletronico":

                Rectangle placaEletronica =
                    new Rectangle(1, 3, 18, 14);

                placaEletronica.setFill(Color.rgb(45, 110, 75));
                placaEletronica.setStroke(Color.rgb(20, 55, 40));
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

    public void verificarColetas(Entity jogador) {

        verificarColeta(
            jogador,
            itemMetal,
            "fragmento_01",
            "Peça metálica",
            "Uma pequena peça metálica encontrada na oficina."
        );

        verificarColeta(
            jogador,
            itemBilhete,
            "fragmento_02",
            "Bilhete dobrado",
            "Um bilhete encontrado entre as roupas da lavanderia."
        );

        verificarColeta(
            jogador,
            itemEletronico,
            "fragmento_03",
            "Componente eletrônico",
            "Um componente encontrado no depósito."
        );
    }

    private void verificarColeta(
        Entity jogador,
        Entity item,
        String id,
        String nome,
        String descricao) {

        if (item == null || !item.isActive()) {
            return;
        }

        double xJogador = jogador.getX();
        double yJogador = jogador.getY();

        double xItem = item.getX();
        double yItem = item.getY();

        boolean encostouNoItem =
            xJogador + TAMANHO_JOGADOR > xItem &&
            xJogador < xItem + 20 &&
            yJogador + TAMANHO_JOGADOR > yItem &&
            yJogador < yItem + 20;

        if (encostouNoItem) {

            Item novoItem = new Item(id, nome, descricao);

            inventario.adicionarItem(novoItem);

            item.removeFromWorld();

            System.out.println("Item coletado: " + nome);
            System.out.println(
                "Total de itens: " + inventario.quantidadeItens()
            );
        }
    }

    public void reiniciarItens() {

        removerItem(itemMetal);
        removerItem(itemBilhete);
        removerItem(itemEletronico);

        criarItens();
    }

    private void removerItem(Entity item) {

        if (item != null && item.isActive()) {
            item.removeFromWorld();
        }
    }
}