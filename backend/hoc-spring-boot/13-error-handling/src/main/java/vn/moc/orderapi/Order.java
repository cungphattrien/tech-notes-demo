package vn.moc.orderapi;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

// An order (the orders table) with its item lines (the order_lines table).
@Entity
@Table(name = "orders")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String customerName;              // column customer_name

    @Enumerated(EnumType.STRING)              // stores the text "NEW", not the ordinal 0
    private OrderStatus status;

    private LocalDateTime createdAt;          // column created_at

    @ElementCollection
    @CollectionTable(name = "order_lines", joinColumns = @JoinColumn(name = "order_id"))
    @Getter(AccessLevel.NONE)                 // do not let Lombok generate a getter that returns the inner list directly
    private List<OrderLine> lines = new ArrayList<>();

    public Order(String customerName, LocalDateTime createdAt) {
        this.customerName = customerName;
        this.status = OrderStatus.NEW;
        this.createdAt = createdAt;
    }

    public void addLine(OrderLine line) {
        lines.add(line);
    }

    // Read-only view: outsiders can see the lines but cannot add or remove them.
    public List<OrderLine> getLines() {
        return List.copyOf(lines);
    }

    // The total is computed from the price at order time of each line; Jackson prints it as the "total" field.
    public long getTotal() {
        long total = 0;
        for (OrderLine d : lines) {
            total += d.quantity() * d.unitPrice();
        }
        return total;
    }
}
