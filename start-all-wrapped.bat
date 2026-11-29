@echo off
setlocal
cd /d "%~dp0"
set "DB_USERNAME=postgres"
set /p DB_PASSWORD=Enter your PostgreSQL password for user postgres: 
set "JWT_SECRET=FynoraLocalDevelopmentSecretKeyChangeMe2026"

echo.
echo Starting Fynora services in separate windows. Ensure database SOAPROJECT exists.
echo Keep these windows open while testing.

start "Fynora Eureka :9000" /D "%~dp0fynora-backend\eurekaserver" cmd /k ".\mvnw.cmd spring-boot:run"
timeout /t 8 /nobreak >nul
start "Fynora Authentication :8081" /D "%~dp0fynora-backend\authenticationservice" cmd /k ".\mvnw.cmd spring-boot:run"
start "Fynora Category :8085" /D "%~dp0fynora-backend\categoryservice" cmd /k ".\mvnw.cmd spring-boot:run"
start "Fynora Expense :8084" /D "%~dp0fynora-backend\expenseservice" cmd /k ".\mvnw.cmd spring-boot:run"
start "Fynora Budget :8086" /D "%~dp0fynora-backend\budgetservice" cmd /k ".\mvnw.cmd spring-boot:run"
start "Fynora Report :8087" /D "%~dp0fynora-backend\reportservice" cmd /k ".\mvnw.cmd spring-boot:run"
timeout /t 5 /nobreak >nul
start "Fynora Gateway :8000" /D "%~dp0fynora-backend\gateway" cmd /k ".\mvnw.cmd spring-boot:run"
start "Fynora ML Service :5001" /D "%~dp0fynora-backend\ml-service" cmd /k "python app.py"
echo.
echo Started launch commands. Check each console for startup errors.
echo Eureka dashboard: http://localhost:9000
echo Gateway: http://localhost:8000/gateway
pause
endlocal
