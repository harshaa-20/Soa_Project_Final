@echo off
setlocal
cd /d "%~dp0"
echo Running tests for Authentication Service...
cd fynora-backend\authenticationservice && mvn test
if errorlevel 1 goto failed
cd ..\categoryservice && mvn test
if errorlevel 1 goto failed
cd ..\..
echo Test runs completed successfully.
pause
exit /b 0
:failed
echo One or more test runs failed. Read the Maven output above.
pause
exit /b 1
