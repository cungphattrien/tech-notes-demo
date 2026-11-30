package vn.moc.orderapi.baomat;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController {

    public record DangNhapRequest(@NotBlank String username, @NotBlank String password) {
    }

    public record RefreshRequest(@NotBlank String refreshToken) {
    }

    public record TokenResponse(String accessToken, String tokenType, long expiresIn, String refreshToken) {
    }

    private final AuthenticationManager authenticationManager;
    private final TokenService tokens;
    private final RefreshTokenService refreshTokens;
    private final TaiKhoanRepository taiKhoan;

    public AuthController(AuthenticationManager authenticationManager, TokenService tokens,
                          RefreshTokenService refreshTokens, TaiKhoanRepository taiKhoan) {
        this.authenticationManager = authenticationManager;
        this.tokens = tokens;
        this.refreshTokens = refreshTokens;
        this.taiKhoan = taiKhoan;
    }

    // Sai tên hoặc sai mật khẩu: authenticate ném BadCredentialsException, XuLyLoiToanCuc đổi thành 401.
    @PostMapping("/auth/login")
    public TokenResponse dangNhap(@Valid @RequestBody DangNhapRequest body) {
        Authentication daXacThuc = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(body.username(), body.password()));
        TaiKhoan tk = taiKhoan.findByUsername(daXacThuc.getName()).orElseThrow();
        return traToken(tk, refreshTokens.capMoi(tk));
    }

    // Đổi refresh token lấy cặp token mới. Không cần access token: lúc gọi, access token thường đã hết hạn.
    @PostMapping("/auth/refresh")
    public TokenResponse doiToken(@Valid @RequestBody RefreshRequest body) {
        RefreshTokenService.DaCap moi = refreshTokens.doi(body.refreshToken());
        return traToken(moi.taiKhoan(), moi.giaTri());
    }

    @PostMapping("/auth/logout")
    public ResponseEntity<Void> dangXuat(@Valid @RequestBody RefreshRequest body) {
        refreshTokens.thuHoi(body.refreshToken());
        return ResponseEntity.noContent().build();
    }

    private TokenResponse traToken(TaiKhoan tk, String refreshToken) {
        TokenService.Token access = tokens.taoAccessToken(tk.getUsername(), tk.getRole());
        return new TokenResponse(access.giaTri(), "Bearer", access.hetHanSauGiay(), refreshToken);
    }
}
