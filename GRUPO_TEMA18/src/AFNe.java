import java.io.PrintStream;
import java.util.*;

/**
 * AFN-ε explícito: (Q, Σ, δ, q0, F) + estado de erro (poço).
 *
 *  - Q  : estados 0..numEstados-1 (q0, q1, ...) + o poço qErro (índice = numEstados)
 *  - Σ  : {a, b}
 *  - δ  : tabela  delta.get(estado).get(símbolo) = conjunto de destinos
 *         (o símbolo especial EPS = 'ε' representa as transições espontâneas)
 *  - q0 : 'inicial'
 *  - F  : 'finais'
 *  - poço: 'erro'. Quando o conjunto de estados ativos fica vazio, ou aparece um
 *          símbolo fora de Σ, a simulação vai para qErro e lá fica (qErro ∉ F).
 */
public class AFNe {

    public static final char EPS = '\u03b5';

    /** Uma transição δ(de, simbolo) ∋ para. */
    public static class Aresta {
        public final int de;
        public final char simbolo;
        public final int para;
        public Aresta(int de, char simbolo, int para) {
            this.de = de; this.simbolo = simbolo; this.para = para;
        }
    }

    public final int numEstados;                                   // sem contar o poço
    public final TreeSet<Character> alfabeto;                      // Σ
    public final List<TreeMap<Character, TreeSet<Integer>>> delta; // função de transição
    public final int inicial;                                      // q0
    public final TreeSet<Integer> finais;                          // F
    public final int erro;                                         // poço qErro
    public final String[] significado;                             // o que cada estado significa

    public AFNe(int numEstados, TreeSet<Character> alfabeto, List<Aresta> arestas,
                int inicial, int estadoFinal, String[] significado) {
        this.numEstados = numEstados;
        this.alfabeto = alfabeto;
        this.erro = numEstados;
        this.delta = new ArrayList<>();
        for (int i = 0; i <= numEstados; i++) delta.add(new TreeMap<>());
        for (Aresta a : arestas) {
            delta.get(a.de).computeIfAbsent(a.simbolo, k -> new TreeSet<>()).add(a.para);
        }
        // o poço é explícito: de qErro, qualquer símbolo de Σ continua em qErro
        for (char c : alfabeto) {
            delta.get(erro).computeIfAbsent(c, k -> new TreeSet<>()).add(erro);
        }
        this.inicial = inicial;
        this.finais = new TreeSet<>();
        this.finais.add(estadoFinal);
        this.significado = significado;
    }

    // ---------------------------------------------------------------- nomes
    public String nome(int q) { return q == erro ? "qErro" : "q" + q; }

    public String fmt(Set<Integer> conjunto) {
        if (conjunto.isEmpty()) return "\u2205";
        StringBuilder sb = new StringBuilder("{");
        boolean primeiro = true;
        for (int q : conjunto) {
            if (!primeiro) sb.append(", ");
            sb.append(nome(q));
            primeiro = false;
        }
        return sb.append("}").toString();
    }

    // ------------------------------------------------------ função de transição
    public Set<Integer> destinos(int q, char simbolo) {
        TreeSet<Integer> d = delta.get(q).get(simbolo);
        return d == null ? new TreeSet<Integer>() : d;
    }

    /** ε-fecho: todos os estados alcançáveis só com transições ε (inclui o próprio conjunto). */
    public TreeSet<Integer> epsFecho(Set<Integer> conjunto) {
        TreeSet<Integer> fecho = new TreeSet<>(conjunto);
        ArrayDeque<Integer> pilha = new ArrayDeque<>(conjunto);
        while (!pilha.isEmpty()) {
            int q = pilha.pop();
            for (int p : destinos(q, EPS)) {
                if (fecho.add(p)) pilha.push(p);
            }
        }
        return fecho;
    }

    /** mover(S, c): união de δ(q, c) para todo q em S. */
    public TreeSet<Integer> mover(Set<Integer> conjunto, char c) {
        TreeSet<Integer> r = new TreeSet<>();
        for (int q : conjunto) r.addAll(destinos(q, c));
        return r;
    }

    /**
     * Um passo da simulação: ε-fecho(mover(S, c)).
     * Se não sobrar nenhum estado, o resultado é {qErro} (o poço).
     */
    public TreeSet<Integer> passo(Set<Integer> conjunto, char c) {
        TreeSet<Integer> r = epsFecho(mover(conjunto, c));
        if (r.isEmpty()) r.add(erro);
        return r;
    }

    public boolean contemFinal(Set<Integer> conjunto) {
        for (int q : conjunto) if (finais.contains(q)) return true;
        return false;
    }

    // ------------------------------------------------------------ apresentação
    /** Mostra Q, Σ, q0, F, o significado de cada estado e a tabela δ completa. */
    public void imprimir(PrintStream out, String er, String arvore) {
        out.println("=====================================================================");
        out.println("ER lida ........: " + er);
        out.println("Estrutura ......: " + arvore + "   (precedência: estrela > concatenação > união)");
        out.println("AFN-\u03b5 construído com as peças de união, concatenação e estrela.");
        out.println();

        StringBuilder q = new StringBuilder();
        for (int i = 0; i <= numEstados; i++) { if (i > 0) q.append(", "); q.append(nome(i)); }
        StringBuilder sigma = new StringBuilder();
        for (char c : alfabeto) { if (sigma.length() > 0) sigma.append(", "); sigma.append(c); }
        StringBuilder f = new StringBuilder();
        for (int s : finais) { if (f.length() > 0) f.append(", "); f.append(nome(s)); }

        out.println("Q  = {" + q + "}   (qErro = poço)");
        out.println("\u03a3  = {" + sigma + "}   (mais \u03b5 nas transições espontâneas)");
        out.println("q0 = " + nome(inicial));
        out.println("F  = {" + f + "}");
        out.println();

        out.println("Significado dos estados:");
        for (int i = 0; i < numEstados; i++) out.println("  " + nome(i) + ": " + significado[i]);
        out.println("  qErro: poço — nenhum estado ativo restou ou apareceu símbolo fora de \u03a3; não é final e não sai de lá");
        out.println();

        out.println("Função de transição \u03b4 (\u2205 = sem transição; → inicial, * final):");
        int w0 = 9;
        int w = 6;
        List<String> cols = new ArrayList<>();
        for (char c : alfabeto) cols.add(String.valueOf(c));
        cols.add(String.valueOf(EPS));
        for (int i = 0; i <= numEstados; i++) {
            for (String c : cols) w = Math.max(w, fmt(destinos(i, c.charAt(0))).length());
        }
        StringBuilder cab = new StringBuilder(String.format("  %-" + w0 + "s", "estado"));
        for (String c : cols) cab.append(String.format(" | %-" + w + "s", c));
        out.println(cab);
        StringBuilder linha = new StringBuilder("  ");
        for (int i = 0; i < w0 + cols.size() * (w + 3); i++) linha.append('-');
        out.println(linha);
        for (int i = 0; i <= numEstados; i++) {
            String marca = (i == inicial ? "→" : " ") + (finais.contains(i) ? "*" : " ") + " " + nome(i);
            StringBuilder l = new StringBuilder(String.format("  %-" + w0 + "s", marca));
            for (String c : cols) l.append(String.format(" | %-" + w + "s", fmt(destinos(i, c.charAt(0)))));
            out.println(l);
        }
        out.println("=====================================================================");
    }
}
