package vn.moc.orderapi.delivery;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

// moc.delivery.*: the address of the delivery service and the time limits when calling it.
// connectTimeout: how long to wait at most to open a connection. readTimeout: once connected, how long to wait at most for the answer.
@ConfigurationProperties(prefix = "moc.delivery")
public record DeliveryProperties(String url, Duration connectTimeout, Duration readTimeout) {
}
