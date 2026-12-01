package vn.moc.orderapi.baomat;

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

// Lỗi 401 và 403 sinh ra TRONG chuỗi filter (thiếu token, token sai, luật URL từ chối) không đi qua
// @RestControllerAdvice, vì request chưa tới DispatcherServlet. Mặc định chúng có thân rỗng.
// Class này viết ProblemDetail giống XuLyLoiToanCuc, và giữ header WWW-Authenticate của chuẩn Bearer.
@Component
public class BaoMatLoiHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final BearerTokenAuthenticationEntryPoint bearer401 = new BearerTokenAuthenticationEntryPoint();
    private final BearerTokenAccessDeniedHandler bearer403 = new BearerTokenAccessDeniedHandler();
    private final JsonMapper json;

    public BaoMatLoiHandler(JsonMapper json) {
        this.json = json;
    }

    // 401: chưa xác thực được.
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException ex)
            throws IOException {
        bearer401.commence(request, response, ex);          // đặt 401 và WWW-Authenticate (lý do: invalid_token...)
        viet(request, response, HttpStatus.UNAUTHORIZED, "Cần đăng nhập",
                "Thiếu access token, token sai hoặc đã hết hạn");
    }

    // 403: đã xác thực nhưng không đủ quyền theo luật URL.
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException ex)
            throws IOException {
        bearer403.handle(request, response, ex);
        viet(request, response, HttpStatus.FORBIDDEN, "Không đủ quyền", "Tài khoản của bạn không có quyền làm việc này");
    }

    private void viet(HttpServletRequest request, HttpServletResponse response, HttpStatus status,
                      String title, String detail) throws IOException {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setTitle(title);
        pd.setInstance(URI.create(request.getRequestURI()));
        String requestId = MDC.get("requestId");           // ThoiGianFilter chạy trước Security nên đã đặt mã này
        if (requestId != null) {
            pd.setProperty("requestId", requestId);
        }
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        json.writeValue(response.getOutputStream(), pd);
    }
}
