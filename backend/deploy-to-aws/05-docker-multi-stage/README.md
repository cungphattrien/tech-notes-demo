# Part 5 (stage 4): Docker multi-stage and layered jar for Spring Boot

Series: Deploy Spring Boot to AWS with CI/CD (`deploy-spring-boot-aws`). Follows part 4 (`../04-docker-spring-boot/`): the same trimmed-down `order-api`
(Spring Boot 4.1.2, Java 25, only Spring MVC) with `/health`, `/info`, `/orders/{id}`. The data of the Moc shop is illustrative.

Three Dockerfiles, each improves one thing over the previous one:

- `Dockerfile.1-two-stage`: two stages. The `build` stage (Maven + JDK) builds the jar, the run stage has only the JRE and the jar. The image no longer carries Maven and the JDK.
- `Dockerfile.2-cache-libraries`: copies `pom.xml` and downloads the libraries (`mvn dependency:go-offline`) before copying `src`, so the libraries layer is cached when only the code changes.
- `Dockerfile.3-layered-jar`: splits the jar into layers with `java -Djarmode=tools -jar application.jar extract --layers`, then copies each layer into the image
  (the libraries that rarely change are at the bottom, your code is on top), and runs as the user `moc` instead of root.

## Run

```bash
docker build -f Dockerfile.3-layered-jar -t order-api:layered .
docker run -d --name order-api -p 8081:8080 order-api:layered
curl http://localhost:8081/health
docker stop order-api && docker rm order-api

bash run-demo.sh       # runs the whole script: image sizes, build time the first time and after changing one line of code (takes about 10 minutes)
```

On Git Bash for Windows set `MSYS_NO_PATHCONV=1` (`run-demo.sh` already does). `run-demo.sh` deletes the build cache of Docker (`docker builder prune -af`) and the
`order-api` images before every "first time" measurement, and puts `InfoController.java` back to the original at the end of every measurement. `sample-output.txt` is the output of one run on the measuring machine
(12 cores, Docker Desktop, network available); the build times, the container ids and the dates in the log differ between runs. Clean up: `docker rmi order-api:two-stage order-api:cache-libraries order-api:layered`
and `docker volume rm moc-m2-demo`.
