# One image holds all five programs; compose picks which main class to start.
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /build
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src src
RUN mvn -q -B package dependency:copy-dependencies -DoutputDirectory=target/lib

FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /build/target/classes classes
COPY --from=build /build/target/lib lib
# The same heap limit for every process, so the memory comparison is fair.
ENV JAVA_TOOL_OPTIONS="-Xmx128m"
ENTRYPOINT ["java", "-cp", "classes:lib/*"]
