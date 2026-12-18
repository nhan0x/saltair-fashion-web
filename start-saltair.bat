@echo off
chcp 65001 >nul
setlocal EnableDelayedExpansion

title SALTAIR - Khoi dong nhanh (Backend + Frontend + Dong bo CSDL)
set "ROOT_DIR=%~dp0"
if "%ROOT_DIR:~-1%"=="\" set "ROOT_DIR=%ROOT_DIR:~0,-1%"

set "BE_DIR=%ROOT_DIR%\saltair-backend"
set "FE_DIR=%ROOT_DIR%\saltair-frontend"
set "WAR_FILE=%BE_DIR%\target\saltair.war"
set "DB_PROP=%BE_DIR%\src\main\resources\db.properties"
set "DB_PROP_EXAMPLE=%BE_DIR%\src\main\resources\db.properties.example"
set "SQL_FILE=%BE_DIR%\sql\saltair.sql"
set "SEED_SRC=%BE_DIR%\sql\SeedDemoAnalytics.java"
set "LOCAL_TOMCAT_DIR=%ROOT_DIR%\.tomcat"
set "LOCAL_MAVEN_DIR=%ROOT_DIR%\.maven"
set "TOMCAT_FALLBACK_VER=11.0.5"
set "MAVEN_FALLBACK_VER=3.9.9"
set "FE_PORT=5500"
set "BE_PORT=8080"

echo ============================================================
echo   SALTAIR - KHOI DONG NHANH TREN WINDOWS (BE + FE + DB SYNC)
echo ============================================================
echo.

REM --- 0. Tu dong tim JDK (JAVA_HOME -> PATH -> thu muc cai dat pho bien / IntelliJ .jdks) ---
if not "%JAVA_HOME%"=="" if not exist "%JAVA_HOME%\bin\javac.exe" set "JAVA_HOME="

if "%JAVA_HOME%"=="" (
    for /f "delims=" %%J in ('where javac 2^>nul') do (
        if "!JAVA_HOME!"=="" (
            for %%P in ("%%~dpJ..") do set "JAVA_HOME=%%~fP"
        )
    )
)

if "%JAVA_HOME%"=="" (
    for /f "delims=" %%J in ('where java 2^>nul') do (
        if "!JAVA_HOME!"=="" (
            for %%P in ("%%~dpJ..") do (
                if exist "%%~fP\bin\javac.exe" set "JAVA_HOME=%%~fP"
            )
        )
    )
)

if "%JAVA_HOME%"=="" (
    for /d %%D in (
        "C:\Program Files\Java\jdk-2*"
        "C:\Program Files\Java\jdk-17*"
        "C:\Program Files\Eclipse Adoptium\jdk-2*"
        "C:\Program Files\Eclipse Adoptium\jdk-17*"
        "C:\Program Files\Microsoft\jdk-2*"
        "C:\Program Files\Microsoft\jdk-17*"
        "C:\Program Files\Zulu\zulu-2*"
        "C:\Program Files\Zulu\zulu-17*"
        "C:\Program Files\Amazon Corretto\jdk2*"
        "C:\Program Files\Amazon Corretto\jdk17*"
        "%USERPROFILE%\.jdks\*"
    ) do (
        if exist "%%~D\bin\javac.exe" if "!JAVA_HOME!"=="" set "JAVA_HOME=%%~D"
    )
)

if not "%JAVA_HOME%"=="" (
    set "PATH=%JAVA_HOME%\bin;%PATH%"
    echo [OK] JAVA_HOME: %JAVA_HOME%
) else (
    echo [LOI] Khong tim thay JDK 17+. Hay cai JDK 17+ ^(Adoptium/Oracle/Microsoft^) roi chay lai.
    pause
    exit /b 1
)

REM --- 1. Kiem tra & tu dong khoi dong MySQL (cong 3306) ---
set "MYSQL_UP=0"
for /f "tokens=5" %%P in ('netstat -ano 2^>nul ^| findstr ":3306 " ^| findstr "LISTENING"') do set "MYSQL_UP=1"
if "%MYSQL_UP%"=="1" (
    echo [1/6] MySQL dang chay san ^(cong 3306^).
) else (
    echo [1/6] Cong MySQL 3306 chua mo. Dang thu tu dong khoi dong MySQL...
    net start MySQL80 >nul 2>&1 || net start MySQL84 >nul 2>&1 || net start MySQL90 >nul 2>&1 || net start MySQL >nul 2>&1 || net start MariaDB >nul 2>&1
    for /f "delims=" %%S in ('powershell -NoProfile -ExecutionPolicy Bypass -Command "Get-Service | Where-Object { ($_.Name -match 'mysql|mariadb') -and ($_.Status -ne 'Running') } | Select-Object -ExpandProperty Name" 2^>nul') do (
        net start "%%S" >nul 2>&1
    )
    ping -n 3 127.0.0.1 >nul
    for /f "tokens=5" %%P in ('netstat -ano 2^>nul ^| findstr ":3306 " ^| findstr "LISTENING"') do set "MYSQL_UP=1"

    REM Fallback: tu khoi dong XAMPP hoac Laragon MySQL neu may cai san
    if "!MYSQL_UP!"=="0" (
        if exist "C:\xampp\mysql\bin\mysqld.exe" (
            echo       Dang khoi dong MySQL tu XAMPP...
            start "" /b "C:\xampp\mysql\bin\mysqld.exe" --defaults-file="C:\xampp\mysql\bin\my.ini" --standalone
            ping -n 4 127.0.0.1 >nul
        ) else (
            for /d %%M in ("C:\laragon\bin\mysql\mysql-*") do (
                if exist "%%~M\bin\mysqld.exe" if "!MYSQL_UP!"=="0" (
                    echo       Dang khoi dong MySQL tu Laragon...
                    start "" /b "%%~M\bin\mysqld.exe" --standalone
                    ping -n 4 127.0.0.1 >nul
                )
            )
        )
        for /f "tokens=5" %%P in ('netstat -ano 2^>nul ^| findstr ":3306 " ^| findstr "LISTENING"') do set "MYSQL_UP=1"
    )

    if "!MYSQL_UP!"=="1" (
        echo       Da khoi dong MySQL thanh cong!
    ) else (
        echo       [CANH BAO] Chua thay MySQL chay o cong 3306.
        echo       Hay mo MySQL80 / XAMPP / Laragon ^(hoac chay file nay bang Run as Administrator^)!
    )
)

REM --- 1b. Tu dong tao db.properties neu moi clone repo ---
if not exist "%DB_PROP%" if exist "%DB_PROP_EXAMPLE%" (
    copy /y "%DB_PROP_EXAMPLE%" "%DB_PROP%" >nul
    echo [INFO] Da tu dong tao saltair-backend\src\main\resources\db.properties tu file mau.
)

REM --- 2. Build WAR neu chua co hoac truyen tham so "rebuild" ---
set "NEED_BUILD=0"
if /i "%~1"=="rebuild" set "NEED_BUILD=1"
if not exist "%WAR_FILE%" set "NEED_BUILD=1"

if "%NEED_BUILD%"=="1" (
    set "MVN_CMD="
    for /f "delims=" %%M in ('where mvn.cmd 2^>nul') do (
        if "!MVN_CMD!"=="" set "MVN_CMD=%%~fM"
    )
    if "!MVN_CMD!"=="" (
        for /f "delims=" %%M in ('where mvn 2^>nul') do (
            if "!MVN_CMD!"=="" set "MVN_CMD=%%~fM"
        )
    )
    if "!MVN_CMD!"=="" (
        for /d %%M in (
            "%LOCAL_MAVEN_DIR%\apache-maven-*"
            "C:\Program Files\JetBrains\IntelliJ IDEA*\plugins\maven\lib\maven3"
            "%LOCALAPPDATA%\Programs\IntelliJ IDEA*\plugins\maven\lib\maven3"
            "C:\apache-maven-*"
            "C:\tools\apache-maven-*"
        ) do (
            if exist "%%~M\bin\mvn.cmd" if "!MVN_CMD!"=="" set "MVN_CMD=%%~M\bin\mvn.cmd"
        )
    )
    if "!MVN_CMD!"=="" (
        echo [2/6] Chua tim thay Maven tren may. Dang tu dong tai Apache Maven %MAVEN_FALLBACK_VER% vao .maven...
        if not exist "%LOCAL_MAVEN_DIR%" mkdir "%LOCAL_MAVEN_DIR%"
        set "MAVEN_ZIP=%LOCAL_MAVEN_DIR%\apache-maven-%MAVEN_FALLBACK_VER%-bin.zip"
        set "MAVEN_URL=https://archive.apache.org/dist/maven/maven-3/%MAVEN_FALLBACK_VER%/binaries/apache-maven-%MAVEN_FALLBACK_VER%-bin.zip"
        powershell -NoProfile -ExecutionPolicy Bypass -Command ^
            "try { [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -Uri '!MAVEN_URL!' -OutFile '!MAVEN_ZIP!' -UseBasicParsing; Expand-Archive -Path '!MAVEN_ZIP!' -DestinationPath '%LOCAL_MAVEN_DIR%' -Force; Remove-Item '!MAVEN_ZIP!' -Force } catch { Write-Error $_; exit 1 }"
        if exist "%LOCAL_MAVEN_DIR%\apache-maven-%MAVEN_FALLBACK_VER%\bin\mvn.cmd" (
            set "MVN_CMD=%LOCAL_MAVEN_DIR%\apache-maven-%MAVEN_FALLBACK_VER%\bin\mvn.cmd"
        )
    )
    if "!MVN_CMD!"=="" (
        echo [LOI] Khong tim thay va khong tai duoc Maven ^(mvn^). Hay cai Apache Maven va them vao PATH.
        pause
        exit /b 1
    )
    echo [2/6] Dang build saltair-backend ^(mvn package -DskipTests^)...
    pushd "%BE_DIR%"
    call "!MVN_CMD!" package -DskipTests
    if errorlevel 1 (
        popd
        echo.
        echo [LOI] Build Maven that bai. Kiem tra lai JDK 17+ va ket noi mang.
        pause
        exit /b 1
    )
    popd
) else (
    echo [2/6] Da co san file WAR: saltair-backend\target\saltair.war
    echo       ^(Muon build lai code Java, chay: start-saltair.bat rebuild^)
)

REM --- 3. Tu dong dong bo CSDL MySQL (saltair.sql + du lieu thong ke demo + kiem tra mat khau) ---
echo [3/6] Dang dong bo du lieu MySQL ^(tu dong nap saltair.sql & du lieu demo neu thieu^)...
set "MYSQL_JAR="
for %%J in ("%BE_DIR%\target\saltair\WEB-INF\lib\mysql-connector-j-*.jar") do (
    if "!MYSQL_JAR!"=="" set "MYSQL_JAR=%%~fJ"
)
if "!MYSQL_JAR!"=="" (
    for /r "%USERPROFILE%\.m2\repository\com\mysql\mysql-connector-j" %%J in (mysql-connector-j-*.jar) do (
        if "!MYSQL_JAR!"=="" set "MYSQL_JAR=%%~fJ"
    )
)

set "DB_PROPS_CHANGED=0"
if exist "%SEED_SRC%" if not "!MYSQL_JAR!"=="" (
    set "SEED_OUT=%TEMP%\saltair-seed"
    if not exist "!SEED_OUT!" mkdir "!SEED_OUT!"
    set "SEED_FLAG="
    if /i "%~1"=="reseed" set "SEED_FLAG=--force"
    if /i "%~1"=="resetdb" set "SEED_FLAG=--reset-db"
    javac -encoding UTF-8 -cp "!MYSQL_JAR!" -d "!SEED_OUT!" "%SEED_SRC%"
    if not errorlevel 1 (
        java -Dfile.encoding=UTF-8 -cp "!SEED_OUT!;!MYSQL_JAR!" SeedDemoAnalytics !SEED_FLAG! "%DB_PROP%" "%SQL_FILE%"
        if "!ERRORLEVEL!"=="10" set "DB_PROPS_CHANGED=1"
    )
) else (
    echo [CANH BAO] Khong tim thay mysql-connector-j JAR de tu dong dong bo CSDL.
)

REM Luon dong bo db.properties hien tai vao trong saltair.war (chi mat <0.5 giay)
if exist "%DB_PROP%" if exist "%WAR_FILE%" (
    set "WAR_PATCH_DIR=%TEMP%\saltair-war-patch"
    if exist "!WAR_PATCH_DIR!" rmdir /s /q "!WAR_PATCH_DIR!" >nul 2>&1
    mkdir "!WAR_PATCH_DIR!\WEB-INF\classes" >nul 2>&1
    copy /y "%DB_PROP%" "!WAR_PATCH_DIR!\WEB-INF\classes\db.properties" >nul 2>&1
    jar uf "%WAR_FILE%" -C "!WAR_PATCH_DIR!" WEB-INF/classes/db.properties >nul 2>&1
    if "!DB_PROPS_CHANGED!"=="1" (
        echo [OK] Da dong bo db.properties moi vao trong saltair.war.
    )
    rmdir /s /q "!WAR_PATCH_DIR!" >nul 2>&1
)

REM Dong bo mail.local.properties (tai khoan Gmail gui mail that, KHONG nam trong git) vao saltair.war neu may co file nay
set "MAIL_LOCAL=%BE_DIR%\src\main\resources\mail.local.properties"
if exist "%MAIL_LOCAL%" if exist "%WAR_FILE%" (
    set "WAR_PATCH_DIR=%TEMP%\saltair-war-patch-mail"
    if exist "!WAR_PATCH_DIR!" rmdir /s /q "!WAR_PATCH_DIR!" >nul 2>&1
    mkdir "!WAR_PATCH_DIR!\WEB-INF\classes" >nul 2>&1
    copy /y "%MAIL_LOCAL%" "!WAR_PATCH_DIR!\WEB-INF\classes\mail.local.properties" >nul 2>&1
    jar uf "%WAR_FILE%" -C "!WAR_PATCH_DIR!" WEB-INF/classes/mail.local.properties >nul 2>&1
    echo [OK] Da dong bo mail.local.properties vao saltair.war ^(gui mail that qua SMTP^).
    rmdir /s /q "!WAR_PATCH_DIR!" >nul 2>&1
)

REM --- 4. Tu dong tim hoac tai Tomcat 10/11 tren may ---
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

if "%TOMCAT_HOME%"=="" (
    echo [4/6] Chua tim thay Tomcat 10/11 tren may.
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

REM --- Deploy WAR sach se va khoi dong Tomcat ---
echo [4/6] Dang deploy saltair.war va khoi dong Tomcat tai:
echo       %TOMCAT_HOME%

set "CATALINA_HOME=%TOMCAT_HOME%"
set "CATALINA_BASE=%TOMCAT_HOME%"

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

set "TOMCAT_RUNNER=%TEMP%\saltair-run-tomcat.bat"
(
    echo @echo off
    echo set "JAVA_HOME=%JAVA_HOME%"
    echo set "CATALINA_HOME=%TOMCAT_HOME%"
    echo set "CATALINA_BASE=%TOMCAT_HOME%"
    echo cd /d "%TOMCAT_HOME%\bin"
    echo call catalina.bat run
) > "%TOMCAT_RUNNER%"
start "SALTAIR Backend - Tomcat" cmd /k ""%TOMCAT_RUNNER%""

REM --- 5. Khoi dong Frontend Static Server tren cong 5500 ---
echo [5/6] Dang khoi dong Frontend tai http://localhost:%FE_PORT% ...

taskkill /fi "WINDOWTITLE eq SALTAIR Frontend - Port %FE_PORT%*" /t /f >nul 2>&1
for /f "tokens=5" %%P in ('netstat -ano 2^>nul ^| findstr ":%FE_PORT% " ^| findstr "LISTENING"') do (
    taskkill /pid %%P /f >nul 2>&1
)
ping -n 2 127.0.0.1 >nul

set "FE_RUNNER=%TEMP%\saltair-run-fe.bat"
set "FE_STARTED=0"

REM Thu Python that (bo qua stub gia cua Microsoft Store)
where python >nul 2>&1
if not errorlevel 1 (
    python -c "import http.server; print('OK')" 2>nul | findstr "OK" >nul
    if not errorlevel 1 (
        (
            echo @echo off
            echo cd /d "%FE_DIR%"
            echo python -m http.server %FE_PORT%
        ) > "%FE_RUNNER%"
        start "SALTAIR Frontend - Port %FE_PORT%" cmd /k ""%FE_RUNNER%""
        set "FE_STARTED=1"
    )
)

if "%FE_STARTED%"=="0" (
    where py >nul 2>&1
    if not errorlevel 1 (
        py -3 -c "import http.server; print('OK')" 2>nul | findstr "OK" >nul
        if not errorlevel 1 (
            (
                echo @echo off
                echo cd /d "%FE_DIR%"
                echo py -3 -m http.server %FE_PORT%
            ) > "%FE_RUNNER%"
            start "SALTAIR Frontend - Port %FE_PORT%" cmd /k ""%FE_RUNNER%""
            set "FE_STARTED=1"
        )
    )
)

if "%FE_STARTED%"=="0" (
    where npx >nul 2>&1
    if not errorlevel 1 (
        (
            echo @echo off
            echo cd /d "%FE_DIR%"
            echo npx --yes http-server -p %FE_PORT% -c-1
        ) > "%FE_RUNNER%"
        start "SALTAIR Frontend - Port %FE_PORT%" cmd /k ""%FE_RUNNER%""
        set "FE_STARTED=1"
    )
)

REM Kiem tra cong 5500 da thuc su mo chua (neu chua -> chuyen sang Java Static Server)
set "FE_LISTENING=0"
if "%FE_STARTED%"=="1" (
    for /l %%W in (1,1,4) do (
        if "!FE_LISTENING!"=="0" (
            for /f "tokens=5" %%P in ('netstat -ano 2^>nul ^| findstr ":%FE_PORT% " ^| findstr "LISTENING"') do set "FE_LISTENING=1"
            if "!FE_LISTENING!"=="0" ping -n 2 127.0.0.1 >nul
        )
    )
)

if "%FE_LISTENING%"=="0" (
    echo       Dang dung Java 17 Static Server tich hop cho Frontend ^(cong %FE_PORT%^)...
    taskkill /fi "WINDOWTITLE eq SALTAIR Frontend - Port %FE_PORT%*" /t /f >nul 2>&1
    set "FE_SRV_SRC=%BE_DIR%\sql\SaltairStaticServer.java"
    set "FE_SRV_DIR=%TEMP%\saltair-fe-srv"
    if not exist "!FE_SRV_DIR!" mkdir "!FE_SRV_DIR!"
    "%JAVA_HOME%\bin\javac.exe" -encoding UTF-8 -d "!FE_SRV_DIR!" "!FE_SRV_SRC!"
    if not errorlevel 1 (
        (
            echo @echo off
            echo "%JAVA_HOME%\bin\java.exe" -Dfile.encoding=UTF-8 -cp "!FE_SRV_DIR!" SaltairStaticServer "%FE_DIR%" %FE_PORT%
        ) > "%FE_RUNNER%"
        start "SALTAIR Frontend - Port %FE_PORT%" cmd /k ""%FE_RUNNER%""
        set "FE_STARTED=1"
        for /l %%W in (1,1,5) do (
            if "!FE_LISTENING!"=="0" (
                for /f "tokens=5" %%P in ('netstat -ano 2^>nul ^| findstr ":%FE_PORT% " ^| findstr "LISTENING"') do set "FE_LISTENING=1"
                if "!FE_LISTENING!"=="0" ping -n 2 127.0.0.1 >nul
            )
        )
    )
)

if "%FE_LISTENING%"=="0" (
    echo [LOI] Cong Frontend %FE_PORT% chua mo duoc! Hay xem cua so "SALTAIR Frontend - Port %FE_PORT%" de kiem tra loi.
    pause
    exit /b 1
) else (
    echo [OK] Frontend da chay on dinh tai http://localhost:%FE_PORT%
)

REM --- 6. Cho Backend API san sang (toi da 45 giay) ---
echo [6/6] Dang cho Backend Tomcat giai nen WAR va san sang ^(toi da 45 giay^)...
set "API_READY=0"
for /l %%I in (1,1,45) do (
    if "!API_READY!"=="0" (
        for /f %%S in ('curl.exe -s -o nul -w "%%{http_code}" http://localhost:%BE_PORT%/saltair/api/home 2^>nul') do (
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
echo   Tuy chon dong lenh:
echo     start-saltair.bat rebuild   ^(build lai Java WAR^)
echo     start-saltair.bat reseed    ^(nap lai du lieu thong ke demo^)
echo     start-saltair.bat resetdb   ^(xoa & nap lai toan bo saltair.sql + demo^)
echo.
echo   De tat tat ca, chay file: stop-saltair.bat
echo ============================================================
echo.
pause
