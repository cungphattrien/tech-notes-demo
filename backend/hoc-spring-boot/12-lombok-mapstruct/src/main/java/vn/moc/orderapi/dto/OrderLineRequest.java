package vn.moc.orderapi.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;

// One line of the order request.
public record OrderLineRequest(
        @Positive long menuItemId,
        @Positive @Max(50) int quantity) {
}
