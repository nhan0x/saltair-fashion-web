#!/usr/bin/env bash
set -euo pipefail

# Đảm bảo PATH có Homebrew (khi double-click từ Finder trên macOS)
export PATH="/opt/homebrew/bin:/usr/local/bin:$PATH"

ROOT_DIR="$(cd "$(dirname "$0")" && pwd)"
BE_DIR="$ROOT_DIR/saltair-backend"
FE_DIR="$ROOT_DIR/saltair-frontend"
WAR_FILE="$BE_DIR/target/saltair.war"
DB_PROP="$BE_DIR/src/main/resources/db.properties"
DB_PROP_EXAMPLE="$BE_DIR/src/main/resources/db.properties.example"
LOCAL_TOMCAT_DIR="$ROOT_DIR/.tomcat"
TOMCAT_FALLBACK_VER="11.0.5"
FE_PORT=5500
BE_PORT=8080
FE_PID_FILE="/tmp/saltair-frontend.pid"

echo "============================================================"
echo "  SALTAIR - KHỞI ĐỘNG NHANH TRÊN macOS (BE + FE)"
echo "============================================================"

# 1. Đảm bảo MySQL đang chạy (cổng 3306)
if ! lsof -i :3306 -sTCP:LISTEN >/dev/null 2>&1; then
  if command -v brew >/dev/null 2>&1; then
    echo "[1/5] Đang khởi động MySQL (brew services)..."
    brew services start mysql@8.0 >/dev/null 2>&1 || brew services start mysql >/dev/null 2>&1 || true
    sleep 2
  else
    echo "[1/5] Lưu ý: Cổng MySQL 3306 chưa mở — hãy đảm bảo MySQL đang chạy."
  fi
else
  echo "[1/5] MySQL đang chạy sẵn (cổng 3306)."
fi

# 1b. Tự động tạo db.properties nếu mới clone repo
if [ ! -f "$DB_PROP" ] && [ -f "$DB_PROP_EXAMPLE" ]; then
  cp "$DB_PROP_EXAMPLE" "$DB_PROP"
  echo "[INFO] Đã tự động tạo saltair-backend/src/main/resources/db.properties từ file mẫu."
  echo "       Nếu MySQL có mật khẩu, hãy sửa db.password rồi chạy: ./start-saltair.command rebuild"
fi

# 2. Build WAR nếu chưa có hoặc chạy với tham số 'rebuild'
if [ "${1:-}" = "rebuild" ] || [ ! -f "$WAR_FILE" ]; then
  if ! command -v mvn >/dev/null 2>&1; then
    echo "[LỖI] Không tìm thấy Maven (mvn). Hãy cài bằng: brew install maven"
    exit 1
  fi
  echo "[2/5] Đang build saltair-backend (mvn package -DskipTests)..."
  (cd "$BE_DIR" && mvn package -DskipTests)
else
  echo "[2/5] Đã có sẵn saltair.war (muốn build lại Java: ./start-saltair.command rebuild)"
fi

# 2b. Tự động đồng bộ CSDL MySQL (tự nạp saltair.sql + dữ liệu thống kê demo; hỗ trợ 'reseed' / 'resetdb')
SEED_SRC="$BE_DIR/sql/SeedDemoAnalytics.java"
SQL_FILE="$BE_DIR/sql/saltair.sql"
MYSQL_JAR="$(ls "$BE_DIR"/target/saltair/WEB-INF/lib/mysql-connector-j-*.jar 2>/dev/null | head -n 1 || true)"
if [ -z "$MYSQL_JAR" ]; then
  MYSQL_JAR="$(find "$HOME/.m2/repository/com/mysql/mysql-connector-j" -name 'mysql-connector-j-*.jar' 2>/dev/null | head -n 1 || true)"
fi
if [ -f "$SEED_SRC" ] && [ -n "$MYSQL_JAR" ] && command -v javac >/dev/null 2>&1; then
  SEED_OUT="/tmp/saltair-seed"
  mkdir -p "$SEED_OUT"
  SEED_FLAG=""
  if [ "${1:-}" = "reseed" ]; then
    SEED_FLAG="--force"
  elif [ "${1:-}" = "resetdb" ]; then
    SEED_FLAG="--reset-db"
  fi
  if javac -encoding UTF-8 -cp "$MYSQL_JAR" -d "$SEED_OUT" "$SEED_SRC"; then
    set +e
    java -Dfile.encoding=UTF-8 -cp "$SEED_OUT:$MYSQL_JAR" SeedDemoAnalytics $SEED_FLAG "$DB_PROP" "$SQL_FILE"
    SEED_RC=$?
    set -e
    if [ "$SEED_RC" = "10" ]; then
      echo "[OK] Đã cập nhật db.properties và sẽ đồng bộ vào saltair.war."
    fi
  fi
fi

# Luôn đồng bộ db.properties hiện tại vào trong saltair.war (chỉ mất <0.5 giây)
if [ -f "$DB_PROP" ] && [ -f "$WAR_FILE" ] && command -v jar >/dev/null 2>&1; then
  WAR_PATCH_DIR="/tmp/saltair-war-patch"
  rm -rf "$WAR_PATCH_DIR"
  mkdir -p "$WAR_PATCH_DIR/WEB-INF/classes"
  cp "$DB_PROP" "$WAR_PATCH_DIR/WEB-INF/classes/db.properties"
  jar uf "$WAR_FILE" -C "$WAR_PATCH_DIR" WEB-INF/classes/db.properties >/dev/null 2>&1 || true
  rm -rf "$WAR_PATCH_DIR"
fi

# 3. Tự động tìm Tomcat (ưu tiên CATALINA_HOME -> .tomcat -> Homebrew -> các thư mục phổ biến)
TOMCAT_HOME="${CATALINA_HOME:-}"
if [ -n "$TOMCAT_HOME" ] && [ ! -x "$TOMCAT_HOME/bin/catalina.sh" ]; then
  TOMCAT_HOME=""
fi

if [ -z "$TOMCAT_HOME" ]; then
  for d in \
    "$LOCAL_TOMCAT_DIR"/apache-tomcat-11* \
    "$LOCAL_TOMCAT_DIR"/apache-tomcat-10* \
    "/opt/homebrew/opt/tomcat/libexec" \
    "/usr/local/opt/tomcat/libexec" \
    "$HOME"/tools/apache-tomcat-11* \
    "$HOME"/tools/apache-tomcat-10* \
    "$HOME"/apache-tomcat-11* \
    "$HOME"/apache-tomcat-10* \
    "$HOME"/Downloads/apache-tomcat-11* \
    "$HOME"/Downloads/apache-tomcat-10* \
    /Library/Tomcat* \
    /opt/tomcat*; do
    if [ -d "$d" ] && [ -x "$d/bin/catalina.sh" ]; then
      TOMCAT_HOME="$d"
      break
    fi
  done
fi

# 3b. Nếu máy chưa cài Tomcat, tự động tải bản Tomcat 11 portable vào .tomcat/
if [ -z "$TOMCAT_HOME" ]; then
  echo "[3/5] Chưa tìm thấy Tomcat 10/11 trên máy."
  echo "      Đang tự động tải Apache Tomcat $TOMCAT_FALLBACK_VER (chỉ tải 1 lần vào .tomcat/)..."
  mkdir -p "$LOCAL_TOMCAT_DIR"
  TOMCAT_TGZ="$LOCAL_TOMCAT_DIR/apache-tomcat-$TOMCAT_FALLBACK_VER.tar.gz"
  TOMCAT_URL="https://archive.apache.org/dist/tomcat/tomcat-11/v$TOMCAT_FALLBACK_VER/bin/apache-tomcat-$TOMCAT_FALLBACK_VER.tar.gz"
  if curl -fL "$TOMCAT_URL" -o "$TOMCAT_TGZ" && tar -xzf "$TOMCAT_TGZ" -C "$LOCAL_TOMCAT_DIR"; then
    rm -f "$TOMCAT_TGZ"
    chmod +x "$LOCAL_TOMCAT_DIR/apache-tomcat-$TOMCAT_FALLBACK_VER/bin/"*.sh
    TOMCAT_HOME="$LOCAL_TOMCAT_DIR/apache-tomcat-$TOMCAT_FALLBACK_VER"
  else
    rm -f "$TOMCAT_TGZ"
  fi
fi

# 4. Deploy WAR và khởi động Tomcat Backend (cổng 8080)
if [ -n "$TOMCAT_HOME" ] && [ -x "$TOMCAT_HOME/bin/catalina.sh" ]; then
  echo "[3/5] Đang deploy saltair.war và khởi động Tomcat ($TOMCAT_HOME)..."
  export CATALINA_HOME="$TOMCAT_HOME"
  export CATALINA_BASE="$TOMCAT_HOME"
  "$TOMCAT_HOME/bin/catalina.sh" stop >/dev/null 2>&1 || true
  sleep 1
  if lsof -ti :"$BE_PORT" >/dev/null 2>&1; then
    lsof -ti :"$BE_PORT" | xargs kill -9 >/dev/null 2>&1 || true
    sleep 1
  fi
  rm -rf "$TOMCAT_HOME/webapps/saltair" "$TOMCAT_HOME/webapps/saltair.war"
  cp "$WAR_FILE" "$TOMCAT_HOME/webapps/saltair.war"
  "$TOMCAT_HOME/bin/catalina.sh" start
else
  echo "[LỖI] Không tìm thấy và không tải được Tomcat 10/11. Hãy cài bằng: brew install tomcat"
  exit 1
fi

# 5. Khởi động Frontend Static Server (cổng 5500)
echo "[4/5] Đang khởi động Frontend tại http://localhost:$FE_PORT ..."
if lsof -ti :"$FE_PORT" >/dev/null 2>&1; then
  lsof -ti :"$FE_PORT" | xargs kill -9 >/dev/null 2>&1 || true
  sleep 1
fi

if command -v python3 >/dev/null 2>&1; then
  nohup python3 -m http.server "$FE_PORT" --directory "$FE_DIR" >/tmp/saltair-frontend.log 2>&1 &
  echo $! > "$FE_PID_FILE"
elif command -v npx >/dev/null 2>&1; then
  nohup npx --yes http-server "$FE_DIR" -p "$FE_PORT" -c-1 >/tmp/saltair-frontend.log 2>&1 &
  echo $! > "$FE_PID_FILE"
else
  echo "[LỖI] Không tìm thấy python3 hoặc npx để chạy server Frontend!"
  exit 1
fi

# Chờ Backend API sẵn sàng (tối đa 40 giây)
echo "[5/5] Đang chờ Backend Tomcat giải nén WAR và sẵn sàng (tối đa 40 giây)..."
API_READY=0
for _ in $(seq 1 40); do
  CODE="$(curl -s -o /dev/null -w "%{http_code}" "http://localhost:$BE_PORT/saltair/api/home" 2>/dev/null || echo 000)"
  if [ "$CODE" = "200" ]; then
    API_READY=1
    break
  fi
  sleep 1
done

echo ""
if [ "$API_READY" = "1" ]; then
  echo "[OK] Backend API đã sẵn sàng tại http://localhost:$BE_PORT/saltair/api/home"
else
  echo "[CẢNH BÁO] Backend Tomcat khởi động chậm hơn dự kiến. Kiểm tra log tại: $TOMCAT_HOME/logs/catalina.out"
fi

open "http://localhost:$FE_PORT/index.html" >/dev/null 2>&1 || true

echo ""
echo "============================================================"
echo "  SALTAIR ĐÃ SẴN SÀNG!"
echo "  - Trang chủ (Storefront): http://localhost:$FE_PORT/index.html"
echo "  - Đăng nhập             : http://localhost:$FE_PORT/auth/login.html"
echo "  - Quản trị (Admin)      : http://localhost:$FE_PORT/admin/index.html"
echo "  - Backend API           : http://localhost:$BE_PORT/saltair/api/home"
echo ""
echo "  Để tắt tất cả, chạy     : ./stop-saltair.command"
echo "============================================================"
