#!/usr/bin/env bash
# Triển khai Saltair trên máy chủ.
#   - Job "deploy" của GitHub Actions gọi script này qua SSH sau khi CI xanh trên nhánh main.
#   - Chạy tay cũng được:  bash /opt/saltair/deploy/deploy.sh [commit]   (mặc định: origin/main mới nhất)
#
# Các bước: lấy đúng commit -> dựng lại bằng Docker Compose -> chờ web trả 200.
# Web không lên thì tự quay về commit trước đó và dựng lại (rollback), rồi báo lỗi để job CD đỏ.
# Lưu ý: sql/saltair.sql chỉ chạy một lần khi volume CSDL còn trống. Đổi cấu trúc bảng trên máy chủ đang chạy thì
# chạy câu lệnh ALTER bằng tay (sau khi sao lưu bằng deploy/backup.sh), rollback code không hoàn tác được dữ liệu.
set -euo pipefail

cd "$(dirname "$0")/.."
REF="${1:-origin/main}"
COMPOSE="docker compose -f docker-compose.yml -f docker-compose.prod.yml"
HEALTH_URL="${HEALTH_URL:-http://127.0.0.1:8080/saltair/home}"

if [ ! -f .env ]; then
  echo "Thiếu file .env cạnh docker-compose.prod.yml (xem deploy/README.md)" >&2
  exit 1
fi
if ! grep -q '^APP_PORT=127\.0\.0\.1:' .env; then
  echo "File .env phải có APP_PORT=127.0.0.1:8080 để Tomcat không mở thẳng ra Internet" >&2
  exit 1
fi

wait_healthy() {
  for _ in $(seq 1 60); do
    if curl -fsS -o /dev/null "$HEALTH_URL"; then
      return 0
    fi
    sleep 3
  done
  return 1
}

echo "==> Lấy code: $REF"
git fetch --prune origin
PREV="$(git rev-parse HEAD)"
git reset --hard "$REF"
echo "    $(git log -1 --format='%h %s')"

echo "==> Dựng lại bằng Docker Compose"
$COMPOSE up -d --build --remove-orphans

echo "==> Chờ web trả 200 tại $HEALTH_URL"
if wait_healthy; then
  docker image prune -f > /dev/null
  echo "==> Triển khai xong: $(git rev-parse --short HEAD)"
  exit 0
fi

echo "!! Web không lên sau 3 phút. Log của app:" >&2
$COMPOSE logs --tail=80 app >&2 || true
echo "!! Quay về bản trước: $PREV" >&2
git reset --hard "$PREV"
$COMPOSE up -d --build --remove-orphans
wait_healthy && echo "!! Đã quay về bản trước, web chạy lại bình thường" >&2
exit 1
