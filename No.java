import java.util.ArrayList;
import java.util.List;

public class No {
    String rotulo;
    String tipo;
    List<No> filhos = new ArrayList<>();

    No(String rotulo, No... filhos) {
        this.rotulo = rotulo;
        for (No f : filhos) {
            if (f != null) this.filhos.add(f);
        }
    }

    No comTipo(String tipo) {
        this.tipo = tipo;
        return this;
    }

    void imprimir() {
        System.out.println(rotulo);
        for (int i = 0; i < filhos.size(); i++) {
            filhos.get(i).imprimir("", i == filhos.size() - 1);
        }
    }

    private void imprimir(String prefixo, boolean ultimo) {
        String texto = tipo == null ? rotulo : rotulo + " : " + tipo;
        System.out.println(prefixo + (ultimo ? "└── " : "├── ") + texto);
        String novo = prefixo + (ultimo ? "    " : "│   ");
        for (int i = 0; i < filhos.size(); i++) {
            filhos.get(i).imprimir(novo, i == filhos.size() - 1);
        }
    }
}
