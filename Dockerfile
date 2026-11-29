# Đóng gói Saltair: build WAR bằng Maven (tầng 1), rồi chạy trên Tomcat 11 + JDK 17 (tầng 2).
# Image KHÔNG chứa mật khẩu: các file db.properties, mail.properties... được mount từ ngoài vào /config (xem docker-compose.yml).

# ---------- Tầng 1: build ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build

# Tải thư viện trước để Docker cache lại khi chỉ sửa code (pom.xml không đổi)
COPY pom.xml .
RUN mvn -B -ntp dependency:go-offline

COPY src ./src
# Test chạy ở CI (xem .github/workflows/ci.yml), không chạy lại khi build image
RUN mvn -B -ntp package -DskipTests

# ---------- Tầng 2: chạy ----------
FROM tomcat:11.0-jdk17-temurin

# Bỏ ứng dụng mẫu của Tomcat, chỉ giữ Saltair. Tên WAR quyết định đường dẫn: saltair.war -> /saltair
RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=build /build/target/saltair.war /usr/local/tomcat/webapps/saltair.war

# Thư mục cấu hình mount từ ngoài. Đưa vào classpath của JVM nên app đọc được db.properties, mail.properties,
# payment.properties, cloudinary.properties bằng getResourceAsStream như khi chạy trên IntelliJ. Dấu / cuối là bắt buộc.
# Phải đặt trong setenv.sh: catalina.sh bỏ qua biến môi trường CLASSPATH nhưng đọc CLASSPATH đặt trong file này.
RUN echo 'CLASSPATH=/config/' > /usr/local/tomcat/bin/setenv.sh

EXPOSE 8080
