# syntax=docker/dockerfile:1

# ---------- Build stage ----------
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app

# Cache dependencies
COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn clean package -DskipTests -B

# ---------- Run stage ----------
FROM eclipse-temurin:17-jre
WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

# Thư mục lưu ảnh upload (mount volume để không mất khi tạo lại container)
ENV APP_UPLOAD_DIR=/app/uploads
RUN useradd --system --no-create-home appuser \
    && mkdir -p /app/uploads \
    && chown -R appuser:appuser /app
VOLUME ["/app/uploads"]

USER appuser
EXPOSE 8080

# Cấu hình (DB_URL, DB_USERNAME, DB_PASSWORD, JWT_SECRET, FRONTEND_URL, ...)
# truyền qua biến môi trường lúc chạy container, xem .env.example
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
