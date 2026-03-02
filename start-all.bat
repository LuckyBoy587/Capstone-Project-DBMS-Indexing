@echo off
setlocal enabledelayedexpansion

cd /d "%~dp0"

echo.
echo ============================================
echo Killing existing processes on ports...
echo ============================================
echo.

REM Kill process on port 3000 (Frontend)
echo Killing port 5173 (Frontend)...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":5173"') do taskkill /pid %%a /f 2>nul

REM Kill process on port 8080 (Backend)
echo Killing port 8080 (Backend)...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":8080"') do taskkill /pid %%a /f 2>nul

echo.
echo ============================================
echo Setting up Database (MySQL)...
echo ============================================
echo.

REM Update with your MySQL credentials if different
set DB_USER=root
set DB_PASS=root

echo Running base_schema.sql...
mysql -u%DB_USER% -p%DB_PASS% < "DB Setup\base_schema.sql"

echo Running seed.sql...
mysql -u%DB_USER% -p%DB_PASS% < "DB Setup\seed.sql"

echo.
echo ============================================
echo Starting Backend (Spring Boot)...
echo ============================================
echo.

cd InternshipTrainingPlacement
start cmd /k "mvnw.cmd spring-boot:run"

REM Wait for backend to start

echo.
echo ============================================
echo Starting Frontend (Vite Dev Server)...
echo ============================================
echo.

cd ..\frontend
call npm install
start cmd /k "npm run dev"

cd ..

echo.
echo ============================================
echo Services starting in separate windows...
echo Backend: http://localhost:8080
echo Frontend: http://localhost:5173
echo ============================================
echo.

exit /b 0
