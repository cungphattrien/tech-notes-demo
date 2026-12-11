package com.moc.upload;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;

/** The API does not receive files. It only hands out a presigned URL so the browser uploads straight to the file store, and a presigned URL to view the image. */
@RestController
class ImageController {

    private final S3Client s3;
    private final S3Presigner presigner;
    private final String bucket;

    ImageController(S3Client s3, S3Presigner presigner, @Value("${s3.bucket}") String bucket) {
        this.s3 = s3;
        this.presigner = presigner;
        this.bucket = bucket;
    }

    @PostConstruct
    void createBucket() {
        try {
            s3.createBucket(b -> b.bucket(bucket));
        } catch (Exception e) {
            // the bucket already exists, ignore
        }
    }

    /** Hands out a URL to upload an image. The server chooses the object key (the user's file name is not trusted), and only the declared content type is accepted. */
    @PostMapping("/api/images/upload-url")
    Map<String, String> uploadUrl(@RequestParam String type, @RequestParam(defaultValue = "60") int seconds) {
        String key = "item-images/" + UUID.randomUUID() + ".jpg";
        PutObjectRequest put = PutObjectRequest.builder().bucket(bucket).key(key).contentType(type).build();
        String url = presigner.presignPutObject(PutObjectPresignRequest.builder()
                .signatureDuration(Duration.ofSeconds(seconds)).putObjectRequest(put).build()).url().toString();
        return Map.of("key", key, "url", url, "type", type);
    }

    /** Hands out a URL to view the image for a short time; the bucket stays private. */
    @GetMapping("/api/images/view-url")
    ResponseEntity<Map<String, String>> viewUrl(@RequestParam String key, @RequestParam(defaultValue = "60") int seconds) {
        GetObjectRequest get = GetObjectRequest.builder().bucket(bucket).key(key).build();
        String url = presigner.presignGetObject(GetObjectPresignRequest.builder()
                .signatureDuration(Duration.ofSeconds(seconds)).getObjectRequest(get).build()).url().toString();
        return ResponseEntity.ok(Map.of("url", url));
    }
}
