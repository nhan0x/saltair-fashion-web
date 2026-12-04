# Triển khai Saltair lên máy chủ (CD)

Sau khi cài đặt một lần theo các bước dưới đây, mỗi lần merge vào nhánh `main`:

1. GitHub Actions chạy đủ CI (JUnit, Docker smoke test, Selenium).
2. CI xanh thì job **deploy** SSH vào máy chủ, chạy `deploy/deploy.sh <commit>`.
3. Script lấy đúng commit, dựng lại bằng `docker-compose.prod.yml`, chờ web trả 200. Web không lên thì tự quay về bản trước.
4. Job kiểm tra lại `https://<tên miền>/saltair/home` từ Internet.

```
Trình duyệt ──HTTPS 443──> Caddy (chứng chỉ Let's Encrypt) ──HTTP──> Tomcat 127.0.0.1:8080 ──> PostgreSQL (mạng nội bộ Docker)
GitHub Actions ──SSH 22──> deploy/deploy.sh
```

## 1. Máy chủ (làm một lần)

Yêu cầu: Ubuntu 22.04/24.04 (hoặc Linux có Docker), tối thiểu 2 GB RAM, mở cổng 22, 80, 443.

```bash
# Cài Docker (kèm docker compose)
curl -fsSL https://get.docker.com | sh

# Tài khoản riêng để triển khai, được dùng Docker
sudo adduser --disabled-password --gecos "" deploy
sudo usermod -aG docker deploy

# Tường lửa: chỉ mở SSH, HTTP, HTTPS
sudo ufw allow 22,80,443/tcp && sudo ufw allow 443/udp && sudo ufw enable

# Lấy mã nguồn (repo public nên clone bằng HTTPS, không cần khóa)
sudo mkdir -p /opt/saltair && sudo chown deploy:deploy /opt/saltair
sudo -u deploy git clone -b main https://github.com/nhan0x/saltair-fashion-web.git /opt/saltair
```

## 2. Cấu hình bí mật trên máy chủ (không đưa lên GitHub)

```bash
sudo -u deploy mkdir -p /opt/saltair-config
```

`/opt/saltair-config/db.properties` (host `db` là tên service PostgreSQL trong compose):

```properties
db.url=jdbc:postgresql://db:5432/saltair
db.username=postgres
db.password=<mật khẩu mạnh, trùng POSTGRES_PASSWORD>
```

Thêm `mail.properties`, `payment.properties`, `cloudinary.properties` vào cùng thư mục nếu dùng (sao chép từ các file `.example` trong `src/main/resources/`). Thiếu file nào thì tính năng đó tắt, web vẫn chạy.

`/opt/saltair/.env` (đã nằm trong `.gitignore`, `git reset` không xóa):

```dotenv
DOMAIN=<tên miền, ví dụ saltair.example.vn>
POSTGRES_PASSWORD=<mật khẩu mạnh, trùng db.password ở trên>
CONFIG_DIR=/opt/saltair-config
APP_PORT=127.0.0.1:8080
```

Chạy lần đầu bằng tay để kiểm tra:

```bash
sudo -u deploy bash /opt/saltair/deploy/deploy.sh
```

## 3. Tên miền

Tạo bản ghi DNS **A** của tên miền trỏ về IP máy chủ. Khi DNS đã trỏ đúng, Caddy tự xin chứng chỉ HTTPS ở lần chạy đầu và tự gia hạn.

Thanh toán payOS: trong trang quản lý payOS, đặt Webhook URL là `https://<tên miền>/saltair/api/payment/payos`.

## 4. GitHub (Settings → Environments → tạo `production`)

| Loại | Tên | Giá trị |
|---|---|---|
| Variable | `DEPLOY_DOMAIN` | tên miền (job CD chỉ chạy khi biến này có giá trị) |
| Secret | `DEPLOY_HOST` | IP hoặc tên máy chủ |
| Secret | `DEPLOY_USER` | `deploy` |
| Secret | `DEPLOY_SSH_KEY` | khóa riêng (private key) của cặp khóa SSH dành riêng cho CD |
| Secret | `DEPLOY_KNOWN_HOSTS` | kết quả `ssh-keyscan -t ed25519 <máy chủ>` |
| Secret (tùy chọn) | `DEPLOY_PORT` | cổng SSH nếu khác 22 |

Tạo cặp khóa riêng cho CD (không dùng khóa cá nhân):

```bash
ssh-keygen -t ed25519 -C "saltair-cd" -f saltair_cd -N ""
# saltair_cd.pub -> thêm vào /home/deploy/.ssh/authorized_keys trên máy chủ
# saltair_cd     -> dán vào secret DEPLOY_SSH_KEY, rồi xóa file khỏi máy
```

Nên bật **Required reviewers** cho environment `production` nếu muốn có người bấm duyệt trước mỗi lần triển khai.

## 5. Vận hành

- Xem log: `cd /opt/saltair && docker compose -f docker-compose.yml -f docker-compose.prod.yml logs -f app`
- Sao lưu CSDL mỗi ngày: `crontab -e` rồi thêm
  `0 2 * * * bash /opt/saltair/deploy/backup.sh >> /opt/saltair/backups/backup.log 2>&1`
- Quay về một bản cũ bằng tay: `bash /opt/saltair/deploy/deploy.sh <commit>`
