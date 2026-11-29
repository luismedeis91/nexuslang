import java.util.ArrayList;
import java.util.List;

public class Erros {
    private static final List<String> lista = new ArrayList<>();

    public static void lexico(int linha, int coluna, String texto) {
        lista.add(String.format("Erro Lexico     [linha %d, coluna %d]: simbolo invalido '%s'", linha, coluna, texto));
    }

    public static void sintatico(int linha, int coluna, String msg) {
        lista.add(String.format("Erro Sintatico  [linha %d, coluna %d]: %s", linha, coluna, msg));
    }

    public static void semantico(int linha, int coluna, String msg) {
        lista.add(String.format("Erro Semantico  [linha %d, coluna %d]: %s", linha, coluna, msg));
    }

    public static List<String> todos() {
        return lista;
    }
}
