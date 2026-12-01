@echo off
REM Ejecuta la aplicacion. El driver sqlite-jdbc-x.y.z.jar debe estar en la carpeta lib
cd /d "%~dp0"
java -cp "bin;lib/*" cafeteria.Main
if errorlevel 1 pause
