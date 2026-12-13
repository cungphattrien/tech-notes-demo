package vn.moc.orders;

// One item line of an order. The unit price is copied from the item at order time, so a later price change does not change this line.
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
        this.itemName = item.getName();
        this.quantity = quantity;
        this.unitPrice = item.getPrice();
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
