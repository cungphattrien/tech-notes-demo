# Part 11 (stage 3): Uploading files to S3 with a presigned URL

A Spring Boot 4.1.2 application (AWS SDK for Java v2 2.46.7) that does not receive files. It hands out a presigned URL so the customer uploads an image straight to the file store, and another presigned URL to view the image for a short time.

NOTE: the file store here is SeaweedFS (compatible with the S3 API), NOT the real AWS S3. The signature is computed the same way as in S3, so the Java code does not change, but error messages, limits and detailed behaviour can differ from the real S3.

## Run

```
docker compose up -d      # the first run downloads the SeaweedFS image (~1 GB) and the Maven libraries; wait for the line "Started UploadApplication" in `docker compose logs app`
sh scenario.sh            # needs curl; sample result: sample-output.txt
docker compose down -v
```

The keys in `compose.yaml` and `s3-seaweed.json` are only for local experiments.
