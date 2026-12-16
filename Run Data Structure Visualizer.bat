@echo off
setlocal
cd /d "%~dp0"

where javac >nul 2>nul
if errorlevel 1 (
    echo.
    echo Java JDK was not found on this computer.
    echo Install a JDK 8 or newer and try again.
    echo.
    pause
    exit /b 1
)

if not exist bin mkdir bin

echo Compiling the Data Structure Visualizer...
javac -encoding UTF-8 -d bin src\*.java
if errorlevel 1 (
    echo.
    echo Compilation failed. Please check the messages above.
    echo.
    pause
    exit /b 1
)

echo Starting the application...
start "" javaw -cp bin ApplicationLauncher
exit /b 0
