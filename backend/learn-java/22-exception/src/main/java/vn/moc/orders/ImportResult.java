package vn.moc.orders;

import java.util.List;

// The result of importing an order file: the orders that could be read and the error lines. One bad line does not lose the good lines.
public record ImportResult(List<Order> validOrder, List<ErrorLine> errorLine) {

    public ImportResult {
        validOrder = List.copyOf(validOrder);
        errorLine = List.copyOf(errorLine);
    }
}
