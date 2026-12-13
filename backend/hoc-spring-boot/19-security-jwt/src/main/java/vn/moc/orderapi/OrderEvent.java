package vn.moc.orderapi;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

// One log row of an order (table order_events, migration V4).
// Keeps only orderId, not a relationship to Order: writing the log does not need to load the order.
@Entity
@Table(name = "order_events")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OrderEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private long orderId;

    private String type;                      // "CANCEL", "REFUND", "REFUND_FAILED"

    private String note;

    private LocalDateTime createdAt;

    public OrderEvent(long orderId, String type, String note, LocalDateTime createdAt) {
        this.orderId = orderId;
        this.type = type;
        this.note = note;
        this.createdAt = createdAt;
    }
}
