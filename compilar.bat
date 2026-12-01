@echo off
REM Compila todo el proyecto en la carpeta bin (Windows)
if not exist bin mkdir bin
dir /s /b src\*.java > fuentes.txt
javac -encoding UTF-8 -d bin @fuentes.txt
if errorlevel 1 (
  echo Error de compilacion.
  exit /b 1
)
del fuentes.txt
echo Compilacion exitosa.
