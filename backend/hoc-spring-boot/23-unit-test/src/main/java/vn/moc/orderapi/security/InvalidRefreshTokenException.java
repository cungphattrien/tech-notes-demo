package vn.moc.orderapi.security;

import org.springframework.security.core.AuthenticationException;

// The refresh token does not exist, is expired, revoked or was reused. Returns 401: the client must log in again.
public class InvalidRefreshTokenException extends AuthenticationException {

    public InvalidRefreshTokenException(String message) {
        super(message);
    }
}
