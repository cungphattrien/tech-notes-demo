package vn.moc.orderapi;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.moc.orderapi.errors.ItemNotFoundException;

@Service
public class OrderService {

    // One line of the order request: which item, how many cups.
    public record OrderedLine(long menuItemId, int quantity) {
    }

    private final OrderRepository orders;
    private final MenuRepository menu;

    public OrderService(OrderRepository orders, MenuRepository menu) {
        this.orders = orders;
        this.menu = menu;
    }

    public Optional<Order> find(long id) {
        return orders.findById(id);
    }

    // Without a customer name, return every order; findAll(Pageable) comes ready-made in JpaRepository.
    public Page<Order> findOrders(String customerName, Pageable pageable) {
        if (customerName == null) {
            return orders.findAll(pageable);
        }
        return orders.findByCustomerName(customerName, pageable);
    }

    // Take the current price of each item as unitPrice, then save the order with its lines in one transaction.
    @Transactional
    public Order placeOrder(String customerName, List<OrderedLine> dongs) {
        Order order = new Order(customerName, LocalDateTime.now());
        for (OrderedLine d : dongs) {
            MenuItem item = menu.findById(d.menuItemId())
                    .orElseThrow(() -> new ItemNotFoundException(d.menuItemId()));
            order.addLine(new OrderLine(item.getId(), d.quantity(), item.getPrice()));
        }
        return orders.save(order);
    }
}
