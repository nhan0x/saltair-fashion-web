@echo off
chcp 65001 >nul
setlocal EnableDelayedExpansion

title SALTAIR - Dung toan bo server
set "ROOT_DIR=%~dp0"
if "%ROOT_DIR:~-1%"=="\" set "ROOT_DIR=%ROOT_DIR:~0,-1%"
set "LOCAL_TOMCAT_DIR=%ROOT_DIR%\.tomcat"

echo ============================================================
echo   DANG DUNG SALTAIR (BACKEND + FRONTEND)
echo ============================================================

REM 1. Dung Frontend tren cong 5500 (va dong cua so)
taskkill /fi "WINDOWTITLE eq SALTAIR Frontend - Port 5500*" /t /f >nul 2>&1
for /f "tokens=5" %%P in ('netstat -ano 2^>nul ^| findstr ":5500 " ^| findstr "LISTENING"') do (
    taskkill /pid %%P /f >nul 2>&1
)
echo [OK] Da dung Frontend ^(cong 5500^).

REM 2. Dung Tomcat Backend (cong 8080 va cua so)
set "TOMCAT_HOME=%CATALINA_HOME%"
if not "%TOMCAT_HOME%"=="" if not exist "%TOMCAT_HOME%\bin\shutdown.bat" set "TOMCAT_HOME="

if "%TOMCAT_HOME%"=="" (
    for /d %%P in (
        "%LOCAL_TOMCAT_DIR%\apache-tomcat-11*"
        "%LOCAL_TOMCAT_DIR%\apache-tomcat-10*"
        "%USERPROFILE%\tools\apache-tomcat-11*"
        "%USERPROFILE%\tools\apache-tomcat-10*"
        "%USERPROFILE%\tools\tomcat*"
        "%USERPROFILE%\apache-tomcat-11*"
        "%USERPROFILE%\apache-tomcat-10*"
        "%USERPROFILE%\Downloads\apache-tomcat-11*"
        "%USERPROFILE%\Downloads\apache-tomcat-10*"
        "C:\apache-tomcat-11*"
        "C:\apache-tomcat-10*"
        "C:\tomcat11*"
        "C:\tomcat*"
        "D:\apache-tomcat-11*"
        "D:\apache-tomcat-10*"
        "C:\Program Files\Apache Software Foundation\Tomcat 11*"
        "C:\Program Files\Apache Software Foundation\Tomcat 10*"
    ) do (
        if exist "%%~P\bin\shutdown.bat" if "!TOMCAT_HOME!"=="" set "TOMCAT_HOME=%%~P"
    )
)

if not "%TOMCAT_HOME%"=="" if exist "%TOMCAT_HOME%\bin\shutdown.bat" (
    set "CATALINA_HOME=%TOMCAT_HOME%"
    set "CATALINA_BASE=%TOMCAT_HOME%"
    call "%TOMCAT_HOME%\bin\shutdown.bat" >nul 2>&1
)
taskkill /fi "WINDOWTITLE eq SALTAIR Backend - Tomcat*" /t /f >nul 2>&1
for /f "tokens=5" %%P in ('netstat -ano 2^>nul ^| findstr ":8080 " ^| findstr "LISTENING"') do (
    taskkill /pid %%P /f >nul 2>&1
)
echo [OK] Da dung Backend Tomcat ^(cong 8080^).

echo.
echo Hoan tat!
timeout /t 2 /nobreak >nul
