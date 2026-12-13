package vn.moc.orders;

// One item line of an order. The description and unit price are copied from the item at order time, so a later price change does not change this line.
// OrderLine does not need to know whether the item is coffee or a pastry: it only calls description() and unitPrice().
public class OrderLine {
    private final long menuItemId;
    private final String itemName;
    private final int quantity;
    private final long unitPrice;

    public OrderLine(MenuItem item, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0: " + quantity);
        }
        this.menuItemId = item.getId();
        this.itemName = item.description();      // each kind of item describes itself
        this.quantity = quantity;
        this.unitPrice = item.unitPrice();   // each kind of item calculates its own price
    }

    public long lineTotal() {
        return quantity * unitPrice;
    }

    public long getMenuItemId() {
        return menuItemId;
    }

    public String getItemName() {
        return itemName;
    }

    public int getQuantity() {
        return quantity;
    }

    public long getUnitPrice() {
        return unitPrice;
    }
}
