package vn.moc.orders;

// The gift voucher is now a record: it is only data (the face value), so Java generates the constructor,
// faceValue(), equals, hashCode and toString correctly. A record can still implement an interface and override a default method.
public record Voucher(long faceValue) implements Sellable {

    public Voucher {
        if (faceValue <= 0) {
            throw new IllegalArgumentException("Face value must be greater than 0: " + faceValue);
        }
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
