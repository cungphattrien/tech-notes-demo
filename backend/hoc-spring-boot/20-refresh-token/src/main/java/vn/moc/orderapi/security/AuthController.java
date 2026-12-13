package vn.moc.orderapi.security;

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

    public record LoginRequest(@NotBlank String username, @NotBlank String password) {
    }

    public record RefreshRequest(@NotBlank String refreshToken) {
    }

    public record TokenResponse(String accessToken, String tokenType, long expiresIn, String refreshToken) {
    }

    private final AuthenticationManager authenticationManager;
    private final TokenService tokens;
    private final RefreshTokenService refreshTokens;
    private final AccountRepository account;

    public AuthController(AuthenticationManager authenticationManager, TokenService tokens,
                          RefreshTokenService refreshTokens, AccountRepository account) {
        this.authenticationManager = authenticationManager;
        this.tokens = tokens;
        this.refreshTokens = refreshTokens;
        this.account = account;
    }

    // Wrong name or password: authenticate throws BadCredentialsException, GlobalExceptionHandler turns it into 401.
    @PostMapping("/auth/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest body) {
        Authentication authenticated = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(body.username(), body.password()));
        Account foundAccount = account.findByUsername(authenticated.getName()).orElseThrow();
        return returnToken(foundAccount, refreshTokens.issueNew(foundAccount));
    }

    // Exchange a refresh token for a new pair of tokens. No access token needed: by then the access token has usually expired.
    @PostMapping("/auth/refresh")
    public TokenResponse refreshToken(@Valid @RequestBody RefreshRequest body) {
        RefreshTokenService.Issued created = refreshTokens.refresh(body.refreshToken());
        return returnToken(created.account(), created.value());
    }

    @PostMapping("/auth/logout")
    public ResponseEntity<Void> logout(@Valid @RequestBody RefreshRequest body) {
        refreshTokens.revoke(body.refreshToken());
        return ResponseEntity.noContent().build();
    }

    private TokenResponse returnToken(Account foundAccount, String refreshToken) {
        TokenService.Token access = tokens.createAccessToken(foundAccount.getUsername(), foundAccount.getRole());
        return new TokenResponse(access.value(), "Bearer", access.expiresInSeconds(), refreshToken);
    }
}
