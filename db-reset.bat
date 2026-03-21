@echo off
setlocal

set "ROOT=%~dp0"
set "SCHEMA=%ROOT%DB Setup\base_schema.sql"
set "SEED=%ROOT%DB Setup\seed.sql"
set "MYSQL=mysql"

if not exist "%SCHEMA%" (
	echo Schema file not found: %SCHEMA%
	exit /b 1
)

if not exist "%SEED%" (
	echo Seed file not found: %SEED%
	exit /b 1
)

where %MYSQL% >nul 2>&1
if errorlevel 1 (
	echo mysql client not found on PATH.
	exit /b 1
)

echo Resetting database with base schema...
%MYSQL% -u root -proot --default-character-set=utf8mb4 < "%SCHEMA%"
if errorlevel 1 exit /b 1

echo Loading seed data...
%MYSQL% -u root -proot --default-character-set=utf8mb4 ITP_DB < "%SEED%"
if errorlevel 1 exit /b 1

echo Database reset complete.
exit /b 0
