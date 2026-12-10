package vn.moc.gioihan;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;

/** Chặn request trước khi tới controller. Quá giới hạn thì trả 429 kèm Retry-After; Redis hỏng thì cho qua (mở cửa) và ghi dấu vào header. */
@Component
class GioiHanInterceptor implements HandlerInterceptor {

    private final GioiHan gioiHan;
    private final int soLuong;

    GioiHanInterceptor(GioiHan gioiHan, @Value("${moc.gioi-han.so-luong}") int soLuong) {
        this.gioiHan = gioiHan;
        this.soLuong = soLuong;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String api = request.getHeader("X-Api-Key");
        String khoa = (api != null && !api.isBlank()) ? "key:" + api : "ip:" + request.getRemoteAddr();
        try {
            GioiHan.KetQua kq = gioiHan.thu(khoa);
            response.setHeader("X-RateLimit-Limit", String.valueOf(soLuong));
            response.setHeader("X-RateLimit-Remaining", String.valueOf(Math.max(0, soLuong - kq.daDung())));
            if (kq.choPhep()) return true;

            long giay = (long) Math.ceil(kq.choMs() / 1000.0);
            response.setStatus(429);
            response.setHeader("Retry-After", String.valueOf(giay));
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"loi\":\"Gọi quá nhanh\",\"thuLaiSauGiay\":" + giay + "}");
            return false;
        } catch (DataAccessException e) {
            // Redis không trả lời: ưu tiên để API vẫn chạy thay vì chặn hết khách (mở cửa). Đây là một lựa chọn, không phải mặc định bắt buộc.
            System.out.println("Không hỏi được Redis, bỏ qua giới hạn: " + e.getClass().getSimpleName());
            response.setHeader("X-RateLimit-Trang-Thai", "bo-qua-vi-loi-redis");
            return true;
        }
    }
}
