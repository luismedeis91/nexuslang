import java_cup.runtime.Symbol;

%%

%class Lexer
%public
%unicode
%cup
%line
%column

%{
    private Symbol tok(int tipo) {
        return new Symbol(tipo, yyline + 1, yycolumn + 1, yytext());
    }

    private Symbol tok(int tipo, Object valor) {
        return new Symbol(tipo, yyline + 1, yycolumn + 1, valor);
    }
%}

DIGITO     = [0-9]
LETRA      = [a-zA-Z_]
ID         = {LETRA}({LETRA}|{DIGITO})*
INTEIRO    = {DIGITO}+
REAL       = {DIGITO}+"."{DIGITO}+
ESPACO     = [ \t\r\n\f]+
COMENTARIO = "//"[^\r\n]*

%%

"nexus"      { return tok(sym.NEXUS); }
"empatia"    { return tok(sym.EMPATIA); }
"humano"     { return tok(sym.HUMANO); }
"voight"     { return tok(sym.VOIGHT); }
"kampff"     { return tok(sym.KAMPFF); }
"cacada"     { return tok(sym.CACADA); }
"spinner"    { return tok(sym.SPINNER); }
"pouso"      { return tok(sym.POUSO); }
"real"       { return tok(sym.LOGICO, Boolean.TRUE); }
"replicante" { return tok(sym.LOGICO, Boolean.FALSE); }

"=="  { return tok(sym.IGUAL); }
"!="  { return tok(sym.DIFERENTE); }
"<="  { return tok(sym.MENORIGUAL); }
">="  { return tok(sym.MAIORIGUAL); }
"&&"  { return tok(sym.E); }
"||"  { return tok(sym.OU); }
"<"   { return tok(sym.MENOR); }
">"   { return tok(sym.MAIOR); }
"+"   { return tok(sym.MAIS); }
"-"   { return tok(sym.MENOS); }
"*"   { return tok(sym.VEZES); }
"/"   { return tok(sym.DIVIDE); }
"="   { return tok(sym.ATRIB); }
"("   { return tok(sym.ABRE); }
")"   { return tok(sym.FECHA); }
";"   { return tok(sym.PV); }

{REAL}    { return tok(sym.NUM_REAL, Double.valueOf(yytext())); }
{INTEIRO} { return tok(sym.NUM_INT, Integer.valueOf(yytext())); }
{ID}      { return tok(sym.ID, yytext()); }

{ESPACO}     { }
{COMENTARIO} { }

[^] { Erros.lexico(yyline + 1, yycolumn + 1, yytext()); }

<<EOF>> { return tok(sym.EOF); }
