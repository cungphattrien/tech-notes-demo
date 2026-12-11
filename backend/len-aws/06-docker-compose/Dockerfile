# The image of the application: multi-stage build, the jar split into layers, run as a normal user (like the previous part).
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q dependency:go-offline
COPY src src
RUN mvn -q package -DskipTests
RUN cp target/order-api-0.0.1-SNAPSHOT.jar application.jar \
 && java -Djarmode=tools -jar application.jar extract --layers --destination /app/extracted

FROM eclipse-temurin:25-jre
RUN useradd --system --create-home moc
USER moc
WORKDIR /app
COPY --from=build --chown=moc:moc /app/extracted/dependencies/ ./
COPY --from=build --chown=moc:moc /app/extracted/spring-boot-loader/ ./
COPY --from=build --chown=moc:moc /app/extracted/snapshot-dependencies/ ./
COPY --from=build --chown=moc:moc /app/extracted/application/ ./
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "application.jar"]
