import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * TEMA 18 — Expressão Regular -> AFN-ε.
 *
 * Uso:
 *   java Main                        pergunta a ER e depois testa palavras
 *   java Main "(a+b)*b"              usa a ER dada e testa palavras
 *   java Main --testes arq1 [arq2..] roda arquivos de teste (opção -v mostra os caminhos)
 *   java Main --dot "(a+b)*b" [arq]  gera o diagrama em Graphviz (stdout ou arquivo)
 */
public class Main {

    static PrintStream out;

    public static void main(String[] args) throws Exception {
        out = new PrintStream(new FileOutputStream(FileDescriptor.out), true, "UTF-8");

        if (args.length > 0 && args[0].equals("--testes")) {
            boolean verboso = false;
            List<String> arquivos = new ArrayList<>();
            for (int i = 1; i < args.length; i++) {
                if (args[i].equals("-v")) verboso = true; else arquivos.add(args[i]);
            }
            if (arquivos.isEmpty()) { ajuda(); System.exit(2); }
            System.exit(Testador.executar(arquivos, verboso, out) ? 0 : 1);
        }

        if (args.length > 0 && args[0].equals("--dot")) {
            if (args.length < 2) { ajuda(); System.exit(2); }
            AFNe m = montar(args[1], false);
            if (m == null) System.exit(1);
            String dot = ExportadorDot.gerar(m, args[1]);
            if (args.length >= 3) {
                Files.write(Paths.get(args[2]), dot.getBytes(StandardCharsets.UTF_8));
                out.println("Diagrama DOT gravado em " + args[2]);
            } else {
                out.print(dot);
            }
            return;
        }

        if (args.length > 0 && (args[0].equals("-h") || args[0].equals("--ajuda"))) { ajuda(); return; }

        BufferedReader in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        String er = null;
        if (args.length > 0) {
            StringBuilder sb = new StringBuilder();
            for (String a : args) sb.append(a);
            er = sb.toString();
        }
        interativo(in, er);
    }

    static void ajuda() {
        out.println("Uso:");
        out.println("  java -cp out Main                          (pergunta a ER)");
        out.println("  java -cp out Main \"(a+b)*b\"                (usa a ER informada)");
        out.println("  java -cp out Main --testes [-v] arq...     (roda arquivos de teste)");
        out.println("  java -cp out Main --dot \"(a+b)*b\" [saida]  (gera o diagrama em DOT)");
    }

    /** Lê/valida a ER, constrói o AFN-ε e o mostra. Devolve null se a ER for inválida. */
    static AFNe montar(String er) { return montar(er, true); }

    static AFNe montar(String er, boolean mostrar) {
        try {
            NoER arvore = ParserER.analisar(er);
            AFNe m = ConstrutorThompson.construir(arvore);
            if (mostrar) m.imprimir(out, er, arvore.arvore());
            return m;
        } catch (ParserER.ErroSintaxe e) {
            out.println("ER inválida: " + e.getMessage());
            return null;
        }
    }

    static void interativo(BufferedReader in, String erInicial) throws IOException {
        AFNe m = null;
        String er = erInicial;
        while (true) {
            while (m == null) {
                if (er == null) {
                    out.print("Digite a ER (alfabeto a b; operadores + * ( ); \u03b5 pode ser digitado como e): ");
                    out.flush();
                    er = in.readLine();
                    if (er == null) return;
                }
                m = montar(er.trim());
                if (m == null) er = null;
            }
            out.println();
            out.println("Digite palavras (\u03b5 ou e = palavra vazia). Comandos: :afn  :nova  :sair");
            while (true) {
                out.print("palavra> ");
                out.flush();
                String linha = in.readLine();
                if (linha == null) return;
                linha = linha.trim();
                if (linha.isEmpty()) continue;
                if (linha.equals(":sair")) return;
                if (linha.equals(":afn")) { m.imprimir(out, er, ParserER_texto(er)); continue; }
                if (linha.equals(":nova")) { m = null; er = null; break; }
                Simulador.imprimir(out, m, Simulador.executar(m, linha));
            }
        }
    }

    private static String ParserER_texto(String er) {
        try { return ParserER.analisar(er).arvore(); } catch (ParserER.ErroSintaxe e) { return "?"; }
    }
}
