#!/usr/bin/env bash
set -euo pipefail

export PATH="/opt/homebrew/bin:/usr/local/bin:$PATH"
ROOT_DIR="$(cd "$(dirname "$0")" && pwd)"
LOCAL_TOMCAT_DIR="$ROOT_DIR/.tomcat"
FE_PORT=5500
BE_PORT=8080
FE_PID_FILE="/tmp/saltair-frontend.pid"

echo "============================================================"
echo "  ĐANG DỪNG SALTAIR (BACKEND + FRONTEND)"
echo "============================================================"

# 1. Dừng Frontend (cổng 5500)
if [ -f "$FE_PID_FILE" ]; then
  kill "$(cat "$FE_PID_FILE")" >/dev/null 2>&1 || true
  rm -f "$FE_PID_FILE"
fi
if lsof -ti :"$FE_PORT" >/dev/null 2>&1; then
  lsof -ti :"$FE_PORT" | xargs kill -9 >/dev/null 2>&1 || true
fi
echo "[OK] Đã dừng Frontend (cổng $FE_PORT)."

# 2. Dừng Tomcat Backend
TOMCAT_HOME="${CATALINA_HOME:-}"
if [ -z "$TOMCAT_HOME" ]; then
  for d in \
    "$LOCAL_TOMCAT_DIR"/apache-tomcat-11* \
    "$LOCAL_TOMCAT_DIR"/apache-tomcat-10* \
    "/opt/homebrew/opt/tomcat/libexec" \
    "/usr/local/opt/tomcat/libexec" \
    "$HOME"/tools/apache-tomcat-11* \
    "$HOME"/tools/apache-tomcat-10* \
    "$HOME"/apache-tomcat-11* \
    "$HOME"/apache-tomcat-10*; do
    if [ -x "$d/bin/catalina.sh" ]; then
      TOMCAT_HOME="$d"
      break
    fi
  done
fi
if [ -n "$TOMCAT_HOME" ] && [ -x "$TOMCAT_HOME/bin/catalina.sh" ]; then
  export CATALINA_HOME="$TOMCAT_HOME"
  export CATALINA_BASE="$TOMCAT_HOME"
  "$TOMCAT_HOME/bin/catalina.sh" stop >/dev/null 2>&1 || true
fi
if lsof -ti :"$BE_PORT" >/dev/null 2>&1; then
  sleep 1
  lsof -ti :"$BE_PORT" | xargs kill -9 >/dev/null 2>&1 || true
fi
echo "[OK] Đã dừng Backend Tomcat (cổng $BE_PORT)."
echo "Hoàn tất!"
