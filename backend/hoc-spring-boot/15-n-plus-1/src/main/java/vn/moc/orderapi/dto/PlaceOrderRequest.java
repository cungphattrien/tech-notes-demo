package vn.moc.orderapi.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

// The order request. @Valid on the list elements: also checks every line inside.
// @NotNull rejects a missing lines field; @Size(min = 1) rejects an empty list. Using @NotEmpty together with @Size(min = 1)
// would report an empty list as two errors with the same meaning.
public record PlaceOrderRequest(
        @NotBlank(message = "Customer name must not be blank") @Size(max = 100, message = "Customer name is at most 100 characters") String customerName,
        @NotNull(message = "The item list is missing") @Size(min = 1, max = 20, message = "An order has from 1 to 20 item lines") List<@Valid OrderLineRequest> lines) {
}
