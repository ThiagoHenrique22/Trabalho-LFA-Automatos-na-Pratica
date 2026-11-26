@echo off
REM Compila e roda TODAS as palavras de teste (Windows).
cd /d "%~dp0\.."
if not exist out mkdir out
javac -encoding UTF-8 -d out src\*.java
if errorlevel 1 exit /b 1
chcp 65001 >nul
java -Dfile.encoding=UTF-8 -cp out Main --testes %* testes\obrigatorios.txt testes\proprios.txt testes\extras.txt
