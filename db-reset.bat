@echo off
setlocal

set "ROOT=%~dp0"
set "SETUP_FILE=%ROOT%DB Setup\complete-setup.sql"
set "MYSQL=mysql"

if not exist "%SETUP_FILE%" (
	echo Setup file not found: %SETUP_FILE%
	exit /b 1
)

where %MYSQL% >nul 2>&1
if errorlevel 1 (
	echo mysql client not found on PATH.
	exit /b 1
)

echo Running complete database setup...
%MYSQL% -u root -proot --default-character-set=utf8mb4 < "%SETUP_FILE%"
if errorlevel 1 exit /b 1

echo Database setup complete.
exit /b 0
