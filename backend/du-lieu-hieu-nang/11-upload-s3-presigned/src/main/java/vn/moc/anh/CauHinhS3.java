package vn.moc.anh;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

import java.net.URI;

/**
 * Hai địa chỉ khác nhau: ứng dụng nói chuyện với kho file qua địa chỉ trong mạng Docker (s3.endpoint),
 * còn URL ký sẵn phải mang địa chỉ mà người dùng thật sự gọi tới (s3.public-endpoint), vì chữ ký có cả tên máy chủ.
 */
@Configuration
class CauHinhS3 {

    @Bean
    StaticCredentialsProvider khoa(@Value("${s3.access-key}") String ak, @Value("${s3.secret-key}") String sk) {
        return StaticCredentialsProvider.create(AwsBasicCredentials.create(ak, sk));
    }

    @Bean
    S3Client s3Client(StaticCredentialsProvider khoa, @Value("${s3.endpoint}") String endpoint) {
        return S3Client.builder()
                .httpClient(UrlConnectionHttpClient.create())
                .region(Region.AP_SOUTHEAST_1)
                .endpointOverride(URI.create(endpoint))
                .credentialsProvider(khoa)
                .serviceConfiguration(S3Configuration.builder().pathStyleAccessEnabled(true).build())
                .build();
    }

    @Bean
    S3Presigner s3Presigner(StaticCredentialsProvider khoa, @Value("${s3.public-endpoint}") String publicEndpoint) {
        return S3Presigner.builder()
                .region(Region.AP_SOUTHEAST_1)
                .endpointOverride(URI.create(publicEndpoint))
                .credentialsProvider(khoa)
                .serviceConfiguration(S3Configuration.builder().pathStyleAccessEnabled(true).build())
                .build();
    }
}
