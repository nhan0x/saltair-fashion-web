@echo off
chcp 65001 >nul
setlocal EnableDelayedExpansion

title SALTAIR - Dung toan bo server
echo ============================================================
echo   DANG DUNG SALTAIR (BACKEND + FRONTEND)
echo ============================================================

REM 1. Dung Frontend tren cong 5500 (va dong cua so)
taskkill /fi "WINDOWTITLE eq SALTAIR Frontend - Port 5500*" /t /f >nul 2>&1
for /f "tokens=5" %%P in ('netstat -ano ^| findstr ":5500 " ^| findstr "LISTENING"') do (
    taskkill /pid %%P /f >nul 2>&1
)
echo [OK] Da dung Frontend ^(cong 5500^).

REM 2. Dung Tomcat Backend
set "TOMCAT_HOME=%CATALINA_HOME%"
if "%TOMCAT_HOME%"=="" (
    for %%D in (
        "C:\apache-tomcat-11*"
        "C:\apache-tomcat-10*"
        "C:\tomcat11*"
        "C:\tomcat*"
        "D:\apache-tomcat-11*"
        "D:\apache-tomcat-10*"
        "C:\Program Files\Apache Software Foundation\Tomcat 11*"
        "C:\Program Files\Apache Software Foundation\Tomcat 10*"
    ) do (
        for /d %%P in (%%~D) do (
            if exist "%%~P\bin\shutdown.bat" if "!TOMCAT_HOME!"=="" set "TOMCAT_HOME=%%~P"
        )
    )
)

if not "%TOMCAT_HOME%"=="" if exist "%TOMCAT_HOME%\bin\shutdown.bat" (
    set "CATALINA_HOME=%TOMCAT_HOME%"
    call "%TOMCAT_HOME%\bin\shutdown.bat" >nul 2>&1
)
taskkill /fi "WINDOWTITLE eq SALTAIR Backend - Tomcat*" /t /f >nul 2>&1
echo [OK] Da dung Backend Tomcat.

echo.
echo Hoan tat!
timeout /t 2 /nobreak >nul
