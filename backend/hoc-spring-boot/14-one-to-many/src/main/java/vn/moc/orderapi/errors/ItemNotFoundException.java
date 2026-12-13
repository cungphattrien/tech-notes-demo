package vn.moc.orderapi.errors;

// The order request mentions an item that does not exist. The request is well formed but cannot be processed: return 422.
public class ItemNotFoundException extends RuntimeException {

    private final long menuItemId;

    public ItemNotFoundException(long menuItemId) {
        super("No item with code " + menuItemId + " in the menu");
        this.menuItemId = menuItemId;
    }

    public long getMenuItemId() {
        return menuItemId;
    }
}
