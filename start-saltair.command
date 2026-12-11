#!/usr/bin/env bash
set -euo pipefail

# Đảm bảo PATH có Homebrew (khi double-click từ Finder)
export PATH="/opt/homebrew/bin:/usr/local/bin:$PATH"

ROOT_DIR="$(cd "$(dirname "$0")" && pwd)"
BE_DIR="$ROOT_DIR/saltair-backend"
FE_DIR="$ROOT_DIR/saltair-frontend"
WAR_FILE="$BE_DIR/target/saltair.war"
FE_PORT=5500
FE_PID_FILE="/tmp/saltair-frontend.pid"

# Tự động tìm Tomcat (ưu tiên CATALINA_HOME -> Homebrew Tomcat -> các thư mục phổ biến)
TOMCAT_HOME="${CATALINA_HOME:-}"
if [ -z "$TOMCAT_HOME" ]; then
  for d in \
    "/opt/homebrew/opt/tomcat/libexec" \
    "/usr/local/opt/tomcat/libexec" \
    "$HOME"/apache-tomcat-11* \
    "$HOME"/apache-tomcat-10* \
    /Library/Tomcat*; do
    if [ -d "$d" ] && [ -x "$d/bin/catalina.sh" ]; then
      TOMCAT_HOME="$d"
      break
    fi
  done
fi

echo "============================================================"
echo "  SALTAIR - KHỞI ĐỘNG NHANH TRÊN macOS (BE + FE)"
echo "============================================================"

# 1. Đảm bảo MySQL đang chạy (cổng 3306)
if ! lsof -i :3306 -sTCP:LISTEN >/dev/null 2>&1; then
  if command -v brew >/dev/null 2>&1; then
    echo "[1/4] Đang khởi động MySQL (brew services)..."
    brew services start mysql@8.0 >/dev/null 2>&1 || brew services start mysql >/dev/null 2>&1 || true
    sleep 2
  else
    echo "[1/4] Lưu ý: Cổng MySQL 3306 chưa mở — hãy đảm bảo MySQL đang chạy."
  fi
else
  echo "[1/4] MySQL đang chạy sẵn (cổng 3306)."
fi

# 2. Build WAR nếu chưa có hoặc chạy với tham số 'rebuild'
if [ "${1:-}" = "rebuild" ] || [ ! -f "$WAR_FILE" ]; then
  echo "[2/4] Đang build saltair-backend (mvn package -DskipTests)..."
  (cd "$BE_DIR" && mvn package -DskipTests)
else
  echo "[2/4] Đã có sẵn saltair.war (muốn build lại Java: ./start-saltair.command rebuild)"
fi

# 3. Deploy WAR và khởi động Tomcat Backend (cổng 8080)
if [ -n "$TOMCAT_HOME" ] && [ -x "$TOMCAT_HOME/bin/catalina.sh" ]; then
  echo "[3/4] Đang deploy saltair.war và khởi động Tomcat ($TOMCAT_HOME)..."
  export CATALINA_HOME="$TOMCAT_HOME"
  "$TOMCAT_HOME/bin/catalina.sh" stop >/dev/null 2>&1 || true
  sleep 1
  rm -rf "$TOMCAT_HOME/webapps/saltair" "$TOMCAT_HOME/webapps/saltair.war"
  cp "$WAR_FILE" "$TOMCAT_HOME/webapps/saltair.war"
  "$TOMCAT_HOME/bin/catalina.sh" start
else
  echo "[3/4] [CẢNH BÁO] Không tìm thấy Tomcat. Hãy cài bằng: brew install tomcat"
fi

# 4. Khởi động Frontend Static Server (cổng 5500)
echo "[4/4] Đang khởi động Frontend tại http://localhost:$FE_PORT ..."
if lsof -ti :"$FE_PORT" >/dev/null 2>&1; then
  lsof -ti :"$FE_PORT" | xargs kill -9 >/dev/null 2>&1 || true
  sleep 1
fi
nohup python3 -m http.server "$FE_PORT" --directory "$FE_DIR" >/tmp/saltair-frontend.log 2>&1 &
echo $! > "$FE_PID_FILE"

echo ""
echo "Đang chờ Tomcat khởi động (4 giây)..."
sleep 4

open "http://localhost:$FE_PORT/index.html" >/dev/null 2>&1 || true

echo ""
echo "============================================================"
echo "  SALTAIR ĐÃ SẴN SÀNG!"
echo "  - Trang chủ (Storefront): http://localhost:$FE_PORT/index.html"
echo "  - Đăng nhập             : http://localhost:$FE_PORT/auth/login.html"
echo "  - Quản trị (Admin)      : http://localhost:$FE_PORT/admin/index.html"
echo "  - Backend API           : http://localhost:8080/saltair/api/home"
echo ""
echo "  Để tắt tất cả, chạy     : ./stop-saltair.command"
echo "============================================================"
