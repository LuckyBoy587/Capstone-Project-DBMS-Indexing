@echo off
setlocal enabledelayedexpansion

cd /d "%~dp0"

echo.
echo ============================================
echo Killing existing processes on ports...
echo ============================================
echo.

REM Kill process on port 5173 (Frontend)
echo Killing port 5173 (Frontend)...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":5173" ^| findstr "LISTENING"') do (
    echo Killing PID %%a
    taskkill /PID %%a /F >nul 2>&1
)

REM Kill process on port 8080 (Backend)
echo Killing port 8080 (Backend)...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":8080" ^| findstr "LISTENING"') do (
    echo Killing PID %%a
    taskkill /PID %%a /F >nul 2>&1
)

timeout /t 2 >nul


echo.
echo ============================================
echo Starting Frontend (Vite Dev Server)...
echo ============================================
echo.

cd frontend
call npm install
start "Frontend" cmd /k "npm run dev"


echo.
echo ============================================
echo Starting Backend (Spring Boot)...
echo ============================================
echo.

cd ..\InternshipTrainingPlacement
start "Backend" cmd /k "mvnw.cmd spring-boot:run"

cd ..

echo.
echo ============================================
echo Services running:
echo Backend:  http://localhost:8080
echo Frontend: http://localhost:5173
echo ============================================
echo.

exit /b 0