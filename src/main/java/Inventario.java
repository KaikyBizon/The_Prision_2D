
import java.util.ArrayList;
import java.util.List;

public class Inventario {

    private final List<Item> itens = new ArrayList<>();

    public void adicionarItem(Item item) {

        // Impede itens duplicados
        if (!possuiItem(item.getId())) {
            itens.add(item);

            System.out.println(
                    "Item coletado: " + item.getNome()
            );
        }
    }

    public boolean possuiItem(String id) {

        for (Item item : itens) {

            if (item.getId().equals(id)) {
                return true;
            }
        }

        return false;
    }

    public void removerItem(String id) {

        itens.removeIf(item -> item.getId().equals(id));
    }

    public List<Item> getItens() {
        return itens;
    }

    public int quantidadeItens() {
        return itens.size();
    }

    public void limpar() {
        itens.clear();
    }
}