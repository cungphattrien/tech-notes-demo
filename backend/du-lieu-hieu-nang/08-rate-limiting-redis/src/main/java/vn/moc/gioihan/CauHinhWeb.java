package vn.moc.gioihan;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
class CauHinhWeb implements WebMvcConfigurer {

    private final GioiHanInterceptor interceptor;

    CauHinhWeb(GioiHanInterceptor interceptor) {
        this.interceptor = interceptor;
    }

    /** Chỉ các đường dẫn /api/** bị giới hạn; /health thì không. */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(interceptor).addPathPatterns("/api/**");
    }
}
