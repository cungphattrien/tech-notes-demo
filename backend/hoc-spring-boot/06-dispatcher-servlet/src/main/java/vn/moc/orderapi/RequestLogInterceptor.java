package vn.moc.orderapi;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

// The interceptor sits INSIDE the DispatcherServlet: it runs only once a handler is found, and knows which handler it is.
@Component
public class RequestLogInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        System.out.println("[interceptor] preHandle       handler = " + handler);
        return true; // returning false makes the DispatcherServlet stop here, and the controller is not called
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler,
                           ModelAndView modelAndView) {
        System.out.println("[interceptor] postHandle      status = " + response.getStatus());
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler,
                                Exception ex) {
        System.out.println("[interceptor] afterCompletion status = " + response.getStatus() + ", error = " + ex);
    }
}
