package vn.moc.orderapi;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // Spring Data reads the method name and generates the query: WHERE customer_name = ? ORDER BY id
    List<Order> findByCustomerNameOrderById(String customerName);
}
