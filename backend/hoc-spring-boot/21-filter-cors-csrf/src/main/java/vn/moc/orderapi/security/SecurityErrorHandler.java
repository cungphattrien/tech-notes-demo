package vn.moc.orderapi.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URI;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.oauth2.server.resource.web.access.BearerTokenAccessDeniedHandler;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

// The 401 and 403 errors produced INSIDE the filter chain (missing token, bad token, URL rule refusal) do not pass through
// @RestControllerAdvice, because the request has not reached the DispatcherServlet. By default they have an empty body.
// This class writes a ProblemDetail like GlobalExceptionHandler, and keeps the WWW-Authenticate header of the Bearer standard.
@Component
public class SecurityErrorHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final BearerTokenAuthenticationEntryPoint bearer401 = new BearerTokenAuthenticationEntryPoint();
    private final BearerTokenAccessDeniedHandler bearer403 = new BearerTokenAccessDeniedHandler();
    private final JsonMapper json;

    public SecurityErrorHandler(JsonMapper json) {
        this.json = json;
    }

    // 401: authentication failed.
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException ex)
            throws IOException {
        bearer401.commence(request, response, ex);          // sets 401 and WWW-Authenticate (reason: invalid_token...)
        write(request, response, HttpStatus.UNAUTHORIZED, "Login required",
                "The access token is missing, wrong or expired");
    }

    // 403: authenticated but without enough permission under the URL rule.
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException ex)
            throws IOException {
        bearer403.handle(request, response, ex);
        write(request, response, HttpStatus.FORBIDDEN, "Not enough permission", "Your account has no permission to do this");
    }

    private void write(HttpServletRequest request, HttpServletResponse response, HttpStatus status,
                      String title, String detail) throws IOException {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setTitle(title);
        pd.setInstance(URI.create(request.getRequestURI()));
        String requestId = MDC.get("requestId");           // TimingFilter runs before Security so it has already set this id
        if (requestId != null) {
            pd.setProperty("requestId", requestId);
        }
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        json.writeValue(response.getOutputStream(), pd);
    }
}
