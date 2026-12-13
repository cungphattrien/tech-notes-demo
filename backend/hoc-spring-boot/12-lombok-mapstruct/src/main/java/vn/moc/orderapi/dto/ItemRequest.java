package vn.moc.orderapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

// Data the client sends when adding or editing an item. Only the fields the client may send (no id).
public record ItemRequest(
        @NotBlank @Size(max = 100) String name,
        @Positive long price,
        @Size(max = 500) String description) {
}
