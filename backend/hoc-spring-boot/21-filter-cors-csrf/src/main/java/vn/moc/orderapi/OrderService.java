package vn.moc.orderapi;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.moc.orderapi.measure.Timed;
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
    private final EventLogService eventLog;
    private final PaymentGateway pay;

    public OrderService(OrderRepository orders, MenuRepository menu, DtoMapper dto,
                        EventLogService eventLog, PaymentGateway pay) {
        this.orders = orders;
        this.menu = menu;
        this.dto = dto;
        this.eventLog = eventLog;
        this.pay = pay;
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
    @Timed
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

    // Replace all the lines of the order (PUT). Two deliberate flushes, see the persistence context lesson:
    // 1) after removing the old lines: force Hibernate to run DELETE now, before adding new lines with the same item,
    //    because on flush Hibernate runs INSERT before DELETE and would hit the UNIQUE constraint (order_id, menu_item_id).
    // 2) after adding the new lines: so the new lines have ids before the returned DTO is built.
    @Timed
    @Transactional
    public OrderResponse replaceLines(long orderId, List<OrderedLine> dongs) {
        Order order = findOrders(orderId);
        order.deleteAllLines();
        orders.flush();
        for (OrderedLine d : dongs) {
            MenuItem item = menu.findById(d.menuItemId())
                    .orElseThrow(() -> new ItemNotFoundException(d.menuItemId()));
            order.addItem(item, d.quantity());
        }
        orders.flush();
        return dto.toResponse(order);
    }

    // Cancel an order; a prepaid (PAID) order is refunded. Three transaction decisions, see the @Transactional lesson:
    // 1) rollbackFor: PaymentException is a checked exception, and by default Spring does NOT roll back for this kind.
    //    Without it, a gateway error returns 502 while the order is still cancelled (committed).
    // 2) The "CANCEL" and "REFUND" log lines are written with REQUIRED: they live and die with the cancellation.
    // 3) The "REFUND_FAILED" log line is written with REQUIRES_NEW so it remains after the rollback. That method must be in
    //    ANOTHER bean (EventLogService): calling a method of the same class does not go through the proxy, so @Transactional is ignored.
    // Limit: if the refund succeeds but the commit fails, the money is refunded but the order is not cancelled. A database transaction
    // cannot wrap a call to an outside system; the microservices stage covers how to handle it (outbox, saga).
    @Timed
    @Transactional(rollbackFor = PaymentException.class)
    public OrderResponse cancelOrder(long orderId, String reason) throws PaymentException {
        Order order = findOrders(orderId);
        boolean paidBefore = order.getStatus() == OrderStatus.PAID;
        order.cancel();
        eventLog.log(orderId, "CANCEL", reason);
        if (paidBefore) {
            try {
                pay.refund(orderId, order.getTotal());
            } catch (PaymentException e) {
                eventLog.logIndependently(orderId, "REFUND_FAILED", e.getMessage());   // REQUIRES_NEW, in another bean
                throw e;
            }
            eventLog.log(orderId, "REFUND", order.getTotal() + " dong");
        }
        return dto.toResponse(order);
    }

    private Order findOrders(long id) {
        return orders.findFull(id).orElseThrow(() -> new NotFoundException("order", id));
    }
}
