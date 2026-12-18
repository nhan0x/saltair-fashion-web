#!/usr/bin/env bash
set -euo pipefail

CLASSES_DIR="/usr/local/tomcat/webapps/saltair/WEB-INF/classes"
mkdir -p "$CLASSES_DIR"

# 1. Bind Tomcat to Railway's dynamic $PORT (default 8080)
PORT="${PORT:-8080}"
sed -i "s/port=\"8080\"/port=\"${PORT}\"/g" /usr/local/tomcat/conf/server.xml

# 2. Generate db.properties from Railway MySQL env vars or explicit DB_* vars
if [ -n "${DB_URL:-}" ] || [ -n "${MYSQLHOST:-}" ]; then
  MYSQL_HOST="${MYSQLHOST:-localhost}"
  MYSQL_PORT="${MYSQLPORT:-3306}"
  MYSQL_DB="${MYSQLDATABASE:-saltair}"
  FINAL_DB_URL="${DB_URL:-jdbc:mysql://${MYSQL_HOST}:${MYSQL_PORT}/${MYSQL_DB}?useUnicode=true&characterEncoding=UTF-8&allowPublicKeyRetrieval=true&useSSL=false}"
  FINAL_DB_USER="${DB_USERNAME:-${MYSQLUSER:-root}}"
  FINAL_DB_PASS="${DB_PASSWORD:-${MYSQLPASSWORD:-}}"
  cat > "${CLASSES_DIR}/db.properties" <<EOF
db.url=${FINAL_DB_URL}
db.username=${FINAL_DB_USER}
db.password=${FINAL_DB_PASS}
EOF
  echo "[Saltair] Configured db.properties -> ${MYSQL_HOST}:${MYSQL_PORT}/${MYSQL_DB}"
fi

# 3. Generate mail.properties if MAIL_USERNAME is provided
if [ -n "${MAIL_USERNAME:-}" ]; then
  cat > "${CLASSES_DIR}/mail.properties" <<EOF
mail.host=${MAIL_HOST:-smtp.gmail.com}
mail.port=${MAIL_PORT:-587}
mail.username=${MAIL_USERNAME}
mail.password=${MAIL_PASSWORD:-}
mail.from.name=${MAIL_FROM_NAME:-Saltair}
auth.devCode=${AUTH_DEV_CODE:-false}
EOF
  echo "[Saltair] Configured mail.properties"
fi

# 4. Generate payment.properties (payOS) if PAYOS_CLIENT_ID is provided
if [ -n "${PAYOS_CLIENT_ID:-}" ]; then
  cat > "${CLASSES_DIR}/payment.properties" <<EOF
payos.clientId=${PAYOS_CLIENT_ID}
payos.apiKey=${PAYOS_API_KEY:-}
payos.checksumKey=${PAYOS_CHECKSUM_KEY:-}
EOF
  echo "[Saltair] Configured payment.properties (payOS)"
fi

# 5. Generate cloudinary.properties if CLOUDINARY_CLOUD_NAME is provided
if [ -n "${CLOUDINARY_CLOUD_NAME:-}" ]; then
  cat > "${CLASSES_DIR}/cloudinary.properties" <<EOF
cloudinary.cloud_name=${CLOUDINARY_CLOUD_NAME}
cloudinary.api_key=${CLOUDINARY_API_KEY:-}
cloudinary.api_secret=${CLOUDINARY_API_SECRET:-}
cloudinary.folder=${CLOUDINARY_FOLDER:-saltair}
EOF
  echo "[Saltair] Configured cloudinary.properties"
fi

echo "[Saltair] Starting Tomcat 11 on port ${PORT}..."
exec catalina.sh run
