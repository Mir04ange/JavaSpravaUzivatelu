@echo off
setlocal
cd /d "%~dp0"

where java >nul 2>nul
if errorlevel 1 (
    echo Java was not found. Install JDK 21 or newer and add it to PATH.
    pause
    exit /b 1
)

where mvn >nul 2>nul
if errorlevel 1 (
    echo Maven was not found. Install Maven and add it to PATH.
    pause
    exit /b 1
)

echo Building and starting the JavaFX application...
call mvn javafx:run
set "exitCode=%ERRORLEVEL%"

if not "%exitCode%"=="0" (
    echo.
    echo The application could not be started. See the error above.
    pause
)

exit /b %exitCode%
