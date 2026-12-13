package vn.moc.orderapi;

import java.net.URI;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.accept.StandardApiVersionDeprecationHandler;
import org.springframework.web.servlet.config.annotation.ApiVersionConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// How the API-Version header is read and the default version are in application.yml (spring.mvc.apiversion).
// The part with no property to set: tell the client that version 1.0 is going away, with the headers
// Deprecation, Sunset and Link (RFC 9745, RFC 8594). The dates below are examples of the demo.
@Configuration
public class ApiVersionConfig implements WebMvcConfigurer {

    @Override
    public void configureApiVersioning(ApiVersionConfigurer configurer) {
        ZoneId zone = ZoneId.of("GMT");   // the Sunset header is an HTTP-date, computed in GMT
        StandardApiVersionDeprecationHandler deprecationHandler = new StandardApiVersionDeprecationHandler();
        deprecationHandler.configureVersion("1.0")
                .setDeprecationDate(ZonedDateTime.of(2026, 12, 17, 0, 0, 0, 0, zone))
                .setSunsetDate(ZonedDateTime.of(2027, 6, 30, 0, 0, 0, 0, zone))
                .setDeprecationLink(URI.create("https://quanmoc.example/api/upgrade-to-2-0"));
        configurer.setDeprecationHandler(deprecationHandler);
    }
}
