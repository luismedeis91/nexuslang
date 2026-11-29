import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TabelaSimbolos {
    static class Simbolo {
        String nome, tipo;
        int escopo, linha, coluna;

        Simbolo(String nome, String tipo, int escopo, int linha, int coluna) {
            this.nome = nome;
            this.tipo = tipo;
            this.escopo = escopo;
            this.linha = linha;
            this.coluna = coluna;
        }
    }

    private final Deque<Map<String, Simbolo>> pilha = new ArrayDeque<>();
    private final List<Simbolo> historico = new ArrayList<>();

    public TabelaSimbolos() {
        pilha.push(new HashMap<>());
    }

    public void entrar() {
        pilha.push(new HashMap<>());
    }

    public void sair() {
        if (pilha.size() > 1) pilha.pop();
    }

    public boolean declarar(String nome, String tipo, int linha, int coluna) {
        Map<String, Simbolo> atual = pilha.peek();
        if (atual.containsKey(nome)) return false;
        Simbolo s = new Simbolo(nome, tipo, pilha.size() - 1, linha, coluna);
        atual.put(nome, s);
        historico.add(s);
        return true;
    }

    public Simbolo buscar(String nome) {
        for (Map<String, Simbolo> escopo : pilha) {
            if (escopo.containsKey(nome)) return escopo.get(nome);
        }
        return null;
    }

    public void imprimir() {
        String linha = "+--------------+----------+--------+-------+--------+";
        System.out.println(linha);
        System.out.printf("| %-12s | %-8s | %-6s | %-5s | %-6s |%n", "Nome", "Tipo", "Escopo", "Linha", "Coluna");
        System.out.println(linha);
        for (Simbolo s : historico) {
            System.out.printf("| %-12s | %-8s | %-6d | %-5d | %-6d |%n", s.nome, s.tipo, s.escopo, s.linha, s.coluna);
        }
        System.out.println(linha);
    }
}
