@echo off
echo Starting Fynora AI Budget Forecasting Service (Random Forest Regressor)...
set PORT=5001
"C:\Program Files\PostgreSQL\18\pgAdmin 4\python\python.exe" app.py
if %ERRORLEVEL% NEQ 0 (
    python app.py
)
pause
