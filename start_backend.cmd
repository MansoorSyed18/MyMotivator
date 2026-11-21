@echo off
set "PATH=C:\Program Files\Java\jdk-27\bin;C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.3\plugins\maven-plugin\lib\maven3\bin;C:\Users\smans\.gemini\antigravity\tools\node;%PATH%"

:: Load local environment variables from .env if present (git-ignored)
if exist "%~dp0.env" (
    for /f "usebackq tokens=1,* delims==" %%A in ("%~dp0.env") do (
        if not "%%A"=="" if not "%%B"=="" set "%%A=%%B"
    )
)

cd /d "%~dp0backend"
mvn.cmd spring-boot:run
