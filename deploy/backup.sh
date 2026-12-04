#!/usr/bin/env bash
# Sao lưu CSDL Saltair trên máy chủ, giữ 14 ngày gần nhất trong thư mục backups/ (đã nằm trong .gitignore).
# Đặt lịch chạy mỗi ngày lúc 2 giờ sáng:   crontab -e
#   0 2 * * * bash /opt/saltair/deploy/backup.sh >> /opt/saltair/backups/backup.log 2>&1
# Khôi phục:  gunzip -c backups/saltair_<thời điểm>.sql.gz | docker compose -f docker-compose.yml \
#             -f docker-compose.prod.yml exec -T db psql -U postgres -d saltair
set -euo pipefail

cd "$(dirname "$0")/.."
mkdir -p backups
FILE="backups/saltair_$(date +%Y%m%d_%H%M%S).sql.gz"

# pg_dump chạy bên trong container db (đăng nhập qua socket nội bộ nên không cần truyền mật khẩu).
# --clean --if-exists: file sao lưu tự xóa bảng cũ trước khi tạo lại, khôi phục đè lên CSDL đang có được.
docker compose -f docker-compose.yml -f docker-compose.prod.yml exec -T db \
  pg_dump -U postgres -d saltair --clean --if-exists --no-owner \
  | gzip > "$FILE"

find backups -name 'saltair_*.sql.gz' -mtime +14 -delete
echo "$(date '+%F %T') Đã sao lưu $FILE ($(du -h "$FILE" | cut -f1))"
