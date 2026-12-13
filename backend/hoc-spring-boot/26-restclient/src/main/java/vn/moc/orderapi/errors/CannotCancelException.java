package vn.moc.orderapi.errors;

// An order that is finished or cancelled can no longer be cancelled (backend/DOMAIN.md). Returns 409.
public class CannotCancelException extends RuntimeException {

    public CannotCancelException(long orderId, String status) {
        super("Order " + orderId + " is in status " + status + ", cannot be cancelled");
    }
}
