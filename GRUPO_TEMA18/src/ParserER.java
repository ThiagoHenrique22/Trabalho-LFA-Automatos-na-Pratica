/**
 * Analisador sintático (descida recursiva) da ER na notação da disciplina.
 *
 * Gramática (a precedência está embutida: estrela > concatenação > união):
 *
 *   expr  -> termo ( '+' termo )*          união          (menor precedência)
 *   termo -> fator fator*                  concatenação   (justaposição)
 *   fator -> base '*'*                     estrela        (maior precedência)
 *   base  -> 'a' | 'b' | 'e' | 'ε' | '(' expr ')'
 *
 * NÃO usa java.util.regex nem nada parecido: é só leitura caractere a caractere.
 * Espaços e tabs na ER são ignorados.
 */
public class ParserER {

    /** Erro de sintaxe da ER, com a posição (1-based) do problema. */
    public static class ErroSintaxe extends Exception {
        public final int posicao;
        public ErroSintaxe(String mensagem, int posicao) {
            super(mensagem + " (posição " + posicao + ")");
            this.posicao = posicao;
        }
    }

    private final String s;
    private int pos;

    private ParserER(String s) { this.s = s; this.pos = 0; }

    public static NoER analisar(String entrada) throws ErroSintaxe {
        ParserER p = new ParserER(entrada);
        NoER raiz = p.expr();
        if (!p.fim()) {
            char c = p.espiar();
            if (c == ')') throw new ErroSintaxe("')' sem '(' correspondente", p.pos + 1);
            throw new ErroSintaxe("símbolo inesperado '" + c + "'", p.pos + 1);
        }
        return raiz;
    }

    // ---- utilidades de leitura ----------------------------------------
    private boolean fim() {
        espiar();
        return pos >= s.length();
    }

    /** Pula espaços e devolve o próximo caractere sem consumi-lo ('\0' se acabou). */
    private char espiar() {
        while (pos < s.length() && (s.charAt(pos) == ' ' || s.charAt(pos) == '\t')) pos++;
        return pos < s.length() ? s.charAt(pos) : '\0';
    }

    private static boolean iniciaBase(char c) {
        return c == 'a' || c == 'b' || c == 'e' || c == '\u03b5' || c == '(';
    }

    // ---- regras da gramática -------------------------------------------
    private NoER expr() throws ErroSintaxe {
        NoER e = termo();
        while (!fim() && espiar() == '+') {
            pos++;
            NoER d = termo();
            e = new NoER.Uniao(e, d);
        }
        return e;
    }

    private NoER termo() throws ErroSintaxe {
        NoER t = fator();
        while (!fim() && iniciaBase(espiar())) {
            t = new NoER.Concatenacao(t, fator());
        }
        return t;
    }

    private NoER fator() throws ErroSintaxe {
        NoER b = base();
        while (!fim() && espiar() == '*') {
            pos++;
            b = new NoER.Estrela(b);
        }
        return b;
    }

    private NoER base() throws ErroSintaxe {
        if (fim()) throw new ErroSintaxe("a expressão terminou, mas era esperado um operando (a, b, \u03b5 ou '(')", s.length() + 1);
        char c = espiar();
        if (c == 'a' || c == 'b') { pos++; return new NoER.Simbolo(c); }
        if (c == 'e' || c == '\u03b5') { pos++; return new NoER.Epsilon(); }
        if (c == '(') {
            int abre = pos;
            pos++;
            NoER e = expr();
            if (fim() || espiar() != ')') throw new ErroSintaxe("faltou ')' para fechar o '(' da posição " + (abre + 1), pos + 1);
            pos++;
            return e;
        }
        if (c == '+' || c == '*' || c == ')')
            throw new ErroSintaxe("operando esperado, mas apareceu '" + c + "'", pos + 1);
        throw new ErroSintaxe("símbolo '" + c + "' fora do alfabeto da ER (use a, b, e/\u03b5, +, *, parênteses)", pos + 1);
    }
}
