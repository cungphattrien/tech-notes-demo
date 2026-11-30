package vn.moc.orderapi.baomat;

import org.springframework.security.core.AuthenticationException;

// Refresh token không có, hết hạn, đã thu hồi hoặc bị dùng lại. Trả 401: client phải đăng nhập lại.
public class RefreshTokenKhongHopLeException extends AuthenticationException {

    public RefreshTokenKhongHopLeException(String message) {
        super(message);
    }
}
