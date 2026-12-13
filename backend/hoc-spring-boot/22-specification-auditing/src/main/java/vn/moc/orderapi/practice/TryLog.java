package vn.moc.orderapi.practice;

import ch.qos.logback.classic.Level;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Standalone, no Spring: compare string concatenation with {} and the ways to log an exception.
public class TryLog {

    private static final Logger log = LoggerFactory.getLogger(TryLog.class);

    // An object that is counted every time it is turned into a string.
    static class PlainOrder {
        static int toStringCallCount = 0;

        @Override
        public String toString() {
            toStringCallCount++;
            return "PlainOrder[id=7, customer=Mai, total=170000]";
        }
    }

    public static void main(String[] args) {
        // Like a real server: only INFO and above are written, DEBUG is off.
        ((ch.qos.logback.classic.Logger) log).setLevel(Level.INFO);
        PlainOrder order = new PlainOrder();

        log.debug("Order just created: " + order);
        System.out.println("After debug concatenating: toString has run " + PlainOrder.toStringCallCount + " times");

        log.debug("Order just created: {}", order);
        System.out.println("After debug using {}  : toString has run " + PlainOrder.toStringCallCount + " times");

        try {
            Long.parseLong("abc");
        } catch (NumberFormatException e) {
            log.error("Way 1, concatenating the exception into the string: " + e);
            log.error("Way 2, passing the exception as the last argument, item code {}", "abc", e);
        }
    }
}
