package vn.moc.orderapi;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

// JpaSpecificationExecutor: adds findAll(Specification, Pageable), count(Specification), findBy(Specification, ...).
public interface OrderRepository extends JpaRepository<Order, Long>, JpaSpecificationExecutor<Order> {

    // An order with all its lines and the item of each line, in ONE SQL statement (join fetch).
    // Use when you are sure to read all the lines: view an order, change or delete a line.
    @Query("""
            select o from Order o
            left join fetch o.lines l
            left join fetch l.menuItem
            where o.id = :id""")
    Optional<Order> findFull(@Param("id") long id);

    // Orders in a given status, created within [from, to] (OrderReminderJob).
    List<Order> findByStatusAndCreatedAtBetween(OrderStatus status, java.time.LocalDateTime from, java.time.LocalDateTime to);

    // Projection on a query method: Spring Data selects only the columns that OrderSummary needs.
    List<OrderSummary> findTop5ByStatusOrderByIdDesc(OrderStatus status);
}
