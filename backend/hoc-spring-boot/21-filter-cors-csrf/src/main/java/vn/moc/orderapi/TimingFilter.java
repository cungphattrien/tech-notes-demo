package vn.moc.orderapi;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

// Write one log line per request, with a request id so the lines of one request can be grouped.
// HIGHEST_PRECEDENCE: runs BEFORE the Spring Security filter chain (order -100). Without it this filter runs later,
// so a request blocked by Security (401) has no log line and no X-Request-Id.
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TimingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(TimingFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String requestId = UUID.randomUUID().toString().substring(0, 8);
        MDC.put("requestId", requestId);          // every log line on this thread will carry this id
        response.setHeader("X-Request-Id", requestId);
        long start = System.nanoTime();
        boolean coException = false;
        try {
            chain.doFilter(request, response);
        } catch (IOException | ServletException | RuntimeException e) {
            // The exception flies out of Spring before Tomcat gets to set status 500, so response.getStatus() is still 200.
            coException = true;
            throw e;
        } finally {
            long ms = (System.nanoTime() - start) / 1_000_000;
            int status = coException ? 500 : response.getStatus();
            log.info("{} {} -> {} after {} ms", request.getMethod(), request.getRequestURI(), status, ms);
            MDC.remove("requestId");              // the thread will be reused for another request
        }
    }
}
