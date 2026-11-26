/**
 * Árvore sintática da expressão regular (ER).
 * Cada tipo de nó corresponde a uma "peça" da construção do AFN-ε (Aula 07/08):
 * símbolo, ε, união, concatenação e estrela.
 */
public abstract class NoER {

    /** ER legível correspondente ao nó (usada nas descrições dos estados). */
    public abstract String texto();

    /** Estrutura em notação funcional, para mostrar a precedência aplicada. */
    public abstract String arvore();

    /** Símbolo do alfabeto (a ou b). */
    public static class Simbolo extends NoER {
        public final char c;
        public Simbolo(char c) { this.c = c; }
        public String texto() { return String.valueOf(c); }
        public String arvore() { return "'" + c + "'"; }
    }

    /** A palavra vazia ε. */
    public static class Epsilon extends NoER {
        public String texto() { return "\u03b5"; }
        public String arvore() { return "\u03b5"; }
    }

    /** União: esq + dir. */
    public static class Uniao extends NoER {
        public final NoER esq, dir;
        public Uniao(NoER esq, NoER dir) { this.esq = esq; this.dir = dir; }
        public String texto() { return "(" + esq.texto() + "+" + dir.texto() + ")"; }
        public String arvore() { return "UNIAO(" + esq.arvore() + ", " + dir.arvore() + ")"; }
    }

    /** Concatenação (justaposição): esq dir. */
    public static class Concatenacao extends NoER {
        public final NoER esq, dir;
        public Concatenacao(NoER esq, NoER dir) { this.esq = esq; this.dir = dir; }
        public String texto() { return esq.texto() + dir.texto(); }
        public String arvore() { return "CONCAT(" + esq.arvore() + ", " + dir.arvore() + ")"; }
    }

    /** Estrela de Kleene: filho*. */
    public static class Estrela extends NoER {
        public final NoER filho;
        public Estrela(NoER filho) { this.filho = filho; }
        public String texto() {
            String t = filho.texto();
            if (filho instanceof Concatenacao) t = "(" + t + ")";
            return t + "*";
        }
        public String arvore() { return "ESTRELA(" + filho.arvore() + ")"; }
    }
}
