package vn.moc.orderapi;

import java.net.URI;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.accept.StandardApiVersionDeprecationHandler;
import org.springframework.web.servlet.config.annotation.ApiVersionConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// Cách đọc header API-Version và phiên bản mặc định nằm trong application.yml (spring.mvc.apiversion).
// Phần việc không có thuộc tính để đặt: báo cho client biết phiên bản 1.0 sắp bị bỏ, bằng các header
// Deprecation, Sunset và Link (RFC 9745, RFC 8594). Ngày tháng dưới đây là ví dụ của demo.
@Configuration
public class PhienBanApiConfig implements WebMvcConfigurer {

    @Override
    public void configureApiVersioning(ApiVersionConfigurer configurer) {
        ZoneId gio = ZoneId.of("GMT");   // header Sunset là HTTP-date, tính theo GMT
        StandardApiVersionDeprecationHandler baoCu = new StandardApiVersionDeprecationHandler();
        baoCu.configureVersion("1.0")
                .setDeprecationDate(ZonedDateTime.of(2026, 12, 17, 0, 0, 0, 0, gio))
                .setSunsetDate(ZonedDateTime.of(2027, 6, 30, 0, 0, 0, 0, gio))
                .setDeprecationLink(URI.create("https://quanmoc.example/api/chuyen-sang-2-0"));
        configurer.setDeprecationHandler(baoCu);
    }
}
