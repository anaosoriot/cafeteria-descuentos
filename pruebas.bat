@echo off
REM Ejecuta las pruebas de la logica de descuentos (sin JUnit)
cd /d "%~dp0"
java -cp bin cafeteria.pruebas.PruebasLogica
pause
