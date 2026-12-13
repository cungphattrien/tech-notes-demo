package vn.moc.orderapi;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

// The filter sits BEFORE the DispatcherServlet: it sees every request, even ones that reach no controller.
@Component
public class TimingFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        long start = System.nanoTime();
        System.out.println("[filter] in   " + request.getMethod() + " " + request.getRequestURI());
        try {
            chain.doFilter(request, response); // pass on: to the next filter, then to the DispatcherServlet
        } finally {
            long ms = (System.nanoTime() - start) / 1_000_000;
            System.out.println("[filter] out  " + response.getStatus() + " after " + ms + " ms");
        }
    }
}
