@echo off
echo ========================================
echo Pharmacy Management System - Launcher
echo ========================================
echo.

set MVN_HOME=C:\Users\redan\OneDrive\Bureau\apache-maven-3.9.12-bin\apache-maven-3.9.12
set PROJECT_DIR=C:\Users\redan\IdeaProjects\ProjetJava-4IIR\java_project_gestionpharmacie

cd /d "%PROJECT_DIR%"

echo Cleaning and compiling project...
echo.
"%MVN_HOME%\bin\mvn.cmd" clean compile

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ERROR: Compilation failed!
    pause
    exit /b 1
)

echo.
echo ========================================
echo Starting JavaFX Application...
echo ========================================
echo.

"%MVN_HOME%\bin\mvn.cmd" javafx:run

pause

