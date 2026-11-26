#!/bin/sh
# Compila e roda TODAS as palavras de teste (obrigatórias, próprias e extras).
# Mostra, para cada palavra: esperado, obtido e se bateu. Código de saída 1 se algo falhar.
# Opção -v : mostra também o caminho de estados de cada palavra.
cd "$(dirname "$0")/.." || exit 1
mkdir -p out
javac -encoding UTF-8 -d out src/*.java || exit 1
java -Dfile.encoding=UTF-8 -cp out Main --testes "$@" testes/obrigatorios.txt testes/proprios.txt testes/extras.txt
