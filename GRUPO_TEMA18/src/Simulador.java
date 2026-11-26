import java.io.PrintStream;
import java.util.*;

/**
 * Simula uma palavra no AFN-ε, SÍMBOLO POR SÍMBOLO, usando ε-fecho.
 *
 *   S0 = ε-fecho({q0})
 *   S(i+1) = ε-fecho( mover(S(i), w[i]) )      (vazio  ->  {qErro})
 *   aceita  <=>  todos os símbolos estão em Σ  e  S(n) contém algum estado de F
 *
 * Além dos conjuntos ativos, mostra UM caminho concreto de estados (busca em largura
 * sobre as configurações (estado, posição na palavra)). Para palavras rejeitadas, o
 * caminho é o que chega mais longe na palavra e, se travou antes do fim, termina em qErro.
 */
public class Simulador {

    public static class Resultado {
        public String palavraMostrada;
        public boolean aceita;
        public final List<String> passos = new ArrayList<>();
        public final List<Integer> caminho = new ArrayList<>();
        public final List<Character> rotulos = new ArrayList<>();   // rotulos.get(k): de caminho[k] para caminho[k+1]
        public Character foraDoAlfabeto = null;
        public Set<Integer> conjuntoFinal;
    }

    /** "ε" e "e" digitados sozinhos representam a palavra vazia. */
    public static String normalizar(String palavra) {
        if (palavra.equals("\u03b5") || palavra.equals("e")) return "";
        return palavra;
    }

    public static Resultado executar(AFNe m, String digitada) {
        String w = normalizar(digitada);
        Resultado r = new Resultado();
        r.palavraMostrada = w.isEmpty() ? "\u03b5" : w;

        TreeSet<Integer> inicio = new TreeSet<>();
        inicio.add(m.inicial);
        Set<Integer> S = m.epsFecho(inicio);
        r.passos.add("\u03b5-fecho({" + m.nome(m.inicial) + "}) = " + m.fmt(S));

        int limite = w.length();           // quantos símbolos válidos existem antes de um símbolo fora de Σ
        for (int i = 0; i < w.length(); i++) {
            char c = w.charAt(i);
            if (!m.alfabeto.contains(c)) {
                r.foraDoAlfabeto = c;
                limite = i;
                TreeSet<Integer> e = new TreeSet<>();
                e.add(m.erro);
                S = e;
                r.passos.add("lê '" + c + "' \u2192 '" + c + "' não pertence a \u03a3 \u2192 " + m.fmt(S));
                break;
            }
            S = m.passo(S, c);
            r.passos.add("lê '" + c + "' \u2192 " + m.fmt(S));
        }
        r.conjuntoFinal = S;
        r.aceita = r.foraDoAlfabeto == null && m.contemFinal(S);
        montarCaminho(m, w, limite, r);
        return r;
    }

    // ---------------------------------------------------------------- caminho
    private static void montarCaminho(AFNe m, String w, int limite, Resultado r) {
        int n = w.length();
        int W = n + 1;                                    // configuração (q, i) = q*W + i
        HashMap<Integer, Integer> pai = new HashMap<>();
        HashMap<Integer, Character> rotulo = new HashMap<>();
        ArrayDeque<Integer> fila = new ArrayDeque<>();
        int inicio = m.inicial * W;
        pai.put(inicio, -1);
        fila.add(inicio);

        int melhor = inicio, melhorPos = 0, alvo = -1;
        while (!fila.isEmpty()) {
            int cur = fila.poll();
            int q = cur / W, i = cur % W;
            if (i > melhorPos) { melhorPos = i; melhor = cur; }
            if (limite == n && i == n && m.finais.contains(q)) { alvo = cur; break; }
            for (int p : m.destinos(q, AFNe.EPS)) {
                int nx = p * W + i;
                if (!pai.containsKey(nx)) { pai.put(nx, cur); rotulo.put(nx, AFNe.EPS); fila.add(nx); }
            }
            if (i < limite) {
                char c = w.charAt(i);
                for (int p : m.destinos(q, c)) {
                    int nx = p * W + i + 1;
                    if (!pai.containsKey(nx)) { pai.put(nx, cur); rotulo.put(nx, c); fila.add(nx); }
                }
            }
        }

        int fimCfg = alvo != -1 ? alvo : melhor;
        LinkedList<Integer> estados = new LinkedList<>();
        LinkedList<Character> rots = new LinkedList<>();
        for (int c = fimCfg; c != -1; c = pai.get(c)) {
            estados.addFirst(c / W);
            if (pai.get(c) != -1) rots.addFirst(rotulo.get(c));
        }
        if (alvo == -1 && melhorPos < n) {                 // travou: o próximo símbolo leva ao poço
            estados.addLast(m.erro);
            rots.addLast(w.charAt(melhorPos));
        }
        r.caminho.addAll(estados);
        r.rotulos.addAll(rots);
    }

    // ------------------------------------------------------------ apresentação
    public static String caminhoSimples(AFNe m, Resultado r) {
        StringBuilder sb = new StringBuilder();
        for (int k = 0; k < r.caminho.size(); k++) {
            if (k > 0) sb.append(" \u2192 ");
            sb.append(m.nome(r.caminho.get(k)));
        }
        return sb.toString();
    }

    public static String caminhoRotulado(AFNe m, Resultado r) {
        StringBuilder sb = new StringBuilder();
        for (int k = 0; k < r.caminho.size(); k++) {
            if (k > 0) sb.append(" \u2500").append(r.rotulos.get(k - 1)).append("\u2192 ");
            sb.append(m.nome(r.caminho.get(k)));
        }
        return sb.toString();
    }

    public static void imprimir(PrintStream out, AFNe m, Resultado r) {
        out.println("Palavra: \"" + r.palavraMostrada + "\"");
        for (String p : r.passos) out.println("  " + p);
        out.println("  Caminho de estados: " + caminhoSimples(m, r));
        out.println("  Com rótulos       : " + caminhoRotulado(m, r));
        if (r.aceita) {
            out.println("  Resultado: aceita  (o conjunto final " + m.fmt(r.conjuntoFinal) + " contém um estado final)");
        } else if (r.foraDoAlfabeto != null) {
            out.println("  Resultado: rejeita (símbolo '" + r.foraDoAlfabeto + "' fora do alfabeto \u2192 qErro)");
        } else if (r.conjuntoFinal.contains(m.erro)) {
            out.println("  Resultado: rejeita (nenhuma transição possível \u2192 qErro)");
        } else {
            out.println("  Resultado: rejeita (o conjunto final " + m.fmt(r.conjuntoFinal) + " não contém estado final)");
        }
        out.println();
    }
}
