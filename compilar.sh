#!/bin/sh
# Compila todo el proyecto en la carpeta bin (Linux / macOS)
mkdir -p bin
find src -name "*.java" > fuentes.txt
javac -encoding UTF-8 -d bin @fuentes.txt && rm fuentes.txt && echo "Compilacion exitosa."
