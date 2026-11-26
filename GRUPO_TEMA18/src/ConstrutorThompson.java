import java.util.*;

/**
 * Constrói o AFN-ε a partir da árvore da ER usando as PEÇAS da Aula 07/08.
 * Toda peça tem exatamente UM estado de entrada e UM estado de saída:
 *
 *   símbolo c      ini --c--> fim
 *   ε              ini --ε--> fim
 *   união  P + Q   novo ini --ε--> ini(P), ini(Q);  fim(P), fim(Q) --ε--> novo fim
 *   concat P Q     fim(P) --ε--> ini(Q)             (nenhum estado novo)
 *   estrela P*     novo ini --ε--> ini(P) e --ε--> novo fim;
 *                  fim(P) --ε--> ini(P) (repete) e --ε--> novo fim
 *
 * Cada estado nasce com uma descrição do seu significado (usada no programa e no relatório).
 * No final os estados são renumerados em ordem de busca em largura a partir da entrada,
 * de modo que o estado inicial é sempre q0.
 */
public class ConstrutorThompson {

    /** Uma peça: estado de entrada e estado de saída. */
    public static class Peca {
        public final int ini, fim;
        public Peca(int ini, int fim) { this.ini = ini; this.fim = fim; }
    }

    private final List<String> descricao = new ArrayList<>();
    private final List<AFNe.Aresta> arestas = new ArrayList<>();

    private int novoEstado(String significado) {
        descricao.add(significado);
        return descricao.size() - 1;
    }

    private void aresta(int de, char simbolo, int para) {
        arestas.add(new AFNe.Aresta(de, simbolo, para));
    }

    // ------------------------------------------------------------- as peças
    public Peca pecaSimbolo(char c) {
        int ini = novoEstado("entrada da peça SÍMBOLO '" + c + "': ainda vai ler '" + c + "'");
        int fim = novoEstado("saída da peça SÍMBOLO '" + c + "': acabou de ler '" + c + "'");
        aresta(ini, c, fim);
        return new Peca(ini, fim);
    }

    public Peca pecaEpsilon() {
        int ini = novoEstado("entrada da peça \u03b5: ainda não passou pela palavra vazia");
        int fim = novoEstado("saída da peça \u03b5: passou pela palavra vazia sem ler nada");
        aresta(ini, AFNe.EPS, fim);
        return new Peca(ini, fim);
    }

    public Peca pecaUniao(Peca p, Peca q, String er) {
        int ini = novoEstado("entrada da peça UNIÃO " + er + ": ainda não escolheu o ramo");
        int fim = novoEstado("saída da peça UNIÃO " + er + ": um dos ramos foi concluído");
        aresta(ini, AFNe.EPS, p.ini);
        aresta(ini, AFNe.EPS, q.ini);
        aresta(p.fim, AFNe.EPS, fim);
        aresta(q.fim, AFNe.EPS, fim);
        return new Peca(ini, fim);
    }

    public Peca pecaConcatenacao(Peca p, Peca q) {
        aresta(p.fim, AFNe.EPS, q.ini);          // liga a saída de P na entrada de Q
        return new Peca(p.ini, q.fim);
    }

    public Peca pecaEstrela(Peca p, String er) {
        int ini = novoEstado("entrada da peça ESTRELA " + er + ": decide entre zero repetições ou começar uma");
        int fim = novoEstado("saída da peça ESTRELA " + er + ": terminou as repetições");
        aresta(ini, AFNe.EPS, p.ini);            // começa uma repetição
        aresta(ini, AFNe.EPS, fim);              // zero repetições
        aresta(p.fim, AFNe.EPS, p.ini);          // outra repetição
        aresta(p.fim, AFNe.EPS, fim);            // para de repetir
        return new Peca(ini, fim);
    }

    // ------------------------------------------------- percorre a árvore da ER
    private Peca montar(NoER no) {
        if (no instanceof NoER.Simbolo) return pecaSimbolo(((NoER.Simbolo) no).c);
        if (no instanceof NoER.Epsilon) return pecaEpsilon();
        if (no instanceof NoER.Uniao) {
            NoER.Uniao u = (NoER.Uniao) no;
            Peca p = montar(u.esq);
            Peca q = montar(u.dir);
            return pecaUniao(p, q, u.texto());
        }
        if (no instanceof NoER.Concatenacao) {
            NoER.Concatenacao c = (NoER.Concatenacao) no;
            Peca p = montar(c.esq);
            Peca q = montar(c.dir);
            return pecaConcatenacao(p, q);
        }
        NoER.Estrela e = (NoER.Estrela) no;
        Peca p = montar(e.filho);
        return pecaEstrela(p, e.texto());
    }

    /** Constrói o AFN-ε completo (com estado inicial q0, um final e o poço). */
    public static AFNe construir(NoER raiz) {
        ConstrutorThompson k = new ConstrutorThompson();
        Peca total = k.montar(raiz);
        return k.finalizar(total);
    }

    /** Renumera os estados em ordem BFS (inicial = q0) e monta o AFNe. */
    private AFNe finalizar(Peca total) {
        int n = descricao.size();
        List<List<AFNe.Aresta>> saidas = new ArrayList<>();
        for (int i = 0; i < n; i++) saidas.add(new ArrayList<AFNe.Aresta>());
        for (AFNe.Aresta a : arestas) saidas.get(a.de).add(a);
        Comparator<AFNe.Aresta> ordem = new Comparator<AFNe.Aresta>() {
            public int compare(AFNe.Aresta x, AFNe.Aresta y) {
                int cx = x.simbolo == AFNe.EPS ? 0 : 1, cy = y.simbolo == AFNe.EPS ? 0 : 1;
                if (cx != cy) return cx - cy;
                if (x.simbolo != y.simbolo) return x.simbolo - y.simbolo;
                return x.para - y.para;
            }
        };
        for (List<AFNe.Aresta> l : saidas) Collections.sort(l, ordem);

        int[] novo = new int[n];
        Arrays.fill(novo, -1);
        int prox = 0;
        ArrayDeque<Integer> fila = new ArrayDeque<>();
        novo[total.ini] = prox++;
        fila.add(total.ini);
        while (!fila.isEmpty()) {
            int q = fila.poll();
            for (AFNe.Aresta a : saidas.get(q)) {
                if (novo[a.para] < 0) { novo[a.para] = prox++; fila.add(a.para); }
            }
        }
        for (int i = 0; i < n; i++) if (novo[i] < 0) novo[i] = prox++;   // (não ocorre em Thompson)

        String[] sig = new String[n];
        for (int i = 0; i < n; i++) sig[novo[i]] = descricao.get(i);
        sig[novo[total.ini]] += "  [ESTADO INICIAL do autômato]";
        sig[novo[total.fim]] += "  [ESTADO FINAL: a ER inteira foi reconhecida]";

        List<AFNe.Aresta> novas = new ArrayList<>();
        for (AFNe.Aresta a : arestas) novas.add(new AFNe.Aresta(novo[a.de], a.simbolo, novo[a.para]));

        TreeSet<Character> sigma = new TreeSet<>();
        sigma.add('a');
        sigma.add('b');
        return new AFNe(n, sigma, novas, novo[total.ini], novo[total.fim], sig);
    }
}
