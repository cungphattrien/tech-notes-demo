package vn.moc.orderapi;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // Pageable carries the page number, page size and sort order; Spring Data adds ORDER BY, OFFSET, LIMIT
    // and runs one more COUNT query to know the total number of orders.
    Page<Order> findByCustomerName(String customerName, Pageable pageable);
}
