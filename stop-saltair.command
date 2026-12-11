#!/usr/bin/env bash
set -euo pipefail

export PATH="/opt/homebrew/bin:/usr/local/bin:$PATH"
FE_PORT=5500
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
  for d in "/opt/homebrew/opt/tomcat/libexec" "/usr/local/opt/tomcat/libexec"; do
    if [ -x "$d/bin/catalina.sh" ]; then
      TOMCAT_HOME="$d"
      break
    fi
  done
fi
if [ -n "$TOMCAT_HOME" ] && [ -x "$TOMCAT_HOME/bin/catalina.sh" ]; then
  export CATALINA_HOME="$TOMCAT_HOME"
  "$TOMCAT_HOME/bin/catalina.sh" stop >/dev/null 2>&1 || true
fi
if lsof -ti :8080 >/dev/null 2>&1; then
  sleep 1
  lsof -ti :8080 | xargs kill -9 >/dev/null 2>&1 || true
fi
echo "[OK] Đã dừng Backend Tomcat (cổng 8080)."
echo "Hoàn tất!"
