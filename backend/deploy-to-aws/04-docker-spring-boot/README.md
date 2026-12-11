# Part 4 (stage 4): Docker from scratch, packaging a Spring Boot app

Series: Deploy Spring Boot to AWS with CI/CD (`deploy-spring-boot-aws`). This part is independent and does not need the full `order-api`:
`src/` is a trimmed-down `order-api` (Spring Boot 4.1.2, Java 25, only Spring MVC, no database) with three endpoints
`/health`, `/info` (the shop name is read from the environment variable `MOC_SHOP_NAME`, the host id, the Java version) and `/orders/{id}`. The data of the Moc shop is illustrative.

Two ways to write the Dockerfile to compare: `Dockerfile` copies a jar that was already built into the image `eclipse-temurin:25-jdk`;
`Dockerfile.build-in-image` builds the jar inside the image (one stage, base `maven:3.9-eclipse-temurin-25`, with the file
`Dockerfile.build-in-image.dockerignore` so the `target` folder of your machine does not get in).

## Run

```bash
# Build the jar (Maven in a container, libraries kept in the volume moc-m2-demo), then build and run the image:
docker run --rm -v "$PWD":/app -v moc-m2-demo:/root/.m2 -w /app maven:3.9-eclipse-temurin-25 mvn -q package -DskipTests
docker build -t order-api:1 .
docker run -d --name order-api -p 8081:8080 -e MOC_SHOP_NAME='Moc Saigon' order-api:1
curl http://localhost:8081/info
docker stop order-api && docker rm order-api

bash run-demo.sh       # or run the whole script, with the time and size measurements
```

On Git Bash for Windows set `MSYS_NO_PATHCONV=1` and use `$(pwd -W)` instead of `$PWD` when mounting a volume (`run-demo.sh` already does).
`sample-output.txt` is the output of one run on the measuring machine (12 cores, Docker Desktop, network available); the build times, the container ids and the dates in the log
differ between runs. `run-demo.sh` deletes the build cache of Docker (`docker builder prune -af`) and the `order-api` images before it runs,
and puts `InfoController.java` back to the original at the end. Clean up: `docker rmi order-api:1 order-api:2` and `docker volume rm moc-m2-demo`.
