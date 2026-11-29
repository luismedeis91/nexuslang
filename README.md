# NexusLang

Analisador léxico, sintático e semântico para uma mini-linguagem inspirada em *Blade Runner*, construído com **JFlex** (léxico) e **Java CUP** (sintático + semântico).

O programa lê um código `.nx`, monta a árvore sintática com o tipo de cada expressão, preenche a tabela de símbolos com escopos aninhados e reporta erros léxicos, sintáticos e semânticos com linha e coluna.

## A linguagem

| NexusLang | Equivalente | Uso |
|---|---|---|
| `nexus` | `int` | inteiro |
| `empatia` | `float` | real |
| `humano` | `bool` | lógico |
| `real` / `replicante` | `true` / `false` | literais lógicos |
| `voight ( ... )` | `if` | condicional |
| `kampff` | `else` | senão |
| `cacada ( ... )` | `while` | repetição |
| `spinner ... pouso` | `{ ... }` | bloco / escopo |
| `+ - * /` | aritméticos | |
| `< > <= >= == !=` | relacionais | resultam em `humano` |
| `&& \|\|` | lógicos | operam sobre `humano` |
| `// ...` | comentário | |

```
nexus vida = 4;
empatia indice = 0.35;
humano roy = real;

cacada (vida > 0 && roy) spinner
    nexus perguntas = 2;
    voight (indice < 0.5) spinner
        indice = indice + 0.1;
        perguntas = perguntas * 2;
    pouso kampff spinner
        roy = replicante;
    pouso
    vida = vida - perguntas;
pouso
```

## Gramática (GLC)

G = (V, T, P, S)

- **V** = { programa, comandos, comando, declaracao, tipo, atribuicao, se, enquanto, bloco, expr }
- **T** = { nexus, empatia, humano, voight, kampff, cacada, spinner, pouso, ID, NUM_INT, NUM_REAL, LOGICO, +, -, *, /, =, ==, !=, <, >, <=, >=, &&, ||, (, ), ; }
- **S** = programa

```
programa   → comandos
comandos   → comandos comando | ε
comando    → declaracao | atribuicao | se | enquanto | bloco
declaracao → tipo ID ; | tipo ID = expr ;
tipo       → nexus | empatia | humano
atribuicao → ID = expr ;
se         → voight ( expr ) bloco | voight ( expr ) bloco kampff bloco
enquanto   → cacada ( expr ) bloco
bloco      → spinner comandos pouso
expr       → expr op expr | ( expr ) | ID | NUM_INT | NUM_REAL | LOGICO
op         → || | && | == | != | < | > | <= | >= | + | - | * | /
```

Precedência (menor → maior, todos associativos à esquerda): `||`, `&&`, `== !=`, `< > <= >=`, `+ -`, `* /`.
Como todo `voight`/`kampff` exige um bloco `spinner ... pouso`, não há *dangling else*: o CUP gera a tabela com **0 conflitos**.

## Tabela de símbolos e regras semânticas

A tabela (`TabelaSimbolos.java`) é uma pilha de `HashMap`. O escopo 0 é o global; cada `spinner` empilha um escopo novo e cada `pouso` desempilha. A busca vai do escopo mais interno ao global. Toda declaração fica num histórico (nome, tipo, escopo, linha, coluna) que é impresso no fim.

Regras verificadas (`Semantica.java`):

1. Variável precisa ser declarada antes do uso.
2. Não pode haver redeclaração no mesmo escopo; variável de um bloco deixa de existir após o `pouso`.
3. Atribuição e inicialização exigem tipo compatível (`nexus` pode ir para `empatia`, o contrário não).
4. Aritméticos exigem números (resultado `empatia` se algum lado for `empatia`); relacionais exigem números e dão `humano`; `==`/`!=` exigem tipos iguais ou ambos numéricos; `&&`/`||` exigem `humano`.
5. A condição de `voight` e `cacada` precisa ser `humano`.

Erros em cascata são evitados com um tipo interno `erro`, que não gera novas mensagens.

## Arquivos

```
nexus.flex           especificação léxica (JFlex)
nexus.cup            gramática e ações semânticas (CUP)
Semantica.java       regras semânticas e checagem de tipos
TabelaSimbolos.java  tabela de símbolos com pilha de escopos
No.java              nó da árvore sintática
Erros.java           coleta de erros com linha/coluna
Main.java            ponto de entrada
run.sh               gera, compila e executa
lib/                 jflex-full-1.9.1, java-cup-11b e runtime
testes/              códigos válidos e inválidos
saidas/              saída de cada teste
```

## Como executar

Requer JDK 11+.

```bash
./run.sh                       # gera, compila e roda todos os testes
./run.sh testes/valido.nx      # roda um arquivo específico
```

Manualmente (no Windows troque `:` por `;`):

```bash
java -jar lib/jflex-full-1.9.1.jar nexus.flex
java -cp lib/java-cup-11b.jar java_cup.Main -parser Parser -symbols sym nexus.cup
javac -cp lib/java-cup-11b-runtime.jar -d build *.java
java -cp build:lib/java-cup-11b-runtime.jar Main testes/valido.nx
```

## Testes

| Arquivo | O que testa |
|---|---|
| `valido.nx` | escopos aninhados, if/else, while, promoção de tipo |
| `erro_lexico.nx` | símbolos fora do alfabeto (`$`, `@`) |
| `erro_sintatico.nx` | id faltando, operando faltando, parêntese sem fechar, `;` faltando (com recuperação de erro) |
| `erro_semantico.nx` | redeclaração, tipos incompatíveis, variável não declarada, condição não lógica, uso fora do escopo |

As saídas completas estão em [`saidas/`](saidas/).
