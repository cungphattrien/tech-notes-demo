# Way 1: the jar is already built outside (target/order-api-0.0.1-SNAPSHOT.jar), the Dockerfile only copies the jar in and runs it.
FROM eclipse-temurin:25-jdk
WORKDIR /app
COPY target/order-api-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
