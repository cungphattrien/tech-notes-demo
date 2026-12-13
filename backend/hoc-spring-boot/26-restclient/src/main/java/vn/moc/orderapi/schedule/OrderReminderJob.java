package vn.moc.orderapi.schedule;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import vn.moc.orderapi.EventLogService;
import vn.moc.orderapi.Order;
import vn.moc.orderapi.OrderEventRepository;
import vn.moc.orderapi.OrderRepository;
import vn.moc.orderapi.OrderStatus;

// Every minute: find new (unpaid) orders that have waited over 15 minutes, write the event "WAITING_REMINDER" and a WARN log line for the counter.
// Consider only orders created in the last 2 hours, and remind each order only once.
@Component
public class OrderReminderJob {

    private static final Logger log = LoggerFactory.getLogger(OrderReminderJob.class);

    private final OrderRepository orders;
    private final OrderEventRepository events;
    private final EventLogService eventLog;
    private final Clock clock;
    private final Duration maxWait;

    public OrderReminderJob(OrderRepository orders, OrderEventRepository events, EventLogService eventLog, Clock clock,
                      @Value("${moc.reminder.max-wait:15m}") Duration maxWait) {
        this.orders = orders;
        this.events = events;
        this.eventLog = eventLog;
        this.clock = clock;
        this.maxWait = maxWait;
    }

    // fixedDelay: the next run starts 1 minute AFTER the previous one finishes (runs never overlap even if one is slow).
    // initialDelay: wait 10 seconds after the application starts before the first run.
    @Scheduled(fixedDelayString = "${moc.reminder.period:1m}", initialDelayString = "10s")
    @Transactional
    public int remind() {
        // created_at of the order is a LocalDateTime in the time zone of the machine running order-api (the auditing lesson),
        // so the comparison point must use that time zone too. See the java.time lesson in the Java series on the cost of LocalDateTime.
        LocalDateTime now = LocalDateTime.now(clock.withZone(ZoneId.systemDefault()));
        List<Order> waitLong = orders.findByStatusAndCreatedAtBetween(OrderStatus.NEW,
                now.minusHours(2), now.minus(maxWait));
        int reminderCount = 0;
        for (Order order : waitLong) {
            if (events.existsByOrderIdAndType(order.getId(), "WAITING_REMINDER")) {
                continue;
            }
            long minutes = Duration.between(order.getCreatedAt(), now).toMinutes();
            eventLog.log(order.getId(), "WAITING_REMINDER", "Has waited " + minutes + " minutes");
            log.warn("Order {} of {} has waited {} minutes", order.getId(), order.getCustomerName(), minutes);
            reminderCount++;
        }
        log.info("Reminder: {} new orders need a reminder", reminderCount);
        return reminderCount;
    }
}
