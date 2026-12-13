package vn.moc.orderapi.dto;

import java.time.LocalDateTime;

// One log row returned to the client.
public record OrderEventResponse(String type, String note, LocalDateTime createdAt) {
}
