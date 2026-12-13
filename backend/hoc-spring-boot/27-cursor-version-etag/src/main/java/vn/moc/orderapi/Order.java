package vn.moc.orderapi;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Column;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import vn.moc.orderapi.errors.CannotCancelException;
import vn.moc.orderapi.errors.NotFoundException;

// An order (the orders table) with its item lines (the order_lines table).
// AuditingEntityListener: before INSERT and UPDATE, Spring Data fills the four fields annotated @CreatedDate, @CreatedBy,
// @LastModifiedDate, @LastModifiedBy (turned on by @EnableJpaAuditing in AuditConfig).
@Entity
@EntityListeners(AuditingEntityListener.class)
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

    @CreatedDate
    @Column(updatable = false)                // once created it never changes
    private LocalDateTime createdAt;          // column created_at

    @CreatedBy
    @Column(updatable = false)
    private String createdBy;                 // username of the creator of the order (migration V7)

    @LastModifiedDate
    private LocalDateTime updatedAt;

    @LastModifiedBy
    private String updatedBy;

    // The "one" side of the relationship. mappedBy = "order": the foreign key sits in the order field of OrderLine.
    // cascade ALL: saving or deleting the order saves or deletes its lines. orphanRemoval: a line removed from the list is deleted from the table.
    // @OneToMany is LAZY by default: the lines are loaded only when someone reads lines.
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")                            // lines always follow the order they were added; without this, the database returns any order
    @Getter(AccessLevel.NONE)                 // do not let Lombok generate a getter that returns the inner list directly
    private List<OrderLine> lines = new ArrayList<>();

    // createdAt is no longer passed in: auditing fills it at INSERT.
    public Order(String customerName) {
        this.customerName = customerName;
        this.status = OrderStatus.NEW;
    }

    // The ONLY way to add a line: create the line with a back reference to this order, so both sides always match.
    public OrderLine addItem(MenuItem item, int quantity) {
        OrderLine line = new OrderLine(this, item, quantity);
        lines.add(line);
        changed();
        return line;
    }

    public void changeQuantity(long lineId, int quantity) {
        OrderLine line = findLine(lineId);
        if (line.getQuantity() != quantity) {   // assigning the same old number changes nothing on the order
            line.changeQuantity(quantity);
            changed();
        }
    }

    // Remove a line from the list: thanks to orphanRemoval, Hibernate deletes exactly one row in the table.
    public void deleteLine(long lineId) {
        lines.remove(findLine(lineId));
        changed();
    }

    // Remove every line: thanks to orphanRemoval, Hibernate deletes them from the table at the next flush.
    public void deleteAllLines() {
        lines.clear();
        changed();
    }

    // An order that is DONE or CANCELLED no longer changes status (backend/DOMAIN.md); NEW and PAID orders can be cancelled.
    public void cancel() {
        if (status == OrderStatus.DONE || status == OrderStatus.CANCELLED) {
            throw new CannotCancelException(id, status.name());
        }
        status = OrderStatus.CANCELLED;
    }

    // Changing a line only changes the order_lines table: Hibernate sees no column of Order changed, so it does not
    // UPDATE orders, and auditing (which runs before the UPDATE of Order itself) is not called. Setting updatedAt here makes
    // A "dirty" Order, Hibernate runs UPDATE orders, auditing runs and overwrites updatedAt and updatedBy with the real values.
    private void changed() {
        updatedAt = LocalDateTime.now();
    }

    private OrderLine findLine(long lineId) {
        for (OrderLine d : lines) {
            if (d.getId() != null && d.getId() == lineId) {
                return d;
            }
        }
        throw new NotFoundException("order line", lineId);
    }

    // Read-only view: outsiders can see the lines but cannot add or remove them.
    public List<OrderLine> getLines() {
        return List.copyOf(lines);
    }

    // The total is computed from the price at order time of each line; Jackson prints it as the "total" field.
    public long getTotal() {
        long total = 0;
        for (OrderLine d : lines) {
            total += d.lineTotal();
        }
        return total;
    }
}
