package vn.moc.orderapi;

import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;

// Each search condition is a small Specification. A condition the user did not enter is not added,
// so the SQL statement has exactly the conditions that are used.
public final class OrderSpecs {

    private OrderSpecs() {
    }

    // Combine the conditions that have values into one Specification (AND). With no condition: take every order.
    public static Specification<Order> by(OrderSearch search) {
        List<Specification<Order>> conditions = new ArrayList<>();
        if (search.customer() != null) {
            conditions.add(ofCustomer(search.customer()));
        }
        if (search.status() != null && !search.status().isEmpty()) {
            conditions.add(emptyStatus(search.status()));
        }
        if (search.from() != null) {
            conditions.add(createFrom(search.from()));
        }
        if (search.to() != null) {
            conditions.add(before(search.to()));
        }
        if (search.item() != null && !search.item().isEmpty()) {
            conditions.add(hasOneOfTheItems(search.item()));
        }
        if (search.createdBy() != null) {
            conditions.add(createdBy(search.createdBy()));
        }
        if (search.totalFrom() != null) {
            conditions.add(totalAmountFrom(search.totalFrom()));
        }
        return conditions.isEmpty() ? Specification.unrestricted() : Specification.allOf(conditions);
    }

    public static Specification<Order> ofCustomer(String customer) {
        return (root, query, cb) -> cb.equal(root.get("customerName"), customer);
    }

    public static Specification<Order> emptyStatus(Collection<OrderStatus> status) {
        return (root, query, cb) -> root.get("status").in(status);
    }

    // A half-open time range [from, to): an order at exactly 00:00 of the next day is not counted in the previous day.
    public static Specification<Order> createFrom(LocalDateTime from) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("createdAt"), from);
    }

    public static Specification<Order> before(LocalDateTime to) {
        return (root, query, cb) -> cb.lessThan(root.get("createdAt"), to);
    }

    // An order with at least one line that is one of these items. Use EXISTS (a subquery), not a join:
    // joining order_lines makes an order with two matching items appear twice (see OrderSpecsTest).
    public static Specification<Order> hasOneOfTheItems(Collection<Long> menuItemIds) {
        return (root, query, cb) -> {
            Subquery<Long> line = query.subquery(Long.class);
            Root<OrderLine> l = line.from(OrderLine.class);
            line.select(l.get("id"))
                    .where(cb.equal(l.get("order"), root), l.get("menuItem").get("id").in(menuItemIds));
            return cb.exists(line);
        };
    }

    // The first way (wrong): join straight onto the lines. Kept so the test shows orders being duplicated.
    public static Specification<Order> hasItemViaJoin(Collection<Long> menuItemIds) {
        return (root, query, cb) -> root.join("lines").get("menuItem").get("id").in(menuItemIds);
    }

    // The total is not a column: it is the sum of quantity * unit_price over the lines (Order.getTotal() computes it in Java).
    // So we compare with a subquery that has a sum. An order with no lines has a null sum and does not match.
    public static Specification<Order> totalAmountFrom(long totalFrom) {
        return (root, query, cb) -> {
            Subquery<Long> total = query.subquery(Long.class);
            Root<OrderLine> l = total.from(OrderLine.class);
            total.select(cb.sum(cb.prod(l.<Long>get("unitPrice"), l.<Integer>get("quantity")).as(Long.class)))
                    .where(cb.equal(l.get("order"), root));
            return cb.greaterThanOrEqualTo(total, totalFrom);
        };
    }

    public static Specification<Order> createdBy(String createdBy) {
        return (root, query, cb) -> cb.equal(root.get("createdBy"), createdBy);
    }
}
