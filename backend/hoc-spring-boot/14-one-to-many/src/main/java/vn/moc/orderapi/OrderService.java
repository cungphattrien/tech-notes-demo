package vn.moc.orderapi;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.moc.orderapi.dto.DtoMapper;
import vn.moc.orderapi.dto.OrderResponse;
import vn.moc.orderapi.errors.NotFoundException;
import vn.moc.orderapi.errors.ItemNotFoundException;

@Service
public class OrderService {

    // One line of the order request: which item, how many cups.
    public record OrderedLine(long menuItemId, int quantity) {
    }

    private final OrderRepository orders;
    private final MenuRepository menu;
    private final DtoMapper dto;

    public OrderService(OrderRepository orders, MenuRepository menu, DtoMapper dto) {
        this.orders = orders;
        this.menu = menu;
        this.dto = dto;
    }

    // Read and convert to DTO INSIDE the same transaction: the LAZY relationships are loaded here,
    // before the transaction closes. The controller only receives DTOs and never touches entities.
    @Transactional(readOnly = true)
    public OrderResponse viewOrder(long id) {
        return dto.toResponse(findOrders(id));
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> findOrders(String customerName, Pageable pageable) {
        Page<Order> page = customerName == null
                ? orders.findAll(pageable)
                : orders.findByCustomerName(customerName, pageable);
        return page.map(dto::toResponse);
    }

    // Take the current price of each item as unitPrice, then save the order with its lines in one transaction.
    @Transactional
    public OrderResponse placeOrder(String customerName, List<OrderedLine> dongs) {
        Order order = new Order(customerName, LocalDateTime.now());
        for (OrderedLine d : dongs) {
            MenuItem item = menu.findById(d.menuItemId())
                    .orElseThrow(() -> new ItemNotFoundException(d.menuItemId()));
            order.addItem(item, d.quantity());
        }
        return dto.toResponse(orders.save(order));
    }

    @Transactional
    public OrderResponse changeQuantity(long orderId, long lineId, int quantity) {
        Order order = findOrders(orderId);
        order.changeQuantity(lineId, quantity);
        return dto.toResponse(order);
    }

    @Transactional
    public OrderResponse deleteLine(long orderId, long lineId) {
        Order order = findOrders(orderId);
        order.deleteLine(lineId);
        return dto.toResponse(order);
    }

    private Order findOrders(long id) {
        return orders.findById(id).orElseThrow(() -> new NotFoundException("order", id));
    }
}
