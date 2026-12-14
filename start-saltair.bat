@echo off
chcp 65001 >nul
setlocal EnableDelayedExpansion

title SALTAIR - Khoi dong nhanh (Backend + Frontend)
set "ROOT_DIR=%~dp0"
if "%ROOT_DIR:~-1%"=="\" set "ROOT_DIR=%ROOT_DIR:~0,-1%"

set "BE_DIR=%ROOT_DIR%\saltair-backend"
set "FE_DIR=%ROOT_DIR%\saltair-frontend"
set "WAR_FILE=%BE_DIR%\target\saltair.war"
set "DB_PROP=%BE_DIR%\src\main\resources\db.properties"
set "DB_PROP_EXAMPLE=%BE_DIR%\src\main\resources\db.properties.example"
set "LOCAL_TOMCAT_DIR=%ROOT_DIR%\.tomcat"
set "TOMCAT_FALLBACK_VER=11.0.5"
set "FE_PORT=5500"
set "BE_PORT=8080"

echo ============================================================
echo   SALTAIR - KHOI DONG NHANH TREN WINDOWS (BE + FE)
echo ============================================================
echo.

REM --- 0. Tu dong tim JAVA_HOME neu chua cai bien moi truong ---
if "%JAVA_HOME%"=="" (
    for /f "delims=" %%J in ('where java 2^>nul') do (
        if "!JAVA_HOME!"=="" (
            for %%P in ("%%~dpJ..") do set "JAVA_HOME=%%~fP"
        )
    )
)
if not "%JAVA_HOME%"=="" (
    echo [OK] JAVA_HOME: %JAVA_HOME%
) else (
    echo [LOI] Khong tim thay Java ^(JDK 17+^). Hay cai JDK 17 va them vao PATH.
    pause
    exit /b 1
)

REM --- 1. Kiem tra MySQL (cong 3306) ---
set "MYSQL_UP=0"
for /f "tokens=5" %%P in ('netstat -ano 2^>nul ^| findstr ":3306 " ^| findstr "LISTENING"') do set "MYSQL_UP=1"
if "%MYSQL_UP%"=="1" (
    echo [1/5] MySQL dang chay san ^(cong 3306^).
) else (
    echo [1/5] Cong MySQL 3306 chua mo. Dang thu khoi dong dich vu MySQL...
    net start MySQL80 >nul 2>&1 || net start MySQL >nul 2>&1
    ping -n 3 127.0.0.1 >nul
    for /f "tokens=5" %%P in ('netstat -ano 2^>nul ^| findstr ":3306 " ^| findstr "LISTENING"') do set "MYSQL_UP=1"
    if "!MYSQL_UP!"=="1" (
        echo       Da khoi dong MySQL thanh cong!
    ) else (
        echo       [CANH BAO] Chua thay MySQL chay o cong 3306.
        echo       Hay mo MySQL80 / XAMPP / Laragon truoc khi dang nhap!
    )
)

REM --- 1b. Tu dong tao db.properties neu moi clone repo ---
if not exist "%DB_PROP%" if exist "%DB_PROP_EXAMPLE%" (
    copy /y "%DB_PROP_EXAMPLE%" "%DB_PROP%" >nul
    echo [INFO] Da tu dong tao saltair-backend\src\main\resources\db.properties tu file mau.
    echo        Neu MySQL may ban co mat khau, hay sua db.password trong file nay roi chay:
    echo        start-saltair.bat rebuild
)

REM --- 2. Build WAR neu chua co hoac truyen tham so "rebuild" ---
set "NEED_BUILD=0"
if /i "%~1"=="rebuild" set "NEED_BUILD=1"
if not exist "%WAR_FILE%" set "NEED_BUILD=1"

if "%NEED_BUILD%"=="1" (
    where mvn >nul 2>&1
    if errorlevel 1 (
        echo [LOI] Khong tim thay Maven ^(mvn^). Hay cai Apache Maven va them vao PATH.
        pause
        exit /b 1
    )
    echo [2/5] Dang build saltair-backend ^(mvn package -DskipTests^)...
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
    echo [2/5] Da co san file WAR: saltair-backend\target\saltair.war
    echo       ^(Muon build lai code Java, chay: start-saltair.bat rebuild^)
)

REM --- 2b. Tu dong nap du lieu thong ke demo vao MySQL (chi nap 1 lan neu chua co; truyen "reseed" de nap lai) ---
set "SEED_SRC=%BE_DIR%\sql\SeedDemoAnalytics.java"
set "MYSQL_JAR="
for %%J in ("%BE_DIR%\target\saltair\WEB-INF\lib\mysql-connector-j-*.jar") do (
    if "!MYSQL_JAR!"=="" set "MYSQL_JAR=%%~fJ"
)
if exist "%SEED_SRC%" if not "%MYSQL_JAR%"=="" (
    set "SEED_OUT=%TEMP%\saltair-seed"
    if not exist "!SEED_OUT!" mkdir "!SEED_OUT!"
    set "SEED_FLAG="
    if /i "%~1"=="reseed" set "SEED_FLAG=--force"
    javac -encoding UTF-8 -cp "%MYSQL_JAR%" -d "!SEED_OUT!" "%SEED_SRC%" >nul 2>&1
    if not errorlevel 1 (
        java -Dfile.encoding=UTF-8 -cp "!SEED_OUT!;%MYSQL_JAR%" SeedDemoAnalytics !SEED_FLAG! "%DB_PROP%"
    )
)

REM --- 3. Tu dong tim Tomcat 10/11 tren may ---
set "TOMCAT_HOME=%CATALINA_HOME%"
if not "%TOMCAT_HOME%"=="" if not exist "%TOMCAT_HOME%\bin\catalina.bat" set "TOMCAT_HOME="

if "%TOMCAT_HOME%"=="" (
    for /f "delims=" %%C in ('where catalina.bat 2^>nul') do (
        if "!TOMCAT_HOME!"=="" (
            for %%P in ("%%~dpC..") do set "TOMCAT_HOME=%%~fP"
        )
    )
)

if "%TOMCAT_HOME%"=="" (
    for /d %%P in (
        "%LOCAL_TOMCAT_DIR%\apache-tomcat-11*"
        "%LOCAL_TOMCAT_DIR%\apache-tomcat-10*"
        "%USERPROFILE%\tools\apache-tomcat-11*"
        "%USERPROFILE%\tools\apache-tomcat-10*"
        "%USERPROFILE%\tools\tomcat*"
        "%USERPROFILE%\apache-tomcat-11*"
        "%USERPROFILE%\apache-tomcat-10*"
        "%USERPROFILE%\tomcat*"
        "%USERPROFILE%\Downloads\apache-tomcat-11*"
        "%USERPROFILE%\Downloads\apache-tomcat-10*"
        "%USERPROFILE%\Desktop\apache-tomcat-11*"
        "%USERPROFILE%\Desktop\apache-tomcat-10*"
        "C:\apache-tomcat-11*"
        "C:\apache-tomcat-10*"
        "C:\tomcat11*"
        "C:\tomcat10*"
        "C:\tomcat*"
        "C:\tools\apache-tomcat-11*"
        "C:\tools\apache-tomcat-10*"
        "D:\apache-tomcat-11*"
        "D:\apache-tomcat-10*"
        "D:\tomcat11*"
        "D:\tomcat10*"
        "D:\tomcat*"
        "D:\tools\apache-tomcat-11*"
        "D:\tools\apache-tomcat-10*"
        "C:\Program Files\Apache Software Foundation\Tomcat 11*"
        "C:\Program Files\Apache Software Foundation\Tomcat 10*"
        "C:\Program Files\apache-tomcat-11*"
        "C:\Program Files\apache-tomcat-10*"
        "%LOCALAPPDATA%\Programs\apache-tomcat-11*"
        "%LOCALAPPDATA%\Programs\apache-tomcat-10*"
    ) do (
        if exist "%%~P\bin\catalina.bat" if "!TOMCAT_HOME!"=="" set "TOMCAT_HOME=%%~P"
    )
)

REM --- 3b. Neu may chua cai Tomcat, tu dong tai ban Tomcat 11 portable vao .tomcat/ ---
if "%TOMCAT_HOME%"=="" (
    echo [3/5] Chua tim thay Tomcat 10/11 tren may.
    echo       Dang tu dong tai Apache Tomcat %TOMCAT_FALLBACK_VER% ^(chi tai 1 lan vao thu muc .tomcat^)...
    if not exist "%LOCAL_TOMCAT_DIR%" mkdir "%LOCAL_TOMCAT_DIR%"
    set "TOMCAT_ZIP=%LOCAL_TOMCAT_DIR%\apache-tomcat-%TOMCAT_FALLBACK_VER%.zip"
    set "TOMCAT_URL=https://archive.apache.org/dist/tomcat/tomcat-11/v%TOMCAT_FALLBACK_VER%/bin/apache-tomcat-%TOMCAT_FALLBACK_VER%.zip"
    powershell -NoProfile -ExecutionPolicy Bypass -Command ^
        "try { [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -Uri '!TOMCAT_URL!' -OutFile '!TOMCAT_ZIP!' -UseBasicParsing; Expand-Archive -Path '!TOMCAT_ZIP!' -DestinationPath '%LOCAL_TOMCAT_DIR%' -Force; Remove-Item '!TOMCAT_ZIP!' -Force } catch { Write-Error $_; exit 1 }"
    if not errorlevel 1 (
        if exist "%LOCAL_TOMCAT_DIR%\apache-tomcat-%TOMCAT_FALLBACK_VER%\bin\catalina.bat" (
            set "TOMCAT_HOME=%LOCAL_TOMCAT_DIR%\apache-tomcat-%TOMCAT_FALLBACK_VER%"
        )
    )
)

if "%TOMCAT_HOME%"=="" (
    echo [LOI] Khong tim thay va khong tai duoc Tomcat 10/11!
    echo       Hay cai Tomcat 11 roi dat bien moi truong CATALINA_HOME hoac giai nen vao C:\apache-tomcat-11.x
    pause
    exit /b 1
)

REM --- 4. Dung Tomcat cu (neu dang chay), deploy WAR sach se va khoi dong Tomcat ---
echo [3/5] Dang deploy saltair.war va khoi dong Tomcat tai:
echo       %TOMCAT_HOME%

set "CATALINA_HOME=%TOMCAT_HOME%"
set "CATALINA_BASE=%TOMCAT_HOME%"

REM Tat instance Tomcat cu tren cong 8080 neu co
taskkill /fi "WINDOWTITLE eq SALTAIR Backend - Tomcat*" /t /f >nul 2>&1
for /f "tokens=5" %%P in ('netstat -ano 2^>nul ^| findstr ":%BE_PORT% " ^| findstr "LISTENING"') do (
    taskkill /pid %%P /f >nul 2>&1
)
ping -n 2 127.0.0.1 >nul

if exist "%TOMCAT_HOME%\webapps\saltair" rmdir /s /q "%TOMCAT_HOME%\webapps\saltair" >nul 2>&1
if exist "%TOMCAT_HOME%\webapps\saltair.war" del /f /q "%TOMCAT_HOME%\webapps\saltair.war" >nul 2>&1
copy /y "%WAR_FILE%" "%TOMCAT_HOME%\webapps\saltair.war" >nul
if errorlevel 1 (
    echo [LOI] Khong copy duoc saltair.war vao %TOMCAT_HOME%\webapps\
    pause
    exit /b 1
)

start "SALTAIR Backend - Tomcat" cmd /k "set JAVA_HOME=%JAVA_HOME%&& set CATALINA_HOME=%TOMCAT_HOME%&& set CATALINA_BASE=%TOMCAT_HOME%&& cd /d "%TOMCAT_HOME%\bin" && call catalina.bat run"

REM --- 5. Khoi dong Frontend Static Server tren cong 5500 ---
echo [4/5] Dang khoi dong Frontend tai http://localhost:%FE_PORT% ...

REM Dung server Frontend cu tren cong 5500 neu dang chay
taskkill /fi "WINDOWTITLE eq SALTAIR Frontend - Port %FE_PORT%*" /t /f >nul 2>&1
for /f "tokens=5" %%P in ('netstat -ano 2^>nul ^| findstr ":%FE_PORT% " ^| findstr "LISTENING"') do (
    taskkill /pid %%P /f >nul 2>&1
)
ping -n 2 127.0.0.1 >nul

set "FE_STARTED=0"
where python >nul 2>&1
if not errorlevel 1 (
    start "SALTAIR Frontend - Port %FE_PORT%" cmd /k "cd /d "%FE_DIR%" && python -m http.server %FE_PORT%"
    set "FE_STARTED=1"
)

if "%FE_STARTED%"=="0" (
    where py >nul 2>&1
    if not errorlevel 1 (
        start "SALTAIR Frontend - Port %FE_PORT%" cmd /k "cd /d "%FE_DIR%" && py -3 -m http.server %FE_PORT%"
        set "FE_STARTED=1"
    )
)

if "%FE_STARTED%"=="0" (
    where npx >nul 2>&1
    if not errorlevel 1 (
        start "SALTAIR Frontend - Port %FE_PORT%" cmd /k "cd /d "%FE_DIR%" && npx --yes http-server -p %FE_PORT% -c-1"
        set "FE_STARTED=1"
    )
)

if "%FE_STARTED%"=="0" (
    echo [LOI] Khong tim thay Python hoac Node.js ^(npx^) de chay server Frontend!
    echo       Hay cai Python 3 hoac Node.js, hoac mo saltair-frontend bang VS Code Live Server.
    pause
    exit /b 1
)

REM --- Cho Backend API san sang (toi da 40 giay do file WAR lon) ---
echo [5/5] Dang cho Backend Tomcat giai nen WAR va san sang ^(toi da 40 giay^)...
set "API_READY=0"
for /l %%I in (1,1,40) do (
    if "!API_READY!"=="0" (
        for /f %%S in ('curl -s -o nul -w "%%{http_code}" http://localhost:%BE_PORT%/saltair/api/home 2^>nul') do (
            if "%%S"=="200" set "API_READY=1"
        )
        if "!API_READY!"=="0" ping -n 2 127.0.0.1 >nul
    )
)

echo.
if "%API_READY%"=="1" (
    echo [OK] Backend API da san sang tai http://localhost:%BE_PORT%/saltair/api/home
) else (
    echo [CANH BAO] Backend Tomcat khoi dong cham hon du kien hoac gap loi.
    echo            Hay xem cua so "SALTAIR Backend - Tomcat" de kiem tra log!
)

start "" "http://localhost:%FE_PORT%/index.html"

echo.
echo ============================================================
echo   SALTAIR DA SAN SANG!
echo   - Trang chu (Storefront): http://localhost:%FE_PORT%/index.html
echo   - Dang nhap             : http://localhost:%FE_PORT%/auth/login.html
echo   - Quan tri (Admin)      : http://localhost:%FE_PORT%/admin/index.html
echo   - Backend API           : http://localhost:%BE_PORT%/saltair/api/home
echo.
echo   De tat tat ca, chay file: stop-saltair.bat
echo ============================================================
echo.
pause
