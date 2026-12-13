package vn.moc.orderapi.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;

// One line of the order request.
public record OrderLineRequest(
        @Positive(message = "Item code must be greater than 0") long menuItemId,
        @Positive(message = "Quantity must be greater than 0") @Max(value = 50, message = "At most 50 per line") int quantity) {
}
