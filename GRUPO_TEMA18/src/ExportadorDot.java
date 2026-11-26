import java.util.*;

/** Gera o diagrama do autômato em Graphviz (DOT), a partir do AFNe construído pelo programa. */
public class ExportadorDot {

    public static String gerar(AFNe m, String er) {
        StringBuilder sb = new StringBuilder();
        sb.append("digraph AFNe {\n");
        sb.append("  rankdir=LR;\n");
        sb.append("  labelloc=\"t\";\n");
        sb.append("  label=\"AFN-\u03b5 (construção de Thompson) para a ER  ").append(er).append("\";\n");
        sb.append("  node [shape=circle, fontname=\"Helvetica\", fontsize=12];\n");
        sb.append("  edge [fontname=\"Helvetica\", fontsize=12];\n");
        sb.append("  __inicio [shape=point, width=0.15];\n");
        sb.append("  __inicio -> ").append(m.nome(m.inicial)).append(";\n");
        for (int i = 0; i < m.numEstados; i++) {
            if (m.finais.contains(i)) sb.append("  ").append(m.nome(i)).append(" [shape=doublecircle];\n");
        }
        sb.append("  qErro [style=dashed, color=gray50, fontcolor=gray50];\n");

        for (int de = 0; de <= m.numEstados; de++) {
            // agrupa os símbolos que vão do mesmo estado para o mesmo destino
            TreeMap<Integer, List<String>> porDestino = new TreeMap<>();
            for (Map.Entry<Character, TreeSet<Integer>> e : m.delta.get(de).entrySet()) {
                for (int para : e.getValue()) {
                    porDestino.computeIfAbsent(para, k -> new ArrayList<String>()).add(String.valueOf(e.getKey()));
                }
            }
            for (Map.Entry<Integer, List<String>> e : porDestino.entrySet()) {
                StringBuilder rot = new StringBuilder();
                for (String s : e.getValue()) { if (rot.length() > 0) rot.append(", "); rot.append(s); }
                String extra = (de == m.erro) ? ", style=dashed, color=gray50, fontcolor=gray50" : "";
                sb.append("  ").append(m.nome(de)).append(" -> ").append(m.nome(e.getKey()))
                  .append(" [label=\"").append(rot).append("\"").append(extra).append("];\n");
            }
        }
        sb.append("}\n");
        return sb.toString();
    }
}
