# Cách 1: jar đã được build sẵn bên ngoài (target/order-api-0.0.1-SNAPSHOT.jar), Dockerfile chỉ chép jar vào và chạy.
FROM eclipse-temurin:25-jdk
WORKDIR /app
COPY target/order-api-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
