public class Semantica {
    static final TabelaSimbolos tabela = new TabelaSimbolos();

    static boolean numerico(String t) {
        return t.equals("nexus") || t.equals("empatia");
    }

    static boolean cabe(String destino, String origem) {
        if (destino.equals("erro") || origem.equals("erro")) return true;
        return destino.equals(origem) || (destino.equals("empatia") && origem.equals("nexus"));
    }

    static No declarar(String tipo, String nome, No valor, int l, int c) {
        if (!tabela.declarar(nome, tipo, l, c)) {
            Erros.semantico(l, c, "'" + nome + "' ja foi declarada neste escopo");
        }
        if (valor != null && !cabe(tipo, valor.tipo)) {
            Erros.semantico(l, c, "'" + nome + "' e " + tipo + ", mas recebeu " + valor.tipo);
        }
        return new No("Declaracao " + tipo + " " + nome, valor);
    }

    static No atribuir(String nome, No valor, int l, int c) {
        TabelaSimbolos.Simbolo s = tabela.buscar(nome);
        if (s == null) {
            Erros.semantico(l, c, "'" + nome + "' nao foi declarada");
        } else if (!cabe(s.tipo, valor.tipo)) {
            Erros.semantico(l, c, "'" + nome + "' e " + s.tipo + ", mas recebeu " + valor.tipo);
        }
        return new No("Atribuicao " + nome, valor);
    }

    static No variavel(String nome, int l, int c) {
        TabelaSimbolos.Simbolo s = tabela.buscar(nome);
        if (s == null) {
            Erros.semantico(l, c, "'" + nome + "' nao foi declarada");
            return new No("Id " + nome).comTipo("erro");
        }
        return new No("Id " + nome).comTipo(s.tipo);
    }

    static No condicao(No expr, String comando, int l, int c) {
        if (!expr.tipo.equals("humano") && !expr.tipo.equals("erro")) {
            Erros.semantico(l, c, "a condicao do " + comando + " deve ser humano, mas e " + expr.tipo);
        }
        return new No("Condicao", expr);
    }

    static No binaria(String op, No a, No b, int l, int c) {
        String ta = a.tipo, tb = b.tipo, tipo;
        No no = new No("Op " + op, a, b);
        if (ta.equals("erro") || tb.equals("erro")) return no.comTipo("erro");

        switch (op) {
            case "+": case "-": case "*": case "/":
                tipo = numerico(ta) && numerico(tb)
                        ? (ta.equals("empatia") || tb.equals("empatia") ? "empatia" : "nexus")
                        : null;
                break;
            case "<": case ">": case "<=": case ">=":
                tipo = numerico(ta) && numerico(tb) ? "humano" : null;
                break;
            case "==": case "!=":
                tipo = ta.equals(tb) || (numerico(ta) && numerico(tb)) ? "humano" : null;
                break;
            default:
                tipo = ta.equals("humano") && tb.equals("humano") ? "humano" : null;
        }

        if (tipo == null) {
            Erros.semantico(l, c, "operador '" + op + "' nao aceita " + ta + " e " + tb);
            return no.comTipo("erro");
        }
        return no.comTipo(tipo);
    }
}
