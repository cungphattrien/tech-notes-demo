package vn.moc.orderapi.delivery;

import java.net.http.HttpClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.resilience.annotation.EnableResilientMethods;
import org.springframework.web.client.RestClient;

// A RestClient dedicated to the delivery service: the base address and timeouts come from DeliveryProperties.
// @EnableResilientMethods: turns on @Retryable (Spring Framework 7), works through a proxy like @Transactional.
@Configuration
@EnableResilientMethods
public class DeliveryConfig {

    @Bean
    RestClient deliveryRestClient(RestClient.Builder builder, DeliveryProperties props) {
        // The JDK HttpClient: connectTimeout is set here; readTimeout is set on Spring's request factory.
        HttpClient http = HttpClient.newBuilder().connectTimeout(props.connectTimeout()).build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(props.readTimeout());
        return builder.baseUrl(props.url()).requestFactory(factory).build();
    }
}
