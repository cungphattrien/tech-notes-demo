package vn.moc.orderapi.dto;

import java.time.LocalDateTime;
import java.util.List;
import vn.moc.orderapi.OrderStatus;

// Version 2.0 of the order. It differs from 1.0 (OrderResponse) in exactly one place: total is {amount, unit}, not a number.
public record OrderResponseV2(
        long id,
        String customerName,
        OrderStatus status,
        LocalDateTime createdAt,
        String createdBy,
        LocalDateTime updatedAt,
        String updatedBy,
        List<OrderLineResponse> lines,
        Money total) {
}
