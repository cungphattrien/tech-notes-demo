package vn.moc.orderapi;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// Register the interceptor with Spring MVC. Without this step RequestLogInterceptor is just an idle bean.
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final RequestLogInterceptor logRequest;

    public WebConfig(RequestLogInterceptor logRequest) {
        this.logRequest = logRequest;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(logRequest).addPathPatterns("/menu/**", "/discount");
    }
}
