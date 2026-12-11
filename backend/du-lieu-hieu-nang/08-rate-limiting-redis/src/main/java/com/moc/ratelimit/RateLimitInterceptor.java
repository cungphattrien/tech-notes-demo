package com.moc.ratelimit;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;

/** Blocks requests before they reach the controller. Over the limit it returns 429 with Retry-After; if Redis fails it lets the request pass (fail open) and marks it in a header. */
@Component
class RateLimitInterceptor implements HandlerInterceptor {

    private final RateLimiter rateLimiter;
    private final int limit;

    RateLimitInterceptor(RateLimiter rateLimiter, @Value("${moc.rate-limit.limit}") int limit) {
        this.rateLimiter = rateLimiter;
        this.limit = limit;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String apiKey = request.getHeader("X-Api-Key");
        String key = (apiKey != null && !apiKey.isBlank()) ? "key:" + apiKey : "ip:" + request.getRemoteAddr();
        try {
            RateLimiter.Decision decision = rateLimiter.tryAcquire(key);
            response.setHeader("X-RateLimit-Limit", String.valueOf(limit));
            response.setHeader("X-RateLimit-Remaining", String.valueOf(Math.max(0, limit - decision.used())));
            if (decision.allowed()) return true;

            long seconds = (long) Math.ceil(decision.waitMs() / 1000.0);
            response.setStatus(429);
            response.setHeader("Retry-After", String.valueOf(seconds));
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"error\":\"Too many requests\",\"retryAfterSeconds\":" + seconds + "}");
            return false;
        } catch (DataAccessException e) {
            // Redis does not answer: prefer to keep the API running instead of blocking every customer (fail open). This is a choice, not a mandatory default.
            System.out.println("Could not ask Redis, skipping the limit: " + e.getClass().getSimpleName());
            response.setHeader("X-RateLimit-Status", "skipped-because-of-redis-error");
            return true;
        }
    }
}
