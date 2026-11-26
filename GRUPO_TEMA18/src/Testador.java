import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

/**
 * Roda arquivos de teste. Formato de cada linha:
 *
 *     # comentário
 *     ER (a+b)*b          <- passa a testar esta ER (monta um novo AFN-ε)
 *     abb aceita          <- palavra e resultado esperado (aceita | rejeita)
 *     ε rejeita           <- ε (ou e) = palavra vazia
 *
 * Para cada palavra mostra: esperado, obtido e se bateu. O programa termina com código 1
 * se alguma palavra não bateu.
 */
public class Testador {

    public static boolean executar(List<String> arquivos, boolean verboso, PrintStream out) {
        int total = 0, ok = 0;
        for (String arq : arquivos) {
            out.println();
            out.println("##### Arquivo: " + arq);
            List<String> linhas;
            try {
                linhas = Files.readAllLines(Paths.get(arq), StandardCharsets.UTF_8);
            } catch (Exception e) {
                out.println("  ERRO ao ler o arquivo: " + e.getMessage());
                return false;
            }
            AFNe m = null;
            int numLinha = 0;
            for (String bruta : linhas) {
                numLinha++;
                String linha = bruta.replace("\uFEFF", "").trim();
                if (linha.isEmpty() || linha.charAt(0) == '#') continue;

                if (linha.startsWith("ER ")) {
                    String er = linha.substring(3).trim();
                    try {
                        NoER arvore = ParserER.analisar(er);
                        m = ConstrutorThompson.construir(arvore);
                    } catch (ParserER.ErroSintaxe e) {
                        out.println("  ERRO (linha " + numLinha + "): ER inválida: " + e.getMessage());
                        return false;
                    }
                    out.println();
                    out.println("--- ER: " + er + "   (" + (m.numEstados) + " estados + poço)");
                    out.println(String.format("  %-22s %-10s %-10s %s", "palavra", "esperado", "obtido", "bateu?"));
                    continue;
                }

                int esp = linha.lastIndexOf(' ');
                if (m == null || esp < 0) {
                    out.println("  ERRO (linha " + numLinha + "): esperado 'ER <expressão>' antes das palavras e 'palavra aceita|rejeita'");
                    return false;
                }
                String palavra = linha.substring(0, esp).trim();
                String esperado = linha.substring(esp + 1).trim();
                if (!esperado.equals("aceita") && !esperado.equals("rejeita")) {
                    out.println("  ERRO (linha " + numLinha + "): resultado esperado deve ser aceita ou rejeita");
                    return false;
                }
                Simulador.Resultado r = Simulador.executar(m, palavra);
                String obtido = r.aceita ? "aceita" : "rejeita";
                boolean bateu = obtido.equals(esperado);
                total++;
                if (bateu) ok++;
                out.println(String.format("  %-22s %-10s %-10s %s", "\"" + r.palavraMostrada + "\"", esperado, obtido,
                        bateu ? "OK" : "FALHOU <<<<<<"));
                if (verboso) out.println("      caminho: " + Simulador.caminhoSimples(m, r));
            }
        }
        out.println();
        out.println("=====================================================================");
        out.println("RESUMO: " + total + " palavras testadas | " + ok + " bateram | " + (total - ok) + " falharam");
        out.println(total == ok ? "TODOS OS TESTES PASSARAM" : "HÁ TESTES FALHANDO");
        return total == ok;
    }
}
