package vn.moc.orderapi;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

// The paging cursor: "what is the id of the last order of the previous page". The client sees only an opaque string and should not
// assemble or guess its content; thanks to that, the way it is computed can change later (adding created_at, adding filters) without breaking clients.
// Base64 encoding only makes the string look like a black box. It is not security: anyone can decode base64 and read it.
public final class Cursor {

    private static final String PREFIX = "id:";

    private Cursor() {
    }

    public static String ma(long lastId) {
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString((PREFIX + lastId).getBytes(StandardCharsets.UTF_8));
    }

    public static long decode(String cursor) {
        try {
            String owner = new String(Base64.getUrlDecoder().decode(cursor), StandardCharsets.UTF_8);
            if (owner.startsWith(PREFIX)) {
                return Long.parseLong(owner.substring(PREFIX.length()));
            }
        } catch (IllegalArgumentException e) {
            // fall into the 400 error below (NumberFormatException is also an IllegalArgumentException)
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The 'after' cursor is invalid");
    }
}
