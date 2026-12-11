package vn.moc.anh;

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

/** API không nhận file. Nó chỉ cấp một URL ký sẵn để trình duyệt tải thẳng lên kho file, và một URL ký sẵn để xem ảnh. */
@RestController
class AnhController {

    private final S3Client s3;
    private final S3Presigner presigner;
    private final String bucket;

    AnhController(S3Client s3, S3Presigner presigner, @Value("${s3.bucket}") String bucket) {
        this.s3 = s3;
        this.presigner = presigner;
        this.bucket = bucket;
    }

    @PostConstruct
    void taoBucket() {
        try {
            s3.createBucket(b -> b.bucket(bucket));
        } catch (Exception e) {
            // bucket đã có thì bỏ qua
        }
    }

    /** Cấp URL để tải ảnh lên. Khóa đối tượng do server đặt (không tin tên file của người dùng), chỉ nhận đúng loại nội dung đã khai. */
    @PostMapping("/api/anh/url-tai-len")
    Map<String, String> urlTaiLen(@RequestParam String loai, @RequestParam(defaultValue = "60") int giay) {
        String khoa = "anh-mon/" + UUID.randomUUID() + ".jpg";
        PutObjectRequest put = PutObjectRequest.builder().bucket(bucket).key(khoa).contentType(loai).build();
        String url = presigner.presignPutObject(PutObjectPresignRequest.builder()
                .signatureDuration(Duration.ofSeconds(giay)).putObjectRequest(put).build()).url().toString();
        return Map.of("khoa", khoa, "url", url, "loai", loai);
    }

    /** Cấp URL để xem ảnh trong thời gian ngắn; bucket vẫn riêng tư. */
    @GetMapping("/api/anh/url-xem")
    ResponseEntity<Map<String, String>> urlXem(@RequestParam String khoa, @RequestParam(defaultValue = "60") int giay) {
        GetObjectRequest get = GetObjectRequest.builder().bucket(bucket).key(khoa).build();
        String url = presigner.presignGetObject(GetObjectPresignRequest.builder()
                .signatureDuration(Duration.ofSeconds(giay)).getObjectRequest(get).build()).url().toString();
        return ResponseEntity.ok(Map.of("url", url));
    }
}
