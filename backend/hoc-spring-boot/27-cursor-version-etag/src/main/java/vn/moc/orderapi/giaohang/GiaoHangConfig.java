package vn.moc.orderapi.giaohang;

import java.net.http.HttpClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.resilience.annotation.EnableResilientMethods;
import org.springframework.web.client.RestClient;

// RestClient riêng cho dịch vụ giao hàng: địa chỉ gốc và timeout lấy từ GiaoHangProperties.
// @EnableResilientMethods: bật @Retryable (Spring Framework 7), chạy qua proxy như @Transactional.
@Configuration
@EnableResilientMethods
public class GiaoHangConfig {

    @Bean
    RestClient restClientGiaoHang(RestClient.Builder builder, GiaoHangProperties props) {
        // HttpClient của JDK: connectTimeout đặt ở đây; readTimeout đặt trên request factory của Spring.
        HttpClient http = HttpClient.newBuilder().connectTimeout(props.connectTimeout()).build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(props.readTimeout());
        return builder.baseUrl(props.url()).requestFactory(factory).build();
    }
}
