package vn.moc.orderapi;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.moc.orderapi.measure.Timed;
import vn.moc.orderapi.dto.DtoMapper;
import vn.moc.orderapi.dto.OrderResponse;
import vn.moc.orderapi.dto.OrderResponseV2;
import org.springframework.context.ApplicationEventPublisher;
import vn.moc.orderapi.email.OrderPlaced;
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
    private final ApplicationEventPublisher event;

    public OrderService(OrderRepository orders, MenuRepository menu, DtoMapper dto,
                        EventLogService eventLog, PaymentGateway pay, ApplicationEventPublisher event) {
        this.event = event;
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

    // Version 2.0 of "view an order" (total has a unit).
    @Transactional(readOnly = true)
    public OrderResponseV2 viewOrderV2(long id) {
        return dto.toResponseV2(findOrders(id));
    }

    // The latest modification time of the order, one SQL statement and one column. Used as the ETag: an unchanged order needs no response rebuilt.
    @Transactional(readOnly = true)
    public LocalDateTime modifiedAt(long id) {
        return orders.modifiedAt(id).orElseThrow(() -> new NotFoundException("order", id));
    }

    // Cursor pagination: read one more order than size to know whether there is a next page.
    @Transactional(readOnly = true)
    public OrderPage orderPage(String after, int size) {
        Limit limit = Limit.of(size + 1);
        List<OrderSummary> order = after == null
                ? orders.findAllByOrderByIdDesc(limit)
                : orders.findByIdLessThanOrderByIdDesc(Cursor.decode(after), limit);
        if (order.size() <= size) {
            return new OrderPage(order, null);
        }
        List<OrderSummary> page = order.subList(0, size);
        return new OrderPage(page, Cursor.ma(page.get(size - 1).getId()));
    }

    // Find orders by every condition the user enters (OrderSpecs combines them), with paging.
    @Transactional(readOnly = true)
    public Page<OrderResponse> findOrders(OrderSearch search, Pageable pageable) {
        return orders.findAll(OrderSpecs.by(search), pageable).map(dto::toResponse);
    }

    // The same conditions, but returning a summary (projection) without loading the item lines.
    @Transactional(readOnly = true)
    public Page<OrderSummary> findSummary(OrderSearch search, Pageable pageable) {
        return orders.findBy(OrderSpecs.by(search), q -> q.as(OrderSummary.class).page(pageable));
    }

    // Take the current price of each item as unitPrice, then save the order with its lines in one transaction.
    @Timed
    @Transactional
    public OrderResponse placeOrder(String customerName, List<OrderedLine> dongs) {
        Order order = new Order(customerName);
        for (OrderedLine d : dongs) {
            MenuItem item = menu.findById(d.menuItemId())
                    .orElseThrow(() -> new ItemNotFoundException(d.menuItemId()));
            order.addItem(item, d.quantity());
        }
        OrderResponse created = dto.toResponse(orders.save(order));
        // Do not send the email here: the transaction has not committed. Only announce "placed"; SendEmailOnOrderPlaced sends after the commit.
        event.publishEvent(new OrderPlaced(created.id()));
        return created;
    }

    @Transactional
    public OrderResponse changeQuantity(long orderId, long lineId, int quantity) {
        Order order = findOrders(orderId);
        order.changeQuantity(lineId, quantity);
        return dtoAfterFlush(order);
    }

    @Transactional
    public OrderResponse deleteLine(long orderId, long lineId) {
        Order order = findOrders(orderId);
        order.deleteLine(lineId);
        return dtoAfterFlush(order);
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
        return dtoAfterFlush(order);
    }

    // Auditing fills updatedAt and updatedBy right before the UPDATE statement, that is at flush time (usually at commit).
    // Building the DTO before the flush makes the response carry the old values (the earlier editor) even though the database saved the right ones.
    // flush() here: the UPDATE runs now, auditing has filled in the values, and only then do we convert to a DTO.
    private OrderResponse dtoAfterFlush(Order order) {
        orders.flush();
        return dto.toResponse(order);
    }

    private Order findOrders(long id) {
        return orders.findFull(id).orElseThrow(() -> new NotFoundException("order", id));
    }
}
