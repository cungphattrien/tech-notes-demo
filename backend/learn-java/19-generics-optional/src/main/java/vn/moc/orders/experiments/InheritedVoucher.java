package vn.moc.orders.experiments;

import vn.moc.orders.MenuItem;

// The wrong way: make the voucher extend MenuItem just to get unitPrice() and description().
// It has to invent an item id (0), and the voucher gets every item rule, including being discountable.
public class InheritedVoucher extends MenuItem {

    public InheritedVoucher(long faceValue) {
        super(0, "Gift voucher " + faceValue, faceValue);
    }

    @Override
    protected long surcharge() {
        return 0;
    }
}
