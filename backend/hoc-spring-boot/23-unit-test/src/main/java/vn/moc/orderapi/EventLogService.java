package vn.moc.orderapi;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import vn.moc.orderapi.dto.OrderEventResponse;

// Write and read the order event log. Two ways to write, different in propagation:
@Service
public class EventLogService {

    private final OrderEventRepository events;

    public EventLogService(OrderEventRepository events) {
        this.events = events;
    }

    // REQUIRED (default): join the current transaction. The log is part of the main work:
    // if the main work rolls back the log line is lost too, so there is never a "CANCEL" for an order that was not cancelled.
    @Transactional
    public void log(long orderId, String type, String note) {
        events.save(new OrderEvent(orderId, type, note, LocalDateTime.now()));
    }

    // REQUIRES_NEW: suspend the current transaction and open a SEPARATE one (another database connection),
    // commit as soon as the method finishes. The log line remains even if the outer transaction rolls back afterwards.
    // Only for work that must remain even if the main work fails, like recording a failed refund.
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logIndependently(long orderId, String type, String note) {
        events.save(new OrderEvent(orderId, type, note, LocalDateTime.now()));
    }

    // The event log has the cancellation reason and refund errors: only a manager may view it. Checked in the service (method security)
    // instead of at the URL, so every path that reaches this method is checked, not only GET /orders/{id}/events.
    @PreAuthorize("hasRole('MANAGER')")
    @Transactional(readOnly = true)
    public List<OrderEventResponse> ofOrder(long orderId) {
        return events.findByOrderIdOrderById(orderId).stream()
                .map(e -> new OrderEventResponse(e.getType(), e.getNote(), e.getCreatedAt()))
                .toList();
    }
}
