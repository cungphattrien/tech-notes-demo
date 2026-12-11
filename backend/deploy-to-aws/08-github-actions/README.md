# Part 8 (stage 4): GitHub Actions, test, build and push the image automatically for Spring Boot

Series: Deploy Spring Boot to AWS with CI/CD (`deploy-spring-boot-aws`). A trimmed-down `order-api` (Spring Boot 4.1.2, Java 25) with the rule of the Moc shop (an order of 100,000 dong or more gets 10% off, `TotalCalculator.java`),
three JUnit tests and one test that starts the application. The data of the Moc shop is illustrative.

- `.github/workflows/ci.yml`: a workflow with the job `test` (`mvn -B verify`) and the job `image` (builds and pushes the image to GHCR, only on a push to `main` and when the job `test` is green).
  GitHub only runs workflows in `.github/workflows/` at the **root of the repo**; to use it for real, copy this file into your repo (and adjust `context` if the application is not at the root of the repo).
- `bad-example/ci-wrong.yml`: a workflow that is wrong on purpose to see what `actionlint` says. Do not use it for real.
- `run-demo.sh`: runs on your machine what the workflow will do (actionlint, `mvn -B verify`, build the image), with Docker.

## Not possible here

I did not run the workflow on a real GitHub (it needs a repo on GitHub), and I did not push the image to GHCR (it needs the `GITHUB_TOKEN` of a real run). `run-demo.sh` only runs the equivalent commands and checks the syntax with `actionlint`.
The versions of the actions in the workflow (`actions/checkout` v7, `actions/setup-java` v6, `docker/setup-buildx-action` v4, `docker/login-action` v4, `docker/metadata-action` v6, `docker/build-push-action` v7) were taken from the release page of every action on 10/12/2026;
check them again when you use them.

## Run

```bash
bash run-demo.sh        # needs Docker; the first run takes a few minutes to download libraries. On Git Bash for Windows the script already sets MSYS_NO_PATHCONV=1
```

`sample-output.txt` is the output of one run. Clean up: `docker rmi order-api:sha-<commit hash>` and `docker volume rm moc-m2-demo`.
