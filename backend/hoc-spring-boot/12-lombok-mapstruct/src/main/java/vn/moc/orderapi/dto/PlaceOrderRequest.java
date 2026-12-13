package vn.moc.orderapi.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

// The order request. @Valid on the list elements: also checks every line inside.
// min = 1 in @Size repeats the idea of @NotEmpty so that the OpenAPI document records minItems: 1.
public record PlaceOrderRequest(
        @NotBlank @Size(max = 100) String customerName,
        @NotEmpty @Size(min = 1, max = 20) List<@Valid OrderLineRequest> lines) {
}
