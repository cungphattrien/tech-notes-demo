package com.moc.ratelimit;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
class WebConfig implements WebMvcConfigurer {

    private final RateLimitInterceptor interceptor;

    WebConfig(RateLimitInterceptor interceptor) {
        this.interceptor = interceptor;
    }

    /** Only the /api/** paths are limited; /health is not. */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(interceptor).addPathPatterns("/api/**");
    }
}
