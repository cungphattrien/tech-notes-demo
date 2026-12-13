package vn.moc.orderapi;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;

// The search conditions for orders, taken from the query string: GET /orders?customer=Lan&status=PAID&status=DONE
//   &tu=2026-11-20T00:00&den=2026-11-21T00:00&mon=1&mon=3&createdBy=cashier&totalFrom=100000
// Spring MVC creates this record through the constructor, each parameter matching a component by name. Every condition is optional.
public record OrderSearch(
        String customer,
        List<OrderStatus> status,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
        List<Long> item,
        String createdBy,
        Long totalFrom) {
}
