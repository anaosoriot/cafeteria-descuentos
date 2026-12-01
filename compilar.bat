@echo off
REM Compila todo el proyecto en la carpeta bin (Windows).
REM Usa rutas relativas: funciona aunque la ruta de la carpeta tenga espacios.
cd /d "%~dp0"
if not exist bin mkdir bin
javac -encoding UTF-8 -d bin -sourcepath src src\cafeteria\Main.java src\cafeteria\pruebas\PruebasLogica.java
if errorlevel 1 (
  echo Error de compilacion.
  pause
  exit /b 1
)
echo Compilacion exitosa.
pause
