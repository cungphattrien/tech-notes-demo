package vn.moc.orders;

// Gift voucher: a customer buys it to give to someone else. It can be sold, has a price and is printed on the receipt,
// but it is not an item, so it implements Sellable instead of extending MenuItem.
public class Voucher implements Sellable {
    private final long faceValue;

    public Voucher(long faceValue) {
        if (faceValue <= 0) {
            throw new IllegalArgumentException("Face value must be greater than 0: " + faceValue);
        }
        this.faceValue = faceValue;
    }

    @Override
    public String code() {
        return "VOUCHER-" + faceValue;
    }

    @Override
    public String description() {
        return "Gift voucher " + faceValue;
    }

    @Override
    public long unitPrice() {
        return faceValue;
    }

    // Discounting a voucher would sell 100,000 dong of goods for 90,000: not allowed.
    @Override
    public boolean discountable() {
        return false;
    }
}
