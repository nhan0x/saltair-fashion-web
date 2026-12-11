@echo off
chcp 65001 >nul
setlocal EnableDelayedExpansion

title SALTAIR - Khoi dong nhanh (Backend + Frontend)
set "ROOT_DIR=%~dp0"
if "%ROOT_DIR:~-1%"=="\" set "ROOT_DIR=%ROOT_DIR:~0,-1%"

set "BE_DIR=%ROOT_DIR%\saltair-backend"
set "FE_DIR=%ROOT_DIR%\saltair-frontend"
set "WAR_FILE=%BE_DIR%\target\saltair.war"
set "FE_PORT=5500"

REM ======================================================================
REM CAU HINH TOMCAT (Neu may ban cai Tomcat o cho khac, dien duong dan vao day)
REM Vi du: set "TOMCAT_HOME=C:\apache-tomcat-11.0.2"
REM ======================================================================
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
            if exist "%%~P\bin\startup.bat" if "!TOMCAT_HOME!"=="" set "TOMCAT_HOME=%%~P"
        )
    )
)

echo ============================================================
echo   SALTAIR - KHOI DONG BACKEND (TOMCAT) VA FRONTEND (:%FE_PORT%)
echo ============================================================
echo.

REM --- 1. Build WAR neu chua co hoac truyen tham so "rebuild" ---
if /i "%~1"=="rebuild" (
    set "NEED_BUILD=1"
) else if not exist "%WAR_FILE%" (
    set "NEED_BUILD=1"
) else (
    set "NEED_BUILD=0"
)

if "%NEED_BUILD%"=="1" (
    echo [1/3] Dang build saltair-backend ^(mvn package -DskipTests^)...
    pushd "%BE_DIR%"
    call mvn package -DskipTests
    if errorlevel 1 (
        popd
        echo.
        echo [LOI] Build Maven that bai. Kiem tra lai JDK 17 va Maven ^(mvn -v^).
        pause
        exit /b 1
    )
    popd
) else (
    echo [1/3] Da co san file WAR: saltair-backend\target\saltair.war
    echo       ^(Muon build lai code Java, chay: start-saltair.bat rebuild^)
)

REM --- 2. Deploy WAR va khoi dong Tomcat ---
if not "%TOMCAT_HOME%"=="" if exist "%TOMCAT_HOME%\bin\startup.bat" (
    echo [2/3] Dang deploy saltair.war va khoi dong Tomcat tai:
    echo       %TOMCAT_HOME%
    copy /y "%WAR_FILE%" "%TOMCAT_HOME%\webapps\saltair.war" >nul
    set "CATALINA_HOME=%TOMCAT_HOME%"
    start "SALTAIR Backend - Tomcat" cmd /k "cd /d "%TOMCAT_HOME%\bin" && call catalina.bat run"
) else (
    echo [2/3] [CANH BAO] Khong tu dong tim thay Tomcat 10/11 tren may!
    echo       - Hay mo file start-saltair.bat va dien duong dan vao dong TOMCAT_HOME=...
    echo       - Hoac bam Run Tomcat trong IntelliJ IDEA cho thu muc saltair-backend.
)

REM --- 3. Khoi dong Frontend Static Server tren cong 5500 ---
echo [3/3] Dang khoi dong Frontend tai http://localhost:%FE_PORT% ...
where python >nul 2>&1
if not errorlevel 1 (
    start "SALTAIR Frontend - Port %FE_PORT%" cmd /k "cd /d "%FE_DIR%" && python -m http.server %FE_PORT%"
    goto :OPEN_BROWSER
)

where py >nul 2>&1
if not errorlevel 1 (
    start "SALTAIR Frontend - Port %FE_PORT%" cmd /k "cd /d "%FE_DIR%" && py -3 -m http.server %FE_PORT%"
    goto :OPEN_BROWSER
)

where npx >nul 2>&1
if not errorlevel 1 (
    start "SALTAIR Frontend - Port %FE_PORT%" cmd /k "cd /d "%FE_DIR%" && npx --yes http-server -p %FE_PORT% -c-1"
    goto :OPEN_BROWSER
)

echo [LOI] Khong tim thay Python hoac Node.js ^(npx^) de chay server Frontend!
echo       Hay cai Python 3 hoac mo thu muc saltair-frontend bang VS Code Live Server.
pause
exit /b 1

:OPEN_BROWSER
echo.
echo Dang cho server khoi dong ^(3 giay^)...
timeout /t 3 /nobreak >nul
start "" "http://localhost:%FE_PORT%/index.html"

echo.
echo ============================================================
echo   SALTAIR DA SAN SANG!
echo   - Trang chu (Storefront): http://localhost:%FE_PORT%/index.html
echo   - Dang nhap             : http://localhost:%FE_PORT%/auth/login.html
echo   - Quan tri (Admin)      : http://localhost:%FE_PORT%/admin/index.html
echo   - Backend API           : http://localhost:8080/saltair/api/home
echo.
echo   De tat tat ca, chay file: stop-saltair.bat
echo ============================================================
echo.
pause
