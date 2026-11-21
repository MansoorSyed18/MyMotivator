@echo off
set "PATH=C:\Program Files\Java\jdk-27\bin;C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.3\plugins\maven-plugin\lib\maven3\bin;C:\Users\smans\.gemini\antigravity\tools\node;%PATH%"
cd /d "C:\Users\smans\.gemini\antigravity\scratch\dailytrack\backend"
mvn.cmd spring-boot:run
