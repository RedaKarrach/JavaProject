# Run the JavaFX Pharmacy Management Application
$ErrorActionPreference = "Stop"

$MVN_PATH = "C:\Users\redan\OneDrive\Bureau\apache-maven-3.9.12-bin\apache-maven-3.9.12\bin\mvn.cmd"
$PROJECT_DIR = "C:\Users\redan\IdeaProjects\ProjetJava-4IIR\java_project_gestionpharmacie"

Write-Host "Starting Pharmacy Management System..." -ForegroundColor Green
Write-Host "Project Directory: $PROJECT_DIR" -ForegroundColor Cyan

Set-Location $PROJECT_DIR

Write-Host "`nRunning Maven JavaFX application..." -ForegroundColor Yellow
& $MVN_PATH javafx:run

