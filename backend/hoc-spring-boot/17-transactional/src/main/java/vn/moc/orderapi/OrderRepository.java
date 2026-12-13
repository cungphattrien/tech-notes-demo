package vn.moc.orderapi;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // Pageable carries the page number, page size and sort order; Spring Data adds ORDER BY, OFFSET, LIMIT
    // and runs one more COUNT query to know the total number of orders.
    Page<Order> findByCustomerName(String customerName, Pageable pageable);

    // An order with all its lines and the item of each line, in ONE SQL statement (join fetch).
    // Use when you are sure to read all the lines: view an order, change or delete a line.
    @Query("""
            select o from Order o
            left join fetch o.lines l
            left join fetch l.menuItem
            where o.id = :id""")
    Optional<Order> findFull(@Param("id") long id);
}
