package vn.moc.orderapi.baomat;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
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

    public record DangNhapResponse(String accessToken, String tokenType, long expiresIn) {
    }

    private final AuthenticationManager authenticationManager;
    private final TokenService tokens;

    public AuthController(AuthenticationManager authenticationManager, TokenService tokens) {
        this.authenticationManager = authenticationManager;
        this.tokens = tokens;
    }

    // Sai tên hoặc sai mật khẩu: authenticate ném BadCredentialsException, XuLyLoiToanCuc đổi thành 401.
    @PostMapping("/auth/login")
    public DangNhapResponse dangNhap(@Valid @RequestBody DangNhapRequest body) {
        Authentication daXacThuc = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(body.username(), body.password()));
        TokenService.Token token = tokens.taoAccessToken(daXacThuc.getName());
        return new DangNhapResponse(token.giaTri(), "Bearer", token.hetHanSauGiay());
    }
}
