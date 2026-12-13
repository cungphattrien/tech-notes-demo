package vn.moc.orders;

// One line of an order: a sellable thing (item, voucher...) and a quantity.
// The code, description, unit price and discountable flag are copied at order time, so a later price change does not change this line.
public class OrderLine {
    private final String code;
    private final String itemName;
    private final int quantity;
    private final long unitPrice;
    private final boolean discountable;

    public OrderLine(Sellable sellable, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0: " + quantity);
        }
        this.code = sellable.code();
        this.itemName = sellable.description();
        this.quantity = quantity;
        this.unitPrice = sellable.unitPrice();
        this.discountable = sellable.discountable();
    }

    public long lineTotal() {
        return quantity * unitPrice;
    }

    public String getCode() {
        return code;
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

    public boolean isDiscountable() {
        return discountable;
    }
}
