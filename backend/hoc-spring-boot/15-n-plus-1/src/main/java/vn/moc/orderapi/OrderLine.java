package vn.moc.orderapi;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

// One item line of an order, now an ENTITY with its own id (table order_lines, migration V3).
// unitPrice is still the price at order time: a later price change does not change old orders.
@Entity
@Table(name = "order_lines")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OrderLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The "many" side of the relationship: column order_id. This is the owning side; Hibernate writes the foreign key from here.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id")
    @Getter(AccessLevel.NONE)                 // no need to go from the line back to the order outside the class
    private Order order;

    // The item of this line: column menu_item_id. LAZY: MenuItem is loaded only when someone reads it.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "menu_item_id")
    private MenuItem menuItem;

    private int quantity;

    private long unitPrice;

    OrderLine(Order order, MenuItem menuItem, int quantity) {
        this.order = order;
        this.menuItem = menuItem;
        this.quantity = quantity;
        this.unitPrice = menuItem.getPrice();
    }

    void changeQuantity(int quantity) {
        this.quantity = quantity;
    }

    public long lineTotal() {
        return quantity * unitPrice;
    }
}
