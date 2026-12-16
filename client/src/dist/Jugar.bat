@echo off
setlocal
cd /d "%~dp0"
if defined JAVA_HOME (
    "%JAVA_HOME%\bin\java.exe" -cp "lib\*" dev.erizo.firewall.client.DesktopLauncher
) else (
    java.exe -cp "lib\*" dev.erizo.firewall.client.DesktopLauncher
)
if errorlevel 1 (
    echo No se pudo iniciar el juego. Verifica que Java 21 este instalado.
    pause
)
