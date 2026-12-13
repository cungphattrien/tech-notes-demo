package vn.moc.orderapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

// Data the client sends when adding or editing an item. Only the fields the client may send (no id).
public record ItemRequest(
        @NotBlank(message = "Item name must not be blank") @Size(max = 100, message = "Item name is at most 100 characters") String name,
        @Positive(message = "Price must be greater than 0") long price,
        @Size(max = 500, message = "Description is at most 500 characters") String description) {
}
