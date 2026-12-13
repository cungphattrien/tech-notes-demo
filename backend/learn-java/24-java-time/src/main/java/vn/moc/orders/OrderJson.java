package vn.moc.orders;

import java.time.Instant;
import java.util.List;

// One order in the JSON file: the shape of the FILE, not of Order.
// Order has a private constructor, a Builder, and the discount rule is an interface: Jackson cannot rebuild it by itself.
// A record Jackson can read and write right away: the component names are the JSON field names, the constructor is how to create it.
// placedAt: an Instant, which Jackson 3 writes as an ISO-8601 string in UTC, for example "2026-12-14T07:05:00Z". An old file without
// this field gives a null placedAt.
public record OrderJson(String customer, OrderStatus status, String deliveryAddress, String phone,
                      String note, List<LineJson> lines, Instant placedAt) {

    // An old or hand-typed file may lack "lines": treat it as an order with no items, instead of letting null travel deep into the code.
    public OrderJson {
        lines = lines == null ? List.of() : List.copyOf(lines);
    }
}
