# Stage 1: Build saltair.war with Maven + JDK 17
FROM maven:3.9-eclipse-temurin-17-alpine AS builder
WORKDIR /build
COPY saltair-backend/pom.xml ./pom.xml
RUN mvn -q -B dependency:go-offline
COPY saltair-backend/src ./src
RUN mvn -q -B -DskipTests package

# Stage 2: Run on Tomcat 11 + JDK 17 (Railway & Docker Compose ready)
FROM tomcat:11.0-jdk17-temurin
RUN apt-get update \
    && apt-get install -y --no-install-recommends mariadb-client \
    && rm -rf /var/lib/apt/lists/*

RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=builder /build/target/saltair.war /tmp/saltair.war
RUN mkdir -p /usr/local/tomcat/webapps/saltair \
    && cd /usr/local/tomcat/webapps/saltair \
    && jar -xf /tmp/saltair.war \
    && rm -f /tmp/saltair.war

COPY saltair-backend/sql/saltair.sql /usr/local/share/saltair.sql
COPY docker-entrypoint.sh /usr/local/bin/docker-entrypoint.sh
RUN sed -i 's/\r$//' /usr/local/bin/docker-entrypoint.sh \
    && chmod +x /usr/local/bin/docker-entrypoint.sh

# Chạy bằng tài khoản thường (UID 10001), không dùng root. Entrypoint cần ghi vào WEB-INF/classes và conf/server.xml.
RUN groupadd --system --gid 10001 saltair \
    && useradd --system --uid 10001 --gid saltair --no-create-home --shell /usr/sbin/nologin saltair \
    && chown -R 10001:10001 /usr/local/tomcat
USER 10001:10001

EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
    CMD curl -fsS "http://localhost:${PORT:-8080}/saltair/api/home" > /dev/null || exit 1
ENTRYPOINT ["/usr/local/bin/docker-entrypoint.sh"]
