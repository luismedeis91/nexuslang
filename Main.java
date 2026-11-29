import java.io.FileReader;

public class Main {
    @SuppressWarnings("deprecation")
    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            System.out.println("uso: java Main <arquivo.nx>");
            return;
        }

        Parser parser = new Parser(new Lexer(new FileReader(args[0])));
        No arvore = null;
        try {
            arvore = (No) parser.parse().value;
        } catch (Exception e) {
            Erros.sintatico(parser.ultimaLinha, parser.ultimaColuna, "nao foi possivel recuperar a analise");
        }

        System.out.println("==================== NEXUSLANG ====================");
        System.out.println("Arquivo: " + args[0]);

        System.out.println("\n---------------- ARVORE SINTATICA ----------------");
        if (arvore != null) arvore.imprimir();
        else System.out.println("(arvore nao construida)");

        System.out.println("\n---------------- TABELA DE SIMBOLOS --------------");
        Semantica.tabela.imprimir();

        System.out.println("\n---------------- ERROS ---------------------------");
        if (Erros.todos().isEmpty()) {
            System.out.println("Nenhum erro. Teste Voight-Kampff aprovado.");
        } else {
            Erros.todos().forEach(System.out::println);
            System.out.println("Total: " + Erros.todos().size() + " erro(s).");
        }
    }
}
