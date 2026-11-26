# TEMA 18 — Expressão Regular → AFN-ε (ferramenta)

**Integrantes do grupo**

- Thiago Henrique Nunes Antunes

Ferramenta em Java que lê uma expressão regular (ER) na notação da disciplina, **constrói o AFN-ε**
com as peças de união, concatenação e estrela (Aulas 07/08), mostra estados e transições e testa
palavras símbolo por símbolo usando ε-fecho. **Não usa `java.util.regex`** nem funções prontas como
`split`/`matches`/`replaceAll`: a ER é lida por um analisador de descida recursiva escrito à mão.

## Requisitos

Java (JDK) 11 ou superior — precisa do `javac`. Nada mais.

## Como compilar e rodar

Na pasta raiz do projeto (a que contém `src/`):

```sh
mkdir -p out
javac -encoding UTF-8 -d out src/*.java            # Windows: javac -encoding UTF-8 -d out src\*.java
java -Dfile.encoding=UTF-8 -cp out Main "(a+b)*b"   # mostra o AFN-ε e abre o testador de palavras
```

No Windows, se o `ε` aparecer quebrado no terminal, rode antes `chcp 65001`. Em qualquer sistema
você pode digitar **`e`** no lugar de `ε` (na ER e como palavra vazia).

Dentro do programa, digite uma palavra por linha. Comandos: `:afn` (mostra o autômato de novo),
`:nova` (outra ER) e `:sair`. Para cada palavra aparecem os conjuntos de estados ativos a cada
símbolo, o **caminho de estados** (ex.: `q0 → q1 → q3 → q6 → ...`) e **aceita / rejeita**.
Se não passar a ER na linha de comando, o programa pergunta.

## Rodar todos os testes de uma vez

```sh
sh testes/rodar_testes.sh        # Linux/macOS (compila e roda tudo)
testes\rodar_testes.bat          # Windows
sh testes/rodar_testes.sh -v     # com o caminho de estados de cada palavra
```

Para cada palavra o script mostra **esperado, obtido e se bateu** e termina com um resumo
(código de saída 1 se alguma falhar). Arquivos de teste:

| arquivo | conteúdo |
|---|---|
| `testes/obrigatorios.txt` | as 7 palavras obrigatórias do tema, ER `(a+b)*b` |
| `testes/proprios.txt` | 12 aceitas + 12 rejeitadas (bordas), ER `(a+b)*b` |
| `testes/extras.txt` | outras ERs (`a*`, `(ab)*`, `a+b`, `(a+b)*abb`, `a(b+e)a`, `a**`, ...) |

Formato dos arquivos: `ER <expressão>` troca a ER; as demais linhas são `palavra aceita|rejeita`
(`ε` = palavra vazia); linhas com `#` são comentários.

## Diagrama

`docs/diagrama.png` é gerado pelo próprio programa (formato Graphviz):

```sh
java -Dfile.encoding=UTF-8 -cp out Main --dot "(a+b)*b" docs/diagrama.dot
dot -Tpng docs/diagrama.dot -o docs/diagrama.png     # opcional, precisa do Graphviz
```

## A linguagem das ERs

- Símbolos: `a`, `b`, `ε` (ou `e`); operadores: `+` (união), justaposição (concatenação), `*` (estrela) e `( )`.
- Precedência: **estrela > concatenação > união**. Espaços na ER são ignorados.
- Palavras: sobre Σ = {a, b}. Qualquer outro símbolo leva ao poço `qErro`.

## Organização do código (`src/`)

| arquivo | papel |
|---|---|
| `NoER.java` | árvore da ER (símbolo, ε, união, concatenação, estrela) |
| `ParserER.java` | lê a ER respeitando a precedência (sem regex) |
| `ConstrutorThompson.java` | as 5 peças (`pecaSimbolo`, `pecaEpsilon`, `pecaUniao`, `pecaConcatenacao`, `pecaEstrela`) e a montagem do AFN-ε |
| `AFNe.java` | autômato explícito: Q, Σ, δ (tabela), q0, F e o poço `qErro`; ε-fecho |
| `Simulador.java` | simulação símbolo a símbolo, caminho de estados, aceita/rejeita |
| `Testador.java` | roda os arquivos de teste (esperado × obtido) |
| `ExportadorDot.java` | gera o diagrama em Graphviz |
| `Main.java` | linha de comando / modo interativo |

Relatório: `docs/relatorio.pdf`.
